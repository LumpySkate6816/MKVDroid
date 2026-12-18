package com.example.mkvdroid

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    private var notificationNavEvent by mutableStateOf<Pair<Long, JobsSection>?>(null)
    private var resumeTick by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MkvJobNotifications.ensureChannels(this)
        handleNotificationIntent(intent)
        setContent {
            val context = LocalContext.current
            var prefs by remember { mutableStateOf(MkvPrefsStore.load(context)) }

            MkvDroidTheme(themeMode = prefs.themeMode, accent = prefs.accent) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MkvToolNixApp(
                        prefs = prefs,
                        resumeTick = resumeTick,
                        notificationNavEvent = notificationNavEvent,
                        onNotificationNavHandled = { notificationNavEvent = null },
                        onPrefsChange = { updated ->
                            prefs = updated
                            MkvPrefsStore.save(context, updated)
                            if (!updated.notificationsEnabled) {
                                MkvJobNotifications.dismissProgress(context)
                            }
                        }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        resumeTick++
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(incoming: Intent?) {
        if (incoming?.getBooleanExtra(MkvJobNotifications.EXTRA_OPEN_JOBS, false) == true) {
            val sub = incoming.getStringExtra(MkvJobNotifications.EXTRA_JOBS_SUBTAB)
            val targetSection = if (sub == MkvJobNotifications.SUBTAB_CURRENT) {
                JobsSection.CURRENT
            } else {
                JobsSection.HISTORY
            }
            notificationNavEvent = System.currentTimeMillis() to targetSection
            incoming.removeExtra(MkvJobNotifications.EXTRA_OPEN_JOBS)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MkvToolNixApp(
    prefs: MkvPreferences,
    resumeTick: Int,
    notificationNavEvent: Pair<Long, JobsSection>?,
    onNotificationNavHandled: () -> Unit,
    onPrefsChange: (MkvPreferences) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val latestPrefs by rememberUpdatedState(prefs)

    var bottomTab by remember { mutableIntStateOf(0) }
    var muxerSection by remember { mutableStateOf(MuxerSection.STREAMS) }
    var jobsSection by remember { mutableStateOf(JobsSection.CURRENT) }
    var toolsSection by remember { mutableStateOf(ToolsSection.HEADER_EDITOR) }
    var chaptersTagsSection by remember { mutableStateOf(ChaptersTagsSection.CHAPTERS) }

    val manifestHasNotifPerm = remember { MkvJobNotifications.isManifestPermissionDeclared(context) }
    var hasNotifPermission by remember { mutableStateOf(MkvJobNotifications.canPost(context)) }
    var askedNotifOnce by remember { mutableStateOf(false) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted || MkvJobNotifications.canPost(context)
    }

    fun requestNotificationPermissionIfNeeded(forceAsk: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val current = MkvJobNotifications.canPost(context)
            hasNotifPermission = current
            if (!current && manifestHasNotifPerm && (forceAsk || !askedNotifOnce)) {
                askedNotifOnce = true
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            hasNotifPermission = MkvJobNotifications.canPost(context)
        }
    }

    LaunchedEffect(resumeTick) {
        hasNotifPermission = MkvJobNotifications.canPost(context)
    }

    LaunchedEffect(Unit) {
        if (prefs.notificationsEnabled && manifestHasNotifPerm && !MkvJobNotifications.canPost(context)) {
            requestNotificationPermissionIfNeeded(forceAsk = false)
        }
    }

    LaunchedEffect(notificationNavEvent) {
        notificationNavEvent?.let { (_, targetSection) ->
            bottomTab = 2
            jobsSection = targetSection
            onNotificationNavHandled()
        }
    }

    var sources by remember { mutableStateOf<List<SourceFile>>(emptyList()) }
    var tracks by remember { mutableStateOf<List<MediaTrack>>(emptyList()) }
    var attachments by remember { mutableStateOf<List<AttachmentItem>>(emptyList()) }
    var chapters by remember { mutableStateOf<List<ChapterItem>>(emptyList()) }
    var tags by remember { mutableStateOf<List<TagEntry>>(emptyList()) }
    var infoDump by remember { mutableStateOf("Load files in Muxer to inspect container & stream details.") }

    var jobs by remember { mutableStateOf<List<MuxJob>>(emptyList()) }
    var history by remember { mutableStateOf<List<JobHistoryEntry>>(MkvHistoryStore.load(context)) }
    var showBatchWizard by remember { mutableStateOf(false) }
    var pendingBatchRule by remember { mutableStateOf(BatchRuleConfig()) }

    var headerSource by remember { mutableStateOf<SourceFile?>(null) }
    var headerTracks by remember { mutableStateOf<List<MediaTrack>>(emptyList()) }
    var headerTitle by remember { mutableStateOf("") }
    var headerOutputName by remember { mutableStateOf("") }
    var editingHeaderTrack by remember { mutableStateOf<MediaTrack?>(null) }

    var editingTrack by remember { mutableStateOf<MediaTrack?>(null) }
    var editingChapter by remember { mutableStateOf<ChapterItem?>(null) }

    var isAppendMode by remember { mutableStateOf(false) }
    var globalTitle by remember { mutableStateOf("") }
    var outputContainer by remember { mutableStateOf(OutputContainer.MKV) }
    var outputFileName by remember { mutableStateOf("output${prefs.defaultOutputSuffix.ifBlank { "_muxed" }}.mkv") }
    var splitMode by remember { mutableStateOf(SplitMode.NONE) }
    var splitValue by remember { mutableStateOf("") }
    var trimStart by remember { mutableStateOf("") }
    var trimEnd by remember { mutableStateOf("") }
    var keepChapters by remember { mutableStateOf(prefs.preserveChaptersByDefault) }
    var keepAttachments by remember { mutableStateOf(true) }
    var keepTags by remember { mutableStateOf(true) }
    var showExportSheet by remember { mutableStateOf(false) }

    var isProcessing by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Tap + to add video, audio, or subtitle files.") }

    fun appendHistory(entry: JobHistoryEntry) {
        val updated = listOf(entry) + history
        history = updated.take(60)
        MkvHistoryStore.save(context, history)
    }

    suspend fun executeAndTrackJob(job: MuxJob) {
        val startMs = System.currentTimeMillis()
        withContext(Dispatchers.Main) {
            jobs = jobs.map {
                if (it.id == job.id) it.copy(status = JobStatus.RUNNING, progress = 0f, etaText = "Preparing...", elapsedMs = 0L)
                else it
            }
            statusText = "Processing ${job.title}..."
            if (latestPrefs.notificationsEnabled) {
                MkvJobNotifications.showProgress(context, job.title, 0f, "Calculating...", 0L)
            }
        }

        val res = MkvEngine.runMuxJob(context, job) { progress, etaText, elapsedMs ->
            scope.launch(Dispatchers.Main) {
                jobs = jobs.map {
                    if (it.id == job.id) it.copy(progress = progress, etaText = etaText, elapsedMs = elapsedMs)
                    else it
                }
            }
            if (latestPrefs.notificationsEnabled) {
                MkvJobNotifications.showProgress(context, job.title, progress, etaText, elapsedMs)
            }
        }

        val totalElapsed = (System.currentTimeMillis() - startMs).coerceAtLeast(0L)
        val succeeded = res.isSuccess
        val resultMsg = res.fold(onSuccess = { it }, onFailure = { it.message ?: "Processing failed" })
        val summary = if (job.isAppendMode) "${job.sources.size} parts" else "${job.activeTracks.size} tracks"

        withContext(Dispatchers.Main) {
            if (succeeded) {
                jobs = jobs.filterNot { it.id == job.id }
            } else {
                jobs = jobs.map {
                    if (it.id == job.id) it.copy(status = JobStatus.FAILED, progress = 0f, etaText = "", resultMessage = resultMsg)
                    else it
                }
            }
            appendHistory(
                JobHistoryEntry(
                    title = job.title,
                    outputFileName = job.outputFileName,
                    containerLabel = job.outputContainer.label,
                    tracksSummary = summary,
                    succeeded = succeeded,
                    resultMessage = resultMsg,
                    elapsedMs = totalElapsed
                )
            )
            statusText = if (succeeded) resultMsg else "Error: $resultMsg"
            if (latestPrefs.notificationsEnabled) {
                MkvJobNotifications.showCompleted(
                    context = context,
                    jobId = job.id,
                    jobTitle = job.title,
                    succeeded = succeeded,
                    resultMessage = resultMsg,
                    elapsedMs = totalElapsed
                )
            } else {
                MkvJobNotifications.dismissProgress(context)
            }
        }
    }

    fun launchQueuedJobs(targetJobIds: Set<String>? = null) {
        if (isProcessing) return
        if (prefs.notificationsEnabled && !hasNotifPermission) {
            requestNotificationPermissionIfNeeded(forceAsk = false)
        }
        isProcessing = true
        scope.launch(Dispatchers.IO) {
            val snapshot = jobs.filter { job ->
                (targetJobIds == null || job.id in targetJobIds) &&
                    (job.status == JobStatus.PENDING || job.status == JobStatus.FAILED)
            }
            for (job in snapshot) {
                executeAndTrackJob(job)
            }
            withContext(Dispatchers.Main) {
                isProcessing = false
                if (snapshot.isEmpty()) {
                    statusText = "No pending jobs in queue."
                }
            }
        }
    }

    val multiFilePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            statusText = "Inspecting ${uris.size} file(s)..."
            scope.launch(Dispatchers.IO) {
                val res = MkvEngine.inspectFiles(context, uris, sources.size)
                withContext(Dispatchers.Main) {
                    val wasEmpty = sources.isEmpty()
                    sources = sources + res.sources
                    tracks = tracks + res.tracks
                    if (wasEmpty && res.chapters.isNotEmpty()) {
                        chapters = res.chapters
                    }
                    if (wasEmpty && res.tags.isNotEmpty()) {
                        tags = res.tags
                    }
                    if (wasEmpty && res.segmentTitle.isNotBlank()) {
                        globalTitle = res.segmentTitle
                    }
                    infoDump = if (wasEmpty) {
                        res.rawSummary
                    } else {
                        listOf(infoDump, res.rawSummary).joinToString(System.lineSeparator() + System.lineSeparator())
                    }
                    if (wasEmpty && res.sources.isNotEmpty()) {
                        val suffix = if (isAppendMode) "_joined" else prefs.defaultOutputSuffix.ifBlank { "_muxed" }
                        val ext = if (isAppendMode) "mkv" else outputContainer.ext
                        outputFileName = "${res.sources.first().name.substringBeforeLast('.')}$suffix.$ext"
                    }
                    statusText = "Loaded ${res.tracks.size} track(s) from ${res.sources.size} file(s)."
                }
            }
        }
    }

    val attachmentPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            val added = uris.map { uri ->
                val name = MkvEngine.resolveDisplayName(context, uri, "attachment.bin")
                AttachmentItem(uri = uri, name = name, mimeType = MkvEngine.detectAttachmentMime(name))
            }
            attachments = attachments + added
            statusText = "Attached ${added.size} file(s)."
        }
    }

    val batchEpisodePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            val rule = pendingBatchRule
            val allowedLangs = rule.keepLanguagesCsv
                .split(",")
                .map { it.trim().lowercase() }
                .filter { it.isNotBlank() }
                .toSet()

            statusText = "Preparing ${uris.size} batch job(s)..."
            scope.launch(Dispatchers.IO) {
                val createdJobs = mutableListOf<MuxJob>()
                uris.forEach { uri ->
                    val res = MkvEngine.inspectFiles(context, listOf(uri), 0)
                    val src = res.sources.firstOrNull() ?: return@forEach
                    val filteredTracks = res.tracks.filter { trk ->
                        if (trk.type == "video") true
                        else if (rule.stripSubtitles && trk.type == "subtitle") false
                        else if (allowedLangs.isEmpty()) true
                        else trk.language.lowercase() in allowedLangs
                    }
                    if (filteredTracks.isNotEmpty()) {
                        val base = src.name.substringBeforeLast('.')
                        createdJobs.add(
                            MuxJob(
                                title = src.name,
                                isAppendMode = false,
                                sources = listOf(src),
                                activeTracks = filteredTracks,
                                attachments = emptyList(),
                                chapters = res.chapters,
                                tags = res.tags,
                                globalTitle = res.segmentTitle,
                                outputFileName = "$base${rule.outputSuffix}.mkv",
                                outputContainer = OutputContainer.MKV,
                                keepChapters = prefs.preserveChaptersByDefault,
                                keepAttachments = true,
                                keepTags = true
                            )
                        )
                    }
                }
                withContext(Dispatchers.Main) {
                    jobs = jobs + createdJobs
                    bottomTab = 2
                    jobsSection = JobsSection.CURRENT
                    statusText = "Queued ${createdJobs.size} batch episode job(s)."
                }
            }
        }
    }

    val headerFilePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            statusText = "Reading headers..."
            scope.launch(Dispatchers.IO) {
                val res = MkvEngine.inspectFiles(context, listOf(uri), 0)
                withContext(Dispatchers.Main) {
                    val src = res.sources.firstOrNull()
                    if (src != null) {
                        headerSource = src
                        headerTracks = res.tracks
                        headerTitle = res.segmentTitle
                        headerOutputName = "${src.name.substringBeforeLast('.')}_headers.mkv"
                        statusText = "Header Editor loaded ${src.name}"
                    } else {
                        statusText = "Could not read streams from selected file."
                    }
                }
            }
        }
    }

    val chapterImportPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val raw = try {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
                } catch (_: Exception) {
                    ""
                }
                val primaryMs = ((sources.firstOrNull()?.durationSec ?: 0.0) * 1000).toLong()
                val parsed = MkvEngine.parseChaptersFromText(raw, primaryMs)
                withContext(Dispatchers.Main) {
                    if (parsed.isNotEmpty()) {
                        chapters = parsed
                        statusText = "Imported ${parsed.size} chapter(s)."
                    } else {
                        statusText = "No valid OGM, XML, or FFMETADATA chapters found."
                    }
                }
            }
        }
    }

    fun buildCurrentMuxJob(): MuxJob {
        val active = tracks.filter { it.selected }
        return MuxJob(
            title = outputFileName.ifBlank { "Mux Job" },
            isAppendMode = isAppendMode,
            sources = sources,
            activeTracks = active,
            attachments = attachments,
            chapters = chapters,
            tags = tags,
            globalTitle = globalTitle,
            outputFileName = outputFileName,
            outputContainer = if (isAppendMode) OutputContainer.MKV else outputContainer,
            splitMode = if (isAppendMode) SplitMode.NONE else splitMode,
            splitValue = splitValue,
            trimStart = trimStart,
            trimEnd = trimEnd,
            keepChapters = keepChapters,
            keepAttachments = keepAttachments,
            keepTags = keepTags
        )
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text("MKVDroid", fontWeight = FontWeight.Bold)
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    actions = {
                        if (sources.isNotEmpty() || attachments.isNotEmpty() || chapters.isNotEmpty() || tags.isNotEmpty()) {
                            TextButton(onClick = {
                                sources = emptyList()
                                tracks = emptyList()
                                attachments = emptyList()
                                chapters = emptyList()
                                tags = emptyList()
                                infoDump = "Workspace cleared."
                                globalTitle = ""
                                outputFileName = "output${prefs.defaultOutputSuffix.ifBlank { "_muxed" }}.${outputContainer.ext}"
                                splitMode = SplitMode.NONE
                                splitValue = ""
                                trimStart = ""
                                trimEnd = ""
                                keepChapters = prefs.preserveChaptersByDefault
                                statusText = "Workspace cleared."
                            }) { Text("Clear") }
                        }
                    }
                )
                if (isProcessing) {
                    val runningJob = jobs.firstOrNull { it.status == JobStatus.RUNNING }
                    if (runningJob != null && runningJob.progress > 0f) {
                        LinearProgressIndicator(
                            progress = { runningJob.progress.coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = bottomTab == 0,
                    onClick = { bottomTab = 0 },
                    icon = { Icon(MkvIcons.Workspace, contentDescription = "Muxer") },
                    label = { Text("Muxer", maxLines = 1, softWrap = false) }
                )
                NavigationBarItem(
                    selected = bottomTab == 1,
                    onClick = { bottomTab = 1 },
                    icon = { Icon(MkvIcons.Edit, contentDescription = "Chapters") },
                    label = { Text("Chapters", maxLines = 1, softWrap = false) }
                )
                NavigationBarItem(
                    selected = bottomTab == 2,
                    onClick = { bottomTab = 2 },
                    icon = { Icon(MkvIcons.Queue, contentDescription = "Jobs") },
                    label = { Text("Jobs", maxLines = 1, softWrap = false) }
                )
                NavigationBarItem(
                    selected = bottomTab == 3,
                    onClick = { bottomTab = 3 },
                    icon = { Icon(MkvIcons.Tools, contentDescription = "Tools") },
                    label = { Text("Tools", maxLines = 1, softWrap = false) }
                )
                NavigationBarItem(
                    selected = bottomTab == 4,
                    onClick = { bottomTab = 4 },
                    icon = { Icon(MkvIcons.Settings, contentDescription = "Settings") },
                    label = { Text("Settings", maxLines = 1, softWrap = false) }
                )
            }
        },
        floatingActionButton = {
            if (bottomTab == 0) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FloatingActionButton(
                        onClick = {
                            if (muxerSection == MuxerSection.ATTACHMENTS) {
                                attachmentPicker.launch(arrayOf("*/*"))
                            } else {
                                multiFilePicker.launch(arrayOf("*/*"))
                            }
                        },
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ) {
                        Icon(
                            MkvIcons.Add,
                            contentDescription = if (muxerSection == MuxerSection.ATTACHMENTS) "Add Attachments" else "Add Files"
                        )
                    }

                    ExtendedFloatingActionButton(
                        onClick = {
                            if (sources.isEmpty()) {
                                statusText = "Add media files first using the + button."
                            } else {
                                showExportSheet = true
                            }
                        },
                        icon = { Icon(MkvIcons.Play, contentDescription = null) },
                        text = { Text(if (isAppendMode) "Join Parts" else "Export ${outputContainer.ext.uppercase()}") }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when (bottomTab) {
                0 -> MuxerScreen(
                    section = muxerSection,
                    onSelectSection = { muxerSection = it },
                    sources = sources,
                    tracks = tracks,
                    attachments = attachments,
                    isAppendMode = isAppendMode,
                    isProcessing = isProcessing,
                    onToggleAppendMode = { append ->
                        isAppendMode = append
                        val firstSource = sources.firstOrNull()
                        if (firstSource != null) {
                            val suffix = if (append) "_joined" else prefs.defaultOutputSuffix.ifBlank { "_muxed" }
                            val ext = if (append) "mkv" else outputContainer.ext
                            outputFileName = "${firstSource.name.substringBeforeLast('.')}$suffix.$ext"
                        }
                    },
                    onAddFiles = { multiFilePicker.launch(arrayOf("*/*")) },
                    onAddAttachments = { attachmentPicker.launch(arrayOf("*/*")) },
                    onRemoveSource = { src ->
                        sources = sources.filterNot { it.id == src.id }
                        tracks = tracks.filterNot { it.sourceId == src.id }
                        statusText = "Removed ${src.name}"
                    },
                    onMoveSource = { from, to ->
                        if (from in sources.indices && to in sources.indices && from != to) {
                            sources = sources.toMutableList().apply { add(to, removeAt(from)) }
                        }
                    },
                    onSelectAllTracks = { select ->
                        tracks = tracks.map { it.copy(selected = select) }
                    },
                    onToggleTrack = { track, checked ->
                        tracks = tracks.map { if (it.id == track.id) it.copy(selected = checked) else it }
                    },
                    onEditTrack = { editingTrack = it },
                    onMoveTrack = { from, to ->
                        if (from in tracks.indices && to in tracks.indices && from != to) {
                            tracks = tracks.toMutableList().apply { add(to, removeAt(from)) }
                        }
                    },
                    onExtractTrack = { track ->
                        val src = sources.find { it.id == track.sourceId } ?: return@MuxerScreen
                        isProcessing = true
                        statusText = "Extracting ${track.type} track..."
                        scope.launch(Dispatchers.IO) {
                            val res = MkvEngine.extractTrackToDownloads(context, src, track)
                            withContext(Dispatchers.Main) {
                                isProcessing = false
                                statusText = res.fold(onSuccess = { it }, onFailure = { "Extract Error: ${it.message}" })
                            }
                        }
                    },
                    onRemoveAttachment = { att ->
                        attachments = attachments.filterNot { it.id == att.id }
                        statusText = "Removed attachment ${att.name}"
                    }
                )

                1 -> ChaptersAndTagsScreen(
                    section = chaptersTagsSection,
                    onSelectSection = { chaptersTagsSection = it },
                    chapters = chapters,
                    primaryDurationMs = ((sources.firstOrNull()?.durationSec ?: 0.0) * 1000).toLong(),
                    onAddChapter = {
                        val nextStart = chapters.lastOrNull()?.endMs ?: 0L
                        chapters = chapters + ChapterItem(
                            startMs = nextStart,
                            endMs = nextStart + 60000L,
                            title = "Chapter ${chapters.size + 1}"
                        )
                    },
                    onAutoGenerate = { generated -> chapters = generated },
                    onImportChapters = { chapterImportPicker.launch(arrayOf("text/*", "application/xml", "*/*")) },
                    onExportChapters = { asXml ->
                        val base = sources.firstOrNull()?.name ?: outputFileName
                        scope.launch(Dispatchers.IO) {
                            val res = MkvEngine.exportChaptersToDownloads(context, chapters, base, asXml)
                            withContext(Dispatchers.Main) {
                                statusText = res.fold(onSuccess = { it }, onFailure = { "Chapter Export Error: ${it.message}" })
                            }
                        }
                    },
                    onEditChapter = { editingChapter = it },
                    onDeleteChapter = { ch -> chapters = chapters.filterNot { it.id == ch.id } },
                    tags = tags,
                    onAddTag = { key, value ->
                        if (key.isNotBlank() && value.isNotBlank()) {
                            tags = tags + TagEntry(key = key.trim(), value = value.trim())
                        }
                    },
                    onRemoveTag = { tag -> tags = tags.filterNot { it.id == tag.id } }
                )

                2 -> JobsScreen(
                    section = jobsSection,
                    onSelectSection = { jobsSection = it },
                    jobs = jobs,
                    history = history,
                    canQueueCurrent = if (isAppendMode) sources.size >= 2 else tracks.any { it.selected },
                    isProcessing = isProcessing,
                    onQueueCurrentWorkspace = {
                        jobs = jobs + buildCurrentMuxJob()
                        statusText = "Added job to Current Jobs queue."
                    },
                    onOpenBatchWizard = { showBatchWizard = true },
                    onRunQueue = { launchQueuedJobs(null) },
                    onRetryJob = { failedJob -> launchQueuedJobs(setOf(failedJob.id)) },
                    onRemoveJob = { job -> jobs = jobs.filterNot { it.id == job.id } },
                    onRemoveHistoryEntry = { entry ->
                        history = history.filterNot { it.id == entry.id }
                        MkvHistoryStore.save(context, history)
                    },
                    onClearHistory = {
                        history = emptyList()
                        MkvHistoryStore.save(context, emptyList())
                    }
                )

                3 -> ToolsScreen(
                    section = toolsSection,
                    onSelectSection = { toolsSection = it },
                    isProcessing = isProcessing,
                    headerSource = headerSource,
                    headerTracks = headerTracks,
                    headerTitle = headerTitle,
                    headerOutputName = headerOutputName,
                    canUseCurrentSource = sources.isNotEmpty(),
                    onPickHeaderFile = { headerFilePicker.launch(arrayOf("*/*")) },
                    onLoadCurrentForHeaderEdit = {
                        val first = sources.firstOrNull()
                        if (first != null) {
                            headerSource = first
                            headerTracks = tracks.filter { it.sourceId == first.id }
                            headerTitle = globalTitle
                            headerOutputName = "${first.name.substringBeforeLast('.')}_headers.mkv"
                            statusText = "Loaded ${first.name} into Header Editor."
                        }
                    },
                    onHeaderTitleChange = { headerTitle = it },
                    onHeaderOutputNameChange = { headerOutputName = it },
                    onEditHeaderTrack = { editingHeaderTrack = it },
                    onApplyHeaderEdits = {
                        val src = headerSource ?: return@ToolsScreen
                        if (prefs.notificationsEnabled && !hasNotifPermission) {
                            requestNotificationPermissionIfNeeded(forceAsk = false)
                        }
                        isProcessing = true
                        val jobTitle = "Header Edit: ${src.name}"
                        statusText = "Applying Matroska header edits..."
                        val startWall = System.currentTimeMillis()
                        if (prefs.notificationsEnabled) {
                            MkvJobNotifications.showProgress(context, jobTitle, 0f, "Calculating...", 0L)
                        }
                        scope.launch(Dispatchers.IO) {
                            val res = MkvEngine.applyHeaderEditsToDownloads(
                                context = context,
                                source = src,
                                editedTracks = headerTracks,
                                segmentTitle = headerTitle,
                                outputFileName = headerOutputName
                            ) { progress, etaText, elapsedMs ->
                                if (prefs.notificationsEnabled) {
                                    MkvJobNotifications.showProgress(context, jobTitle, progress, etaText, elapsedMs)
                                }
                            }
                            val elapsed = (System.currentTimeMillis() - startWall).coerceAtLeast(0L)
                            val ok = res.isSuccess
                            val msg = res.fold(onSuccess = { it }, onFailure = { "Header Edit Error: ${it.message}" })
                            withContext(Dispatchers.Main) {
                                isProcessing = false
                                statusText = msg
                                appendHistory(
                                    JobHistoryEntry(
                                        title = jobTitle,
                                        outputFileName = headerOutputName,
                                        containerLabel = "MKV Headers",
                                        tracksSummary = "${headerTracks.size} streams",
                                        succeeded = ok,
                                        resultMessage = msg,
                                        elapsedMs = elapsed
                                    )
                                )
                                if (prefs.notificationsEnabled) {
                                    MkvJobNotifications.showCompleted(
                                        context = context,
                                        jobId = "hdr_${System.currentTimeMillis()}",
                                        jobTitle = jobTitle,
                                        succeeded = ok,
                                        resultMessage = msg,
                                        elapsedMs = elapsed
                                    )
                                } else {
                                    MkvJobNotifications.dismissProgress(context)
                                }
                            }
                        }
                    },
                    infoDump = infoDump
                )

                4 -> SettingsScreen(
                    prefs = prefs,
                    hasNotificationPermission = hasNotifPermission,
                    manifestHasNotificationPermission = manifestHasNotifPerm,
                    onRequestNotificationPermission = {
                        if (!manifestHasNotifPerm) {
                            statusText = "Add POST_NOTIFICATIONS permission to AndroidManifest.xml first."
                        } else {
                            requestNotificationPermissionIfNeeded(forceAsk = true)
                        }
                    },
                    onOpenAndroidNotificationSettings = {
                        MkvJobNotifications.openAppNotificationSettings(context)
                    },
                    onSendTestNotification = {
                        val sent = MkvJobNotifications.sendTestNotification(context)
                        statusText = if (sent) {
                            "Sent test notification — tap it to open Job History."
                        } else {
                            "Notifications blocked — allow permission in System Settings."
                        }
                    },
                    onUpdatePrefs = { updated ->
                        val prevChaptersPref = prefs.preserveChaptersByDefault
                        onPrefsChange(updated)
                        if (prevChaptersPref != updated.preserveChaptersByDefault) {
                            keepChapters = updated.preserveChaptersByDefault
                        }
                    }
                )
            }
        }
    }

    if (showExportSheet) {
        ExportModalBottomSheet(
            isAppendMode = isAppendMode,
            sourcesCount = sources.size,
            selectedTracksCount = tracks.count { it.selected },
            attachmentsCount = attachments.size,
            chaptersCount = chapters.size,
            tagsCount = tags.size,
            globalTitle = globalTitle,
            onGlobalTitleChange = { globalTitle = it },
            outputFileName = outputFileName,
            onOutputFileNameChange = { outputFileName = it },
            outputContainer = outputContainer,
            onOutputContainerChange = { fmt ->
                outputContainer = fmt
                val base = outputFileName.substringBeforeLast('.')
                outputFileName = "$base.${fmt.ext}"
            },
            splitMode = splitMode,
            onSplitModeChange = { splitMode = it },
            splitValue = splitValue,
            onSplitValueChange = { splitValue = it },
            trimStart = trimStart,
            onTrimStartChange = { trimStart = it },
            trimEnd = trimEnd,
            onTrimEndChange = { trimEnd = it },
            keepChapters = keepChapters,
            onKeepChaptersChange = { keepChapters = it },
            keepAttachments = keepAttachments,
            onKeepAttachmentsChange = { keepAttachments = it },
            keepTags = keepTags,
            onKeepTagsChange = { keepTags = it },
            isProcessing = isProcessing,
            onDismiss = { showExportSheet = false },
            onQueueJob = {
                jobs = jobs + buildCurrentMuxJob()
                showExportSheet = false
                bottomTab = 2
                jobsSection = JobsSection.CURRENT
                statusText = "Added job to Current Jobs."
            },
            onStartExport = {
                val job = buildCurrentMuxJob()
                jobs = jobs + job
                showExportSheet = false
                bottomTab = 2
                jobsSection = JobsSection.CURRENT
                launchQueuedJobs(setOf(job.id))
            }
        )
    }

    if (showBatchWizard) {
        BatchRuleDialog(
            initialRule = pendingBatchRule,
            onDismiss = { showBatchWizard = false },
            onPickBatchFiles = { rule ->
                pendingBatchRule = rule
                showBatchWizard = false
                batchEpisodePicker.launch(arrayOf("*/*"))
            }
        )
    }

    editingTrack?.let { track ->
        TrackEditDialog(
            track = track,
            isHeaderEditOnly = false,
            onDismiss = { editingTrack = null },
            onSave = { updated ->
                tracks = tracks.map { if (it.id == track.id) updated else it }
                editingTrack = null
            }
        )
    }

    editingHeaderTrack?.let { track ->
        TrackEditDialog(
            track = track,
            isHeaderEditOnly = true,
            onDismiss = { editingHeaderTrack = null },
            onSave = { updated ->
                headerTracks = headerTracks.map { if (it.id == track.id) updated else it }
                editingHeaderTrack = null
            }
        )
    }

    editingChapter?.let { ch ->
        ChapterEditDialog(
            chapter = ch,
            onDismiss = { editingChapter = null },
            onSave = { updated ->
                chapters = chapters.map { if (it.id == ch.id) updated else it }
                editingChapter = null
            }
        )
    }
}
