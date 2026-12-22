package com.lumpyskate.mkvdroid

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private sealed interface UndoAction {
    data class TrackRemoved(val track: MediaTrack, val index: Int) : UndoAction
    data class SourceRemoved(val source: SourceFile, val sourceIndex: Int, val tracks: List<MediaTrack>) : UndoAction
    data class AttachmentRemoved(val attachment: AttachmentItem, val index: Int) : UndoAction
    data class ChapterRemoved(val chapter: ChapterItem, val index: Int) : UndoAction
    data class TagRemoved(val tag: TagEntry, val index: Int) : UndoAction
    data class TemplateApplied(
        val prevTracks: List<MediaTrack>,
        val prevContainer: OutputContainer,
        val prevFileName: String
    ) : UndoAction
}

class MainActivity : ComponentActivity() {
    private var notificationNavEvent by mutableStateOf<Pair<Long, JobsSection>?>(null)
    private var incomingShareEvent by mutableStateOf<Pair<Long, List<Uri>>?>(null)
    private var resumeTick by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MkvJobNotifications.ensureChannels(this)
        handleIncomingIntent(intent)
        setContent {
            val context = LocalContext.current
            var prefs by remember { mutableStateOf(MkvPrefsStore.load(context)) }

            MkvDroidTheme(themeMode = prefs.themeMode, accent = prefs.accent, language = prefs.language) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MkvToolNixApp(
                        prefs = prefs,
                        resumeTick = resumeTick,
                        notificationNavEvent = notificationNavEvent,
                        onNotificationNavHandled = { notificationNavEvent = null },
                        incomingShareEvent = incomingShareEvent,
                        onIncomingShareHandled = { incomingShareEvent = null },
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
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(incoming: Intent?) {
        if (incoming == null) return
        if (incoming.getBooleanExtra(MkvJobNotifications.EXTRA_OPEN_JOBS, false)) {
            val sub = incoming.getStringExtra(MkvJobNotifications.EXTRA_JOBS_SUBTAB)
            val targetSection = if (sub == MkvJobNotifications.SUBTAB_CURRENT) {
                JobsSection.CURRENT
            } else {
                JobsSection.HISTORY
            }
            notificationNavEvent = System.currentTimeMillis() to targetSection
            incoming.removeExtra(MkvJobNotifications.EXTRA_OPEN_JOBS)
            return
        }

        val sharedUris = extractSharedUris(incoming)
        if (sharedUris.isNotEmpty()) {
            incomingShareEvent = System.currentTimeMillis() to sharedUris
            incoming.action = Intent.ACTION_MAIN
        }
    }

    private fun extractSharedUris(intent: Intent): List<Uri> {
        val uris = mutableListOf<Uri>()
        when (intent.action) {
            Intent.ACTION_SEND -> {
                val single = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(Intent.EXTRA_STREAM)
                }
                if (single != null) uris.add(single)
            }
            Intent.ACTION_SEND_MULTIPLE -> {
                val list = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM)
                }
                if (list != null) uris.addAll(list)
            }
        }
        if (uris.isEmpty() && intent.clipData != null && (intent.action == Intent.ACTION_SEND || intent.action == Intent.ACTION_SEND_MULTIPLE)) {
            val clip = intent.clipData!!
            for (i in 0 until clip.itemCount) {
                clip.getItemAt(i).uri?.let { uris.add(it) }
            }
        }
        return uris.distinct()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MkvToolNixApp(
    prefs: MkvPreferences,
    resumeTick: Int,
    notificationNavEvent: Pair<Long, JobsSection>?,
    onNotificationNavHandled: () -> Unit,
    incomingShareEvent: Pair<Long, List<Uri>>?,
    onIncomingShareHandled: () -> Unit,
    onPrefsChange: (MkvPreferences) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val s = LocalMkvStrings.current
    val latestPrefs by rememberUpdatedState(prefs)
    val snackbarHostState = remember { SnackbarHostState() }
    var snackbarJob by remember { mutableStateOf<Job?>(null) }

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
    var infoDump by remember { mutableStateOf(s.inspectorNoMediaBody) }

    var templates by remember { mutableStateOf<List<TrackRuleTemplate>>(MkvTemplateStore.load(context)) }
    var showTemplatesSheet by remember { mutableStateOf(false) }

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
    var statusText by remember { mutableStateOf(s.initialStatusHint) }

    LaunchedEffect(prefs.language) {
        val allHints = AppLanguage.entries.map { MkvI18n.forLanguage(it).initialStatusHint }.toSet()
        val allCleared = AppLanguage.entries.map { MkvI18n.forLanguage(it).workspaceCleared }.toSet()
        val allEmptyInfo = AppLanguage.entries.map { MkvI18n.forLanguage(it).inspectorNoMediaBody }.toSet()
        if (sources.isEmpty() && (statusText in allHints || statusText in allCleared)) {
            statusText = s.initialStatusHint
        }
        if (sources.isEmpty() && (infoDump in allEmptyInfo || infoDump in allCleared)) {
            infoDump = s.inspectorNoMediaBody
        }
    }

    fun restoreUndo(action: UndoAction) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        when (action) {
            is UndoAction.TrackRemoved -> {
                if (tracks.none { it.id == action.track.id }) {
                    val mutable = tracks.toMutableList()
                    mutable.add(action.index.coerceIn(0, mutable.size), action.track)
                    tracks = mutable
                    statusText = "${s.statusRestoredPrefix} ${action.track.codec} [${action.track.language}]"
                }
            }
            is UndoAction.SourceRemoved -> {
                if (sources.none { it.id == action.source.id }) {
                    val mutable = sources.toMutableList()
                    mutable.add(action.sourceIndex.coerceIn(0, mutable.size), action.source)
                    sources = mutable
                    tracks = tracks + action.tracks
                    statusText = "${s.statusRestoredPrefix} ${action.source.name}"
                }
            }
            is UndoAction.AttachmentRemoved -> {
                if (attachments.none { it.id == action.attachment.id }) {
                    val mutable = attachments.toMutableList()
                    mutable.add(action.index.coerceIn(0, mutable.size), action.attachment)
                    attachments = mutable
                    statusText = "${s.statusRestoredPrefix} ${action.attachment.name}"
                }
            }
            is UndoAction.ChapterRemoved -> {
                if (chapters.none { it.id == action.chapter.id }) {
                    val mutable = chapters.toMutableList()
                    mutable.add(action.index.coerceIn(0, mutable.size), action.chapter)
                    chapters = mutable
                    statusText = "${s.statusRestoredPrefix} ${action.chapter.title}"
                }
            }
            is UndoAction.TagRemoved -> {
                if (tags.none { it.id == action.tag.id }) {
                    val mutable = tags.toMutableList()
                    mutable.add(action.index.coerceIn(0, mutable.size), action.tag)
                    tags = mutable
                    statusText = "${s.statusRestoredPrefix} ${action.tag.key}"
                }
            }
            is UndoAction.TemplateApplied -> {
                tracks = action.prevTracks
                outputContainer = action.prevContainer
                outputFileName = action.prevFileName
                statusText = s.statusTemplateReverted
            }
        }
    }

    fun showUndoSnackbar(message: String, action: UndoAction) {
        snackbarJob?.cancel()
        snackbarJob = scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = s.undo,
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                restoreUndo(action)
            }
        }
    }

    fun showShareSnackbar(message: String, uriString: String, mimeType: String, fileName: String) {
        snackbarJob?.cancel()
        snackbarJob = scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = if (uriString.isNotBlank()) s.share else null,
                duration = SnackbarDuration.Long
            )
            if (result == SnackbarResult.ActionPerformed && uriString.isNotBlank()) {
                val ok = MkvEngine.shareOutputUri(context, uriString, mimeType, fileName)
                if (!ok) statusText = s.statusShareUnavailable
            }
        }
    }

    fun appendHistory(entry: JobHistoryEntry) {
        val updated = listOf(entry) + history
        history = updated.take(60)
        MkvHistoryStore.save(context, history)
    }

    fun inspectAndMergeUris(uris: List<Uri>, fromShareMenu: Boolean = false) {
        if (uris.isEmpty()) return
        statusText = "${s.statusProcessingPrefix} (${uris.size})"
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
                if (fromShareMenu) {
                    bottomTab = 0
                    muxerSection = MuxerSection.STREAMS
                }
                statusText = if (res.sources.isEmpty()) {
                    s.statusHeaderReadFailed
                } else {
                    "${s.tracksTitle}: ${res.tracks.size} (${res.sources.size} ${s.sourceFilesTitle.lowercase()})"
                }
            }
        }
    }

    LaunchedEffect(incomingShareEvent) {
        incomingShareEvent?.let { (_, sharedUris) ->
            inspectAndMergeUris(sharedUris, fromShareMenu = true)
            onIncomingShareHandled()
        }
    }

    suspend fun executeAndTrackJob(job: MuxJob) {
        val startMs = System.currentTimeMillis()
        MkvEngine.resetCancelFlag()
        withContext(Dispatchers.Main) {
            jobs = jobs.map {
                if (it.id == job.id) it.copy(status = JobStatus.RUNNING, progress = 0f, etaText = s.preparing, elapsedMs = 0L, resultMessage = "")
                else it
            }
            statusText = "${s.statusProcessingPrefix} ${job.title}"
            if (latestPrefs.notificationsEnabled) {
                MkvJobNotifications.showProgress(context, job.title, 0f, s.calculating, 0L)
            }
        }

        val outcome = MkvEngine.runMuxJob(context, job) { progress, etaText, elapsedMs ->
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
        val summary = if (job.isAppendMode) "${job.sources.size} parts" else "${job.activeTracks.size} tracks"

        withContext(Dispatchers.Main) {
            if (outcome.succeeded) {
                jobs = jobs.filterNot { it.id == job.id }
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                showShareSnackbar(outcome.message, outcome.outputUriString, outcome.mimeType, job.outputFileName)
            } else {
                val nextStatus = if (outcome.cancelled) JobStatus.CANCELLED else JobStatus.FAILED
                jobs = jobs.map {
                    if (it.id == job.id) it.copy(status = nextStatus, progress = 0f, etaText = "", resultMessage = outcome.message)
                    else it
                }
            }
            appendHistory(
                JobHistoryEntry(
                    title = job.title,
                    outputFileName = job.outputFileName,
                    containerLabel = job.outputContainer.label,
                    tracksSummary = summary,
                    succeeded = outcome.succeeded,
                    cancelled = outcome.cancelled,
                    outputUriString = outcome.outputUriString,
                    mimeType = outcome.mimeType,
                    resultMessage = outcome.message,
                    elapsedMs = totalElapsed
                )
            )
            statusText = when {
                outcome.succeeded -> outcome.message
                outcome.cancelled -> "${s.jobStatusCancelled}: ${job.title}"
                else -> "${s.jobStatusFailed}: ${outcome.message}"
            }
            if (latestPrefs.notificationsEnabled) {
                MkvJobNotifications.showCompleted(
                    context = context,
                    jobId = job.id,
                    jobTitle = job.title,
                    succeeded = outcome.succeeded,
                    cancelled = outcome.cancelled,
                    resultMessage = outcome.message,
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
                    (job.status == JobStatus.PENDING || job.status == JobStatus.FAILED || job.status == JobStatus.CANCELLED)
            }
            for (job in snapshot) {
                if (MkvEngine.isCancelRequested() && snapshot.size > 1) break
                executeAndTrackJob(job)
            }
            MkvEngine.resetCancelFlag()
            withContext(Dispatchers.Main) {
                isProcessing = false
                if (snapshot.isEmpty()) {
                    statusText = s.statusNoPendingJobs
                }
            }
        }
    }

    val multiFilePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris -> inspectAndMergeUris(uris, fromShareMenu = false) }

    val attachmentPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            val added = uris.map { uri ->
                val name = MkvEngine.resolveDisplayName(context, uri, "attachment.bin")
                val size = MkvEngine.resolveFileSize(context, uri)
                AttachmentItem(uri = uri, name = name, mimeType = MkvEngine.detectAttachmentMime(name), sizeBytes = size)
            }
            attachments = attachments + added
            statusText = "${s.segAttachments}: +${added.size}"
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

            statusText = s.preparing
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
                    statusText = "${s.statusAddedToQueue} (${createdJobs.size})"
                }
            }
        }
    }

    val headerFilePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            statusText = s.statusReadingHeaders
            scope.launch(Dispatchers.IO) {
                val res = MkvEngine.inspectFiles(context, listOf(uri), 0)
                withContext(Dispatchers.Main) {
                    val src = res.sources.firstOrNull()
                    if (src != null) {
                        headerSource = src
                        headerTracks = res.tracks
                        headerTitle = res.segmentTitle
                        headerOutputName = "${src.name.substringBeforeLast('.')}_headers.mkv"
                        statusText = "${s.headerEditorTitle}: ${src.name}"
                    } else {
                        statusText = s.statusHeaderReadFailed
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
                        statusText = "${s.segChapters}: ${parsed.size}"
                    } else {
                        statusText = s.statusNoChaptersFound
                    }
                }
            }
        }
    }

    fun applyTrackTemplate(template: TrackRuleTemplate) {
        val prevSnapshot = UndoAction.TemplateApplied(
            prevTracks = tracks,
            prevContainer = outputContainer,
            prevFileName = outputFileName
        )
        val allowedLangs = template.preferredLanguagesCsv
            .split(",")
            .map { it.trim().lowercase() }
            .filter { it.isNotBlank() }
            .toSet()

        var markedDefaultAudio = false
        val updatedTracks = tracks.map { track ->
            val typeKept = when (track.type) {
                "video" -> template.keepVideo
                "audio" -> template.keepAudio
                "subtitle" -> template.keepSubtitles
                else -> false
            }
            val langMatches = allowedLangs.isEmpty() || track.type == "video" || track.language.lowercase() in allowedLangs
            val selected = typeKept && langMatches

            val setDefault = if (template.autoDefaultFirstAudio && selected && track.type == "audio" && !markedDefaultAudio) {
                markedDefaultAudio = true
                true
            } else {
                track.isDefault
            }
            val setForced = if (template.autoForcedMatch && selected && track.type == "subtitle" && allowedLangs.isNotEmpty() && track.language.lowercase() in allowedLangs) {
                true
            } else {
                track.isForced
            }
            track.copy(selected = selected, isDefault = setDefault, isForced = setForced)
        }

        tracks = updatedTracks
        outputContainer = template.defaultContainer
        val firstBase = sources.firstOrNull()?.name?.substringBeforeLast('.') ?: outputFileName.substringBeforeLast('.')
        outputFileName = "$firstBase${template.filenameSuffix}.${template.defaultContainer.ext}"
        statusText = "${s.apply}: ${template.name}"
        showUndoSnackbar("${s.apply}: ${template.name}", prevSnapshot)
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

    val (estimatedBytes, isEstimateApprox) = remember(
        sources, tracks, attachments, trimStart, trimEnd, outputContainer, isAppendMode, keepAttachments
    ) {
        MkvEngine.estimateOutputSizeBytes(
            sources = sources,
            activeTracks = tracks.filter { it.selected },
            attachments = attachments,
            trimStart = trimStart,
            trimEnd = trimEnd,
            outputContainer = outputContainer,
            isAppendMode = isAppendMode,
            keepAttachments = keepAttachments
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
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
                                infoDump = s.workspaceCleared
                                globalTitle = ""
                                outputFileName = "output${prefs.defaultOutputSuffix.ifBlank { "_muxed" }}.${outputContainer.ext}"
                                splitMode = SplitMode.NONE
                                splitValue = ""
                                trimStart = ""
                                trimEnd = ""
                                keepChapters = prefs.preserveChaptersByDefault
                                statusText = s.workspaceCleared
                            }) { Text(s.clear) }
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
                    onClick = {
                        if (bottomTab != 0) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        bottomTab = 0
                    },
                    icon = { Icon(MkvIcons.Workspace, contentDescription = s.navMuxer) },
                    label = { Text(s.navMuxer, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) }
                )
                NavigationBarItem(
                    selected = bottomTab == 1,
                    onClick = {
                        if (bottomTab != 1) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        bottomTab = 1
                    },
                    icon = { Icon(MkvIcons.Edit, contentDescription = s.navChapters) },
                    label = { Text(s.navChapters, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) }
                )
                NavigationBarItem(
                    selected = bottomTab == 2,
                    onClick = {
                        if (bottomTab != 2) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        bottomTab = 2
                    },
                    icon = { Icon(MkvIcons.Queue, contentDescription = s.navJobs) },
                    label = { Text(s.navJobs, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) }
                )
                NavigationBarItem(
                    selected = bottomTab == 3,
                    onClick = {
                        if (bottomTab != 3) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        bottomTab = 3
                    },
                    icon = { Icon(MkvIcons.Tools, contentDescription = s.navTools) },
                    label = { Text(s.navTools, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) }
                )
                NavigationBarItem(
                    selected = bottomTab == 4,
                    onClick = {
                        if (bottomTab != 4) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        bottomTab = 4
                    },
                    icon = { Icon(MkvIcons.Settings, contentDescription = s.navSettings) },
                    label = { Text(s.navSettings, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) }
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
                            contentDescription = if (muxerSection == MuxerSection.ATTACHMENTS) s.addAttachment else s.addFiles
                        )
                    }

                    ExtendedFloatingActionButton(
                        onClick = {
                            if (sources.isEmpty()) {
                                statusText = s.statusAddMediaFirst
                            } else {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showExportSheet = true
                            }
                        },
                        icon = { Icon(MkvIcons.Play, contentDescription = null) },
                        text = { Text(if (isAppendMode) s.joinPartsMode else "${s.export} ${outputContainer.ext.uppercase()}") }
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
            AnimatedContent(
                targetState = bottomTab,
                transitionSpec = {
                    fadeIn(tween(180)) togetherWith fadeOut(tween(130))
                },
                label = "mainTabTransition"
            ) { tab ->
                when (tab) {
                    0 -> MuxerScreen(
                        section = muxerSection,
                        onSelectSection = { muxerSection = it },
                        sources = sources,
                        tracks = tracks,
                        attachments = attachments,
                        templatesCount = templates.size,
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
                        onOpenTemplates = { showTemplatesSheet = true },
                        onRemoveSource = { src ->
                            val srcIdx = sources.indexOfFirst { it.id == src.id }
                            val removedTracks = tracks.filter { it.sourceId == src.id }
                            sources = sources.filterNot { it.id == src.id }
                            tracks = tracks.filterNot { it.sourceId == src.id }
                            statusText = "${s.statusRemovedPrefix} ${src.name}"
                            showUndoSnackbar("${s.statusRemovedPrefix} ${src.name}", UndoAction.SourceRemoved(src, srcIdx.coerceAtLeast(0), removedTracks))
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
                            statusText = "${s.statusExtractingPrefix} ${track.codec} [${track.language}]"
                            scope.launch(Dispatchers.IO) {
                                val res = MkvEngine.extractTrackToDownloads(context, src, track)
                                withContext(Dispatchers.Main) {
                                    isProcessing = false
                                    statusText = res.fold(onSuccess = { it }, onFailure = { "${s.jobStatusFailed}: ${it.message}" })
                                }
                            }
                        },
                        onRemoveTrack = { track ->
                            val idx = tracks.indexOfFirst { it.id == track.id }
                            if (idx >= 0) {
                                tracks = tracks.filterNot { it.id == track.id }
                                statusText = "${s.statusRemovedPrefix} ${track.codec} [${track.language}]"
                                showUndoSnackbar("${s.statusRemovedPrefix} ${track.codec} [${track.language}]", UndoAction.TrackRemoved(track, idx))
                            }
                        },
                        onRemoveAttachment = { att ->
                            val idx = attachments.indexOfFirst { it.id == att.id }
                            attachments = attachments.filterNot { it.id == att.id }
                            statusText = "${s.statusRemovedPrefix} ${att.name}"
                            showUndoSnackbar("${s.statusRemovedPrefix} ${att.name}", UndoAction.AttachmentRemoved(att, idx.coerceAtLeast(0)))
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
                                    statusText = res.fold(onSuccess = { it }, onFailure = { "${s.jobStatusFailed}: ${it.message}" })
                                }
                            }
                        },
                        onEditChapter = { editingChapter = it },
                        onDeleteChapter = { ch ->
                            val idx = chapters.indexOfFirst { it.id == ch.id }
                            chapters = chapters.filterNot { it.id == ch.id }
                            showUndoSnackbar("${s.statusRemovedPrefix} '${ch.title}'", UndoAction.ChapterRemoved(ch, idx.coerceAtLeast(0)))
                        },
                        tags = tags,
                        onAddTag = { key, value ->
                            if (key.isNotBlank() && value.isNotBlank()) {
                                tags = tags + TagEntry(key = key.trim(), value = value.trim())
                            }
                        },
                        onRemoveTag = { tag ->
                            val idx = tags.indexOfFirst { it.id == tag.id }
                            tags = tags.filterNot { it.id == tag.id }
                            showUndoSnackbar("${s.statusRemovedPrefix} '${tag.key}'", UndoAction.TagRemoved(tag, idx.coerceAtLeast(0)))
                        }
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
                            statusText = s.statusAddedToQueue
                        },
                        onOpenBatchWizard = { showBatchWizard = true },
                        onRunQueue = { launchQueuedJobs(null) },
                        onCancelRunningJob = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            MkvEngine.cancelActiveJob()
                            statusText = s.statusCancelling
                        },
                        onRetryJob = { failedJob ->
                            jobs = jobs.map {
                                if (it.id == failedJob.id) it.copy(status = JobStatus.PENDING, progress = 0f, etaText = "", resultMessage = "")
                                else it
                            }
                            launchQueuedJobs(setOf(failedJob.id))
                        },
                        onRemoveJob = { job -> jobs = jobs.filterNot { it.id == job.id } },
                        onShareHistoryEntry = { entry ->
                            val ok = MkvEngine.shareOutputUri(context, entry.outputUriString, entry.mimeType, entry.outputFileName)
                            if (!ok) statusText = s.statusShareUnavailable
                        },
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
                                statusText = "${s.headerEditorTitle}: ${first.name}"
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
                            val jobTitle = "${s.segHeaders}: ${src.name}"
                            statusText = s.statusApplyingHeaders
                            val startWall = System.currentTimeMillis()
                            if (prefs.notificationsEnabled) {
                                MkvJobNotifications.showProgress(context, jobTitle, 0f, s.calculating, 0L)
                            }
                            scope.launch(Dispatchers.IO) {
                                val outcome = MkvEngine.applyHeaderEditsToDownloads(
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
                                withContext(Dispatchers.Main) {
                                    isProcessing = false
                                    statusText = outcome.message
                                    if (outcome.succeeded) {
                                        showShareSnackbar(outcome.message, outcome.outputUriString, outcome.mimeType, headerOutputName)
                                    }
                                    appendHistory(
                                        JobHistoryEntry(
                                            title = jobTitle,
                                            outputFileName = headerOutputName,
                                            containerLabel = "MKV Headers",
                                            tracksSummary = "${headerTracks.size} streams",
                                            succeeded = outcome.succeeded,
                                            cancelled = outcome.cancelled,
                                            outputUriString = outcome.outputUriString,
                                            mimeType = outcome.mimeType,
                                            resultMessage = outcome.message,
                                            elapsedMs = elapsed
                                        )
                                    )
                                    if (prefs.notificationsEnabled) {
                                        MkvJobNotifications.showCompleted(
                                            context = context,
                                            jobId = "hdr_${System.currentTimeMillis()}",
                                            jobTitle = jobTitle,
                                            succeeded = outcome.succeeded,
                                            cancelled = outcome.cancelled,
                                            resultMessage = outcome.message,
                                            elapsedMs = elapsed
                                        )
                                    } else {
                                        MkvJobNotifications.dismissProgress(context)
                                    }
                                }
                            }
                        },
                        infoDump = infoDump,
                        sources = sources,
                        tracks = tracks,
                        chapters = chapters,
                        tags = tags,
                        attachments = attachments,
                        globalTitle = globalTitle
                    )

                    4 -> SettingsScreen(
                        prefs = prefs,
                        hasNotificationPermission = hasNotifPermission,
                        manifestHasNotificationPermission = manifestHasNotifPerm,
                        onRequestNotificationPermission = {
                            if (!manifestHasNotifPerm) {
                                statusText = s.manifestPermMissingTitle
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
                                s.sendTestAlert
                            } else {
                                s.systemSettings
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
            estimatedBytes = estimatedBytes,
            isEstimateApproximate = isEstimateApprox,
            onDismiss = { showExportSheet = false },
            onQueueJob = {
                jobs = jobs + buildCurrentMuxJob()
                showExportSheet = false
                bottomTab = 2
                jobsSection = JobsSection.CURRENT
                statusText = s.statusAddedToQueue
            },
            onStartExport = {
                val job = buildCurrentMuxJob()
                jobs = jobs + job
                showExportSheet = false
                bottomTab = 2
                jobsSection = JobsSection.CURRENT
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                launchQueuedJobs(setOf(job.id))
            }
        )
    }

    if (showTemplatesSheet) {
        TemplatesModalBottomSheet(
            templates = templates,
            onApplyTemplate = { applyTrackTemplate(it) },
            onSaveTemplate = { newTpl ->
                val updated = listOf(newTpl) + templates
                templates = updated
                MkvTemplateStore.save(context, updated)
                statusText = "${s.save}: ${newTpl.name}"
            },
            onDeleteTemplate = { tpl ->
                val updated = templates.filterNot { it.id == tpl.id }
                templates = updated
                MkvTemplateStore.save(context, updated)
                statusText = "${s.statusRemovedPrefix} ${tpl.name}"
            },
            onDismiss = { showTemplatesSheet = false }
        )
    }

    if (showBatchWizard) {
        BatchRuleDialog(
            initialRule = pendingBatchRule,
            templates = templates,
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
