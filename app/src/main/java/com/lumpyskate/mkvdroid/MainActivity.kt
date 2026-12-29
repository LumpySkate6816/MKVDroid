package com.lumpyskate.mkvdroid

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.BackEventCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

sealed interface UndoAction {
    data class TrackRemoved(
        val track: MediaTrack,
        val index: Int,
        val removedSource: SourceFile? = null,
        val removedSourceIndex: Int = 0,
        val clearedChapters: List<ChapterItem> = emptyList(),
        val clearedTags: List<TagEntry> = emptyList(),
        val clearedGlobalTitle: String = "",
        val clearedInfoDump: String = ""
    ) : UndoAction
    data class SourceRemoved(
        val source: SourceFile,
        val sourceIndex: Int,
        val tracks: List<MediaTrack>,
        val clearedChapters: List<ChapterItem> = emptyList(),
        val clearedTags: List<TagEntry> = emptyList(),
        val clearedGlobalTitle: String = "",
        val clearedInfoDump: String = ""
    ) : UndoAction
    data class AttachmentRemoved(val attachment: AttachmentItem, val index: Int) : UndoAction
    data class ChapterRemoved(val chapter: ChapterItem, val index: Int) : UndoAction
    data class TagRemoved(val tag: TagEntry, val index: Int) : UndoAction
    data class TemplateApplied(
        val prevTracks: List<MediaTrack>,
        val prevContainer: OutputContainer,
        val prevFileName: String
    ) : UndoAction
}

data class PendingShareBanner(
    val id: String = UUID.randomUUID().toString(),
    val message: String,
    val uriString: String,
    val mimeType: String,
    val fileName: String
)

class MkvWorkspaceViewModel : ViewModel() {
    val vmScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var initialized = false
    private val timeFormatter = SimpleDateFormat("HH:mm:ss", Locale.US)

    var bottomTab by mutableIntStateOf(0)
    var muxerSection by mutableStateOf(MuxerSection.STREAMS)
    var jobsSection by mutableStateOf(JobsSection.CURRENT)
    var toolsSection by mutableStateOf(ToolsSection.HEADER_EDITOR)
    var chaptersTagsSection by mutableStateOf(ChaptersTagsSection.CHAPTERS)

    var askedNotifOnce by mutableStateOf(false)

    var sources by mutableStateOf<List<SourceFile>>(emptyList())
    var tracks by mutableStateOf<List<MediaTrack>>(emptyList())
    var attachments by mutableStateOf<List<AttachmentItem>>(emptyList())
    var chapters by mutableStateOf<List<ChapterItem>>(emptyList())
    var tags by mutableStateOf<List<TagEntry>>(emptyList())
    var infoDump by mutableStateOf("")

    var templates by mutableStateOf<List<TrackRuleTemplate>>(emptyList())
    var showTemplatesSheet by mutableStateOf(false)

    var jobs by mutableStateOf<List<MuxJob>>(emptyList())
    var history by mutableStateOf<List<JobHistoryEntry>>(emptyList())
    var historyJobSnapshots by mutableStateOf<Map<String, MuxJob>>(emptyMap())

    var showBatchWizard by mutableStateOf(false)
    var pendingBatchRule by mutableStateOf(BatchRuleConfig())

    var headerSource by mutableStateOf<SourceFile?>(null)
    var headerTracks by mutableStateOf<List<MediaTrack>>(emptyList())
    var headerTitle by mutableStateOf("")
    var headerOutputName by mutableStateOf("")
    var editingHeaderTrack by mutableStateOf<MediaTrack?>(null)

    var editingTrack by mutableStateOf<MediaTrack?>(null)
    var editingChapter by mutableStateOf<ChapterItem?>(null)

    var isAppendMode by mutableStateOf(false)
    var globalTitle by mutableStateOf("")
    var outputContainer by mutableStateOf(OutputContainer.MKV)
    var outputFileName by mutableStateOf("output_muxed.mkv")
    var splitMode by mutableStateOf(SplitMode.NONE)
    var splitValue by mutableStateOf("")
    var trimStart by mutableStateOf("")
    var trimEnd by mutableStateOf("")
    var keepChapters by mutableStateOf(true)
    var keepAttachments by mutableStateOf(true)
    var keepTags by mutableStateOf(true)
    var showExportSheet by mutableStateOf(false)

    var showLogSheet by mutableStateOf(false)
    var confirmClearWorkspace by mutableStateOf(false)
    var confirmClearHistory by mutableStateOf(false)

    var isProcessing by mutableStateOf(false)
    var statusText by mutableStateOf("")
    var statusLogs by mutableStateOf<List<StatusLogEntry>>(emptyList())

    var pendingShareBanner by mutableStateOf<PendingShareBanner?>(null)

    fun initOnce(context: Context, prefs: MkvPreferences, initialStrings: MkvStrings) {
        if (initialized) return
        initialized = true
        val appContext = context.applicationContext
        templates = MkvTemplateStore.load(appContext)
        history = MkvHistoryStore.load(appContext)
        outputFileName = "output${prefs.defaultOutputSuffix.ifBlank { "_muxed" }}.mkv"
        keepChapters = prefs.preserveChaptersByDefault
        infoDump = initialStrings.inspectorNoMediaBody
        recordStatus(initialStrings.initialStatusHint)
    }

    fun recordStatus(message: String) {
        statusText = message
        val trimmed = message.trim()
        if (trimmed.isNotEmpty() && statusLogs.firstOrNull()?.message != trimmed) {
            val now = synchronized(timeFormatter) { timeFormatter.format(Date()) }
            statusLogs = (listOf(StatusLogEntry(timeLabel = now, message = trimmed)) + statusLogs).take(80)
        }
    }

    fun clearLogs() {
        statusLogs = emptyList()
    }

    fun appendHistory(appContext: Context, entry: JobHistoryEntry, snapshotJob: MuxJob? = null) {
        val updated = (listOf(entry) + history).take(60)
        history = updated
        if (snapshotJob != null) {
            val validIds = updated.map { it.id }.toSet()
            historyJobSnapshots = (historyJobSnapshots + (entry.id to snapshotJob))
                .filterKeys { it in validIds }
        }
        MkvHistoryStore.save(appContext, history)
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

    fun duplicateJob(job: MuxJob, strings: MkvStrings) {
        if (job.status == JobStatus.RUNNING) return
        val clone = job.copy(
            id = UUID.randomUUID().toString(),
            title = if (job.title.endsWith(" (2)")) job.title else "${job.title} (2)",
            status = JobStatus.PENDING,
            progress = 0f,
            etaText = "",
            elapsedMs = 0L,
            resultMessage = ""
        )
        jobs = jobs + clone
        recordStatus("${strings.statusDuplicatedPrefix} ${job.title}")
    }

    fun duplicateHistoryEntry(entry: JobHistoryEntry, strings: MkvStrings) {
        val snap = historyJobSnapshots[entry.id] ?: return
        val clone = snap.copy(
            id = UUID.randomUUID().toString(),
            title = if (snap.title.endsWith(" (2)")) snap.title else "${snap.title} (2)",
            status = JobStatus.PENDING,
            progress = 0f,
            etaText = "",
            elapsedMs = 0L,
            resultMessage = ""
        )
        jobs = jobs + clone
        jobsSection = JobsSection.CURRENT
        recordStatus("${strings.statusDuplicatedPrefix} ${entry.title}")
    }

    suspend fun executeAndTrackJob(
        appContext: Context,
        job: MuxJob,
        latestPrefs: () -> MkvPreferences,
        latestStrings: () -> MkvStrings
    ) {
        val startMs = System.currentTimeMillis()
        MkvEngine.resetCancelFlag()
        withContext(Dispatchers.Main.immediate) {
            val s = latestStrings()
            jobs = jobs.map {
                if (it.id == job.id) it.copy(status = JobStatus.RUNNING, progress = 0f, etaText = s.preparing, elapsedMs = 0L, resultMessage = "")
                else it
            }
            recordStatus("${s.statusProcessingPrefix} ${job.title}")
            if (latestPrefs().notificationsEnabled) {
                MkvJobNotifications.showProgress(appContext, job.title, 0f, s.calculating, 0L)
            }
        }

        val outcome = MkvEngine.runMuxJob(appContext, job) { progress, etaText, elapsedMs ->
            vmScope.launch(Dispatchers.Main.immediate) {
                jobs = jobs.map {
                    if (it.id == job.id) it.copy(progress = progress, etaText = etaText, elapsedMs = elapsedMs)
                    else it
                }
            }
            if (latestPrefs().notificationsEnabled) {
                MkvJobNotifications.showProgress(appContext, job.title, progress, etaText, elapsedMs)
            }
        }

        val totalElapsed = (System.currentTimeMillis() - startMs).coerceAtLeast(0L)
        val summary = if (job.isAppendMode) "${job.sources.size} parts" else "${job.activeTracks.size} tracks"

        withContext(Dispatchers.Main.immediate) {
            val s = latestStrings()
            val prefsNow = latestPrefs()
            if (outcome.succeeded) {
                jobs = jobs.filterNot { it.id == job.id }
                pendingShareBanner = PendingShareBanner(
                    message = outcome.message,
                    uriString = outcome.outputUriString,
                    mimeType = outcome.mimeType,
                    fileName = job.outputFileName
                )
            } else {
                val nextStatus = if (outcome.cancelled) JobStatus.CANCELLED else JobStatus.FAILED
                jobs = jobs.map {
                    if (it.id == job.id) it.copy(status = nextStatus, progress = 0f, etaText = "", resultMessage = outcome.message)
                    else it
                }
            }
            val entry = JobHistoryEntry(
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
            appendHistory(appContext, entry, job)
            recordStatus(
                when {
                    outcome.succeeded -> outcome.message
                    outcome.cancelled -> "${s.jobStatusCancelled}: ${job.title}"
                    else -> "${s.jobStatusFailed}: ${outcome.message}"
                }
            )
            if (prefsNow.notificationsEnabled) {
                MkvJobNotifications.showCompleted(
                    context = appContext,
                    jobId = job.id,
                    jobTitle = job.title,
                    succeeded = outcome.succeeded,
                    cancelled = outcome.cancelled,
                    resultMessage = outcome.message,
                    elapsedMs = totalElapsed
                )
            } else {
                MkvJobNotifications.dismissProgress(appContext)
            }
        }
    }

    fun launchQueuedJobs(
        appContext: Context,
        targetJobIds: Set<String>? = null,
        latestPrefs: () -> MkvPreferences,
        latestStrings: () -> MkvStrings
    ) {
        if (isProcessing) return
        isProcessing = true
        vmScope.launch(Dispatchers.IO) {
            val snapshot = jobs.filter { job ->
                (targetJobIds == null || job.id in targetJobIds) &&
                    (job.status == JobStatus.PENDING || job.status == JobStatus.FAILED || job.status == JobStatus.CANCELLED)
            }
            for (job in snapshot) {
                if (MkvEngine.isCancelRequested() && snapshot.size > 1) break
                executeAndTrackJob(appContext, job, latestPrefs, latestStrings)
            }
            MkvEngine.resetCancelFlag()
            withContext(Dispatchers.Main.immediate) {
                isProcessing = false
                if (snapshot.isEmpty()) {
                    recordStatus(latestStrings().statusNoPendingJobs)
                }
            }
        }
    }

    override fun onCleared() {
        vmScope.cancel()
        super.onCleared()
    }
}

class MainActivity : ComponentActivity() {
    private var notificationNavEvent by mutableStateOf<Pair<Long, JobsSection>?>(null)
    private var incomingShareEvent by mutableStateOf<Pair<Long, List<Uri>>?>(null)
    private var resumeTick by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MkvJobNotifications.ensureChannels(this)
        handleIncomingIntent(intent)
        val workspaceVm = ViewModelProvider(this)[MkvWorkspaceViewModel::class.java]

        setContent {
            val context = LocalContext.current
            var prefs by remember { mutableStateOf(MkvPrefsStore.load(context)) }

            MkvDroidTheme(themeMode = prefs.themeMode, accent = prefs.accent, language = prefs.language) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MkvToolNixApp(
                        vm = workspaceVm,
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
    vm: MkvWorkspaceViewModel,
    prefs: MkvPreferences,
    resumeTick: Int,
    notificationNavEvent: Pair<Long, JobsSection>?,
    onNotificationNavHandled: () -> Unit,
    incomingShareEvent: Pair<Long, List<Uri>>?,
    onIncomingShareHandled: () -> Unit,
    onPrefsChange: (MkvPreferences) -> Unit
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val uiScope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val clipboardManager = LocalClipboardManager.current
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    val s = LocalMkvStrings.current
    val latestPrefsState = rememberUpdatedState(prefs)
    val latestStringsState = rememberUpdatedState(s)

    LaunchedEffect(Unit) {
        vm.initOnce(context, prefs, s)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    var snackbarJob by remember { mutableStateOf<Job?>(null) }

    val manifestHasNotifPerm = remember { MkvJobNotifications.isManifestPermissionDeclared(context) }
    var hasNotifPermission by remember { mutableStateOf(MkvJobNotifications.canPost(context)) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted || MkvJobNotifications.canPost(context)
    }

    fun requestNotificationPermissionIfNeeded(forceAsk: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val current = MkvJobNotifications.canPost(context)
            hasNotifPermission = current
            if (!current && manifestHasNotifPerm && (forceAsk || !vm.askedNotifOnce)) {
                vm.askedNotifOnce = true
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
            vm.bottomTab = 2
            vm.jobsSection = targetSection
            onNotificationNavHandled()
        }
    }

    LaunchedEffect(prefs.language) {
        val allHints = AppLanguage.entries.map { MkvI18n.forLanguage(it).initialStatusHint }.toSet()
        val allCleared = AppLanguage.entries.map { MkvI18n.forLanguage(it).workspaceCleared }.toSet()
        val allEmptyInfo = AppLanguage.entries.map { MkvI18n.forLanguage(it).inspectorNoMediaBody }.toSet()
        if (vm.sources.isEmpty() && (vm.statusText in allHints || vm.statusText in allCleared)) {
            vm.statusText = s.initialStatusHint
        }
        if (vm.sources.isEmpty() && (vm.infoDump in allEmptyInfo || vm.infoDump in allCleared)) {
            vm.infoDump = s.inspectorNoMediaBody
        }
    }

    fun restoreUndo(action: UndoAction) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        when (action) {
            is UndoAction.TrackRemoved -> {
                if (action.removedSource != null && vm.sources.none { it.id == action.removedSource.id }) {
                    val mutableSrc = vm.sources.toMutableList()
                    mutableSrc.add(action.removedSourceIndex.coerceIn(0, mutableSrc.size), action.removedSource)
                    vm.sources = mutableSrc
                }
                if (vm.tracks.none { it.id == action.track.id }) {
                    val mutable = vm.tracks.toMutableList()
                    mutable.add(action.index.coerceIn(0, mutable.size), action.track)
                    vm.tracks = mutable
                    vm.recordStatus("${s.statusRestoredPrefix} ${action.track.codec} [${action.track.language}]")
                }
                if (vm.chapters.isEmpty() && action.clearedChapters.isNotEmpty()) vm.chapters = action.clearedChapters
                if (vm.tags.isEmpty() && action.clearedTags.isNotEmpty()) vm.tags = action.clearedTags
                if (vm.globalTitle.isBlank() && action.clearedGlobalTitle.isNotBlank()) vm.globalTitle = action.clearedGlobalTitle
                if (action.clearedInfoDump.isNotBlank()) vm.infoDump = action.clearedInfoDump
            }
            is UndoAction.SourceRemoved -> {
                if (vm.sources.none { it.id == action.source.id }) {
                    val mutable = vm.sources.toMutableList()
                    mutable.add(action.sourceIndex.coerceIn(0, mutable.size), action.source)
                    vm.sources = mutable
                    vm.tracks = vm.tracks + action.tracks
                    vm.recordStatus("${s.statusRestoredPrefix} ${action.source.name}")
                }
                if (vm.chapters.isEmpty() && action.clearedChapters.isNotEmpty()) vm.chapters = action.clearedChapters
                if (vm.tags.isEmpty() && action.clearedTags.isNotEmpty()) vm.tags = action.clearedTags
                if (vm.globalTitle.isBlank() && action.clearedGlobalTitle.isNotBlank()) vm.globalTitle = action.clearedGlobalTitle
                if (action.clearedInfoDump.isNotBlank()) vm.infoDump = action.clearedInfoDump
            }
            is UndoAction.AttachmentRemoved -> {
                if (vm.attachments.none { it.id == action.attachment.id }) {
                    val mutable = vm.attachments.toMutableList()
                    mutable.add(action.index.coerceIn(0, mutable.size), action.attachment)
                    vm.attachments = mutable
                    vm.recordStatus("${s.statusRestoredPrefix} ${action.attachment.name}")
                }
            }
            is UndoAction.ChapterRemoved -> {
                if (vm.chapters.none { it.id == action.chapter.id }) {
                    val mutable = vm.chapters.toMutableList()
                    mutable.add(action.index.coerceIn(0, mutable.size), action.chapter)
                    vm.chapters = mutable
                    vm.recordStatus("${s.statusRestoredPrefix} ${action.chapter.title}")
                }
            }
            is UndoAction.TagRemoved -> {
                if (vm.tags.none { it.id == action.tag.id }) {
                    val mutable = vm.tags.toMutableList()
                    mutable.add(action.index.coerceIn(0, mutable.size), action.tag)
                    vm.tags = mutable
                    vm.recordStatus("${s.statusRestoredPrefix} ${action.tag.key}")
                }
            }
            is UndoAction.TemplateApplied -> {
                vm.tracks = action.prevTracks
                vm.outputContainer = action.prevContainer
                vm.outputFileName = action.prevFileName
                vm.recordStatus(s.statusTemplateReverted)
            }
        }
    }

    fun showUndoSnackbar(message: String, action: UndoAction) {
        snackbarJob?.cancel()
        snackbarJob = uiScope.launch {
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
        snackbarJob = uiScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = if (uriString.isNotBlank()) s.share else null,
                duration = SnackbarDuration.Long
            )
            if (result == SnackbarResult.ActionPerformed && uriString.isNotBlank()) {
                val ok = MkvEngine.shareOutputUri(context, uriString, mimeType, fileName)
                if (!ok) vm.recordStatus(s.statusShareUnavailable)
            }
        }
    }

    LaunchedEffect(vm.pendingShareBanner) {
        vm.pendingShareBanner?.let { banner ->
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            showShareSnackbar(banner.message, banner.uriString, banner.mimeType, banner.fileName)
            vm.pendingShareBanner = null
        }
    }

    fun inspectAndMergeUris(uris: List<Uri>, fromShareMenu: Boolean = false) {
        if (uris.isEmpty()) return
        vm.recordStatus("${s.statusProcessingPrefix} (${uris.size})")
        vm.vmScope.launch(Dispatchers.IO) {
            val res = MkvEngine.inspectFiles(appContext, uris, vm.sources.size)
            withContext(Dispatchers.Main.immediate) {
                val curStrings = latestStringsState.value
                val curPrefs = latestPrefsState.value
                val wasEmpty = vm.sources.isEmpty()
                vm.sources = vm.sources + res.sources
                vm.tracks = vm.tracks + res.tracks
                if (wasEmpty && res.chapters.isNotEmpty()) {
                    vm.chapters = res.chapters
                }
                if (wasEmpty && res.tags.isNotEmpty()) {
                    vm.tags = res.tags
                }
                if (wasEmpty && res.segmentTitle.isNotBlank()) {
                    vm.globalTitle = res.segmentTitle
                }
                vm.infoDump = if (wasEmpty) {
                    res.rawSummary
                } else {
                    listOf(vm.infoDump, res.rawSummary).joinToString(System.lineSeparator() + System.lineSeparator())
                }
                if (wasEmpty && res.sources.isNotEmpty()) {
                    val suffix = if (vm.isAppendMode) "_joined" else curPrefs.defaultOutputSuffix.ifBlank { "_muxed" }
                    val ext = if (vm.isAppendMode) "mkv" else vm.outputContainer.ext
                    vm.outputFileName = "${res.sources.first().name.substringBeforeLast('.')}$suffix.$ext"
                }
                if (fromShareMenu) {
                    vm.bottomTab = 0
                    vm.muxerSection = MuxerSection.STREAMS
                }
                vm.recordStatus(
                    if (res.sources.isEmpty()) {
                        curStrings.statusHeaderReadFailed
                    } else {
                        "${curStrings.tracksTitle}: ${res.tracks.size} (${res.sources.size} ${curStrings.sourceFilesTitle.lowercase()})"
                    }
                )
            }
        }
    }

    LaunchedEffect(incomingShareEvent) {
        incomingShareEvent?.let { (_, sharedUris) ->
            inspectAndMergeUris(sharedUris, fromShareMenu = true)
            onIncomingShareHandled()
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
            vm.attachments = vm.attachments + added
            vm.recordStatus("${s.segAttachments}: +${added.size}")
        }
    }

    val batchEpisodePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            val rule = vm.pendingBatchRule
            val allowedLangs = rule.keepLanguagesCsv
                .split(",")
                .map { it.trim().lowercase() }
                .filter { it.isNotBlank() }
                .toSet()

            vm.recordStatus(s.preparing)
            vm.vmScope.launch(Dispatchers.IO) {
                val createdJobs = mutableListOf<MuxJob>()
                uris.forEach { uri ->
                    val res = MkvEngine.inspectFiles(appContext, listOf(uri), 0)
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
                                keepChapters = latestPrefsState.value.preserveChaptersByDefault,
                                keepAttachments = true,
                                keepTags = true
                            )
                        )
                    }
                }
                withContext(Dispatchers.Main.immediate) {
                    vm.jobs = vm.jobs + createdJobs
                    vm.bottomTab = 2
                    vm.jobsSection = JobsSection.CURRENT
                    vm.recordStatus("${latestStringsState.value.statusAddedToQueue} (${createdJobs.size})")
                }
            }
        }
    }

    val headerFilePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            vm.recordStatus(s.statusReadingHeaders)
            vm.vmScope.launch(Dispatchers.IO) {
                val res = MkvEngine.inspectFiles(appContext, listOf(uri), 0)
                withContext(Dispatchers.Main.immediate) {
                    val curStrings = latestStringsState.value
                    val src = res.sources.firstOrNull()
                    if (src != null) {
                        vm.headerSource = src
                        vm.headerTracks = res.tracks
                        vm.headerTitle = res.segmentTitle
                        vm.headerOutputName = "${src.name.substringBeforeLast('.')}_headers.mkv"
                        vm.recordStatus("${curStrings.headerEditorTitle}: ${src.name}")
                    } else {
                        vm.recordStatus(curStrings.statusHeaderReadFailed)
                    }
                }
            }
        }
    }

    val chapterImportPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            vm.vmScope.launch(Dispatchers.IO) {
                val raw = try {
                    appContext.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
                } catch (_: Exception) {
                    ""
                }
                val primaryMs = ((vm.sources.firstOrNull()?.durationSec ?: 0.0) * 1000).toLong()
                val parsed = MkvEngine.parseChaptersFromText(raw, primaryMs)
                withContext(Dispatchers.Main.immediate) {
                    val curStrings = latestStringsState.value
                    if (parsed.isNotEmpty()) {
                        vm.chapters = parsed
                        vm.recordStatus("${curStrings.segChapters}: ${parsed.size}")
                    } else {
                        vm.recordStatus(curStrings.statusNoChaptersFound)
                    }
                }
            }
        }
    }

    fun applyTrackTemplate(template: TrackRuleTemplate) {
        val prevSnapshot = UndoAction.TemplateApplied(
            prevTracks = vm.tracks,
            prevContainer = vm.outputContainer,
            prevFileName = vm.outputFileName
        )
        val allowedLangs = template.preferredLanguagesCsv
            .split(",")
            .map { it.trim().lowercase() }
            .filter { it.isNotBlank() }
            .toSet()

        var markedDefaultAudio = false
        val updatedTracks = vm.tracks.map { track ->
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

        vm.tracks = updatedTracks
        vm.outputContainer = template.defaultContainer
        val firstBase = vm.sources.firstOrNull()?.name?.substringBeforeLast('.') ?: vm.outputFileName.substringBeforeLast('.')
        vm.outputFileName = "$firstBase${template.filenameSuffix}.${template.defaultContainer.ext}"
        vm.recordStatus("${s.apply}: ${template.name}")
        showUndoSnackbar("${s.apply}: ${template.name}", prevSnapshot)
    }

    val (estimatedBytes, isEstimateApprox) = remember(
        vm.sources, vm.tracks, vm.attachments, vm.trimStart, vm.trimEnd, vm.outputContainer, vm.isAppendMode, vm.keepAttachments
    ) {
        MkvEngine.estimateOutputSizeBytes(
            sources = vm.sources,
            activeTracks = vm.tracks.filter { it.selected },
            attachments = vm.attachments,
            trimStart = vm.trimStart,
            trimEnd = vm.trimEnd,
            outputContainer = vm.outputContainer,
            isAppendMode = vm.isAppendMode,
            keepAttachments = vm.keepAttachments
        )
    }

    // Android 14+ Predictive Back Gesture:
    // Closes open Activity Log sheet first; otherwise smoothly shrinks/slides back to Tab 0 (Muxer).
    // Once on Muxer with sheets closed, this handler is disabled so system predictive back exits cleanly.
    var predictiveBackProgress by remember { mutableFloatStateOf(0f) }
    var predictiveBackEdge by remember { mutableIntStateOf(BackEventCompat.EDGE_LEFT) }
    PredictiveBackHandler(enabled = vm.bottomTab != 0 || vm.showLogSheet) { progressFlow ->
        try {
            progressFlow.collect { backEvent ->
                predictiveBackProgress = backEvent.progress
                predictiveBackEdge = backEvent.swipeEdge
            }
            predictiveBackProgress = 0f
            if (vm.showLogSheet) {
                vm.showLogSheet = false
            } else if (vm.bottomTab != 0) {
                vm.bottomTab = 0
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        } catch (_: CancellationException) {
            predictiveBackProgress = 0f
        }
    }

    val navItems = remember(s) {
        listOf(
            Triple(0, s.navMuxer, MkvIcons.Workspace),
            Triple(1, s.navChapters, MkvIcons.Edit),
            Triple(2, s.navJobs, MkvIcons.Queue),
            Triple(3, s.navTools, MkvIcons.Tools),
            Triple(4, s.navSettings, MkvIcons.Settings)
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isLandscapeWide = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE || maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (isLandscapeWide) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Spacer(modifier = Modifier.height(6.dp))
                    navItems.forEach { (idx, label, icon) ->
                        NavigationRailItem(
                            selected = vm.bottomTab == idx,
                            onClick = {
                                if (vm.bottomTab != idx) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                vm.bottomTab = idx
                            },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) }
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    Column {
                        TopAppBar(
                            title = {
                                Column(
                                    modifier = Modifier
                                        .clip(MaterialTheme.shapes.small)
                                        .clickable { vm.showLogSheet = true }
                                        .padding(vertical = 2.dp, horizontal = 2.dp)
                                ) {
                                    Text("MKVDroid", fontWeight = FontWeight.Bold)
                                    Text(
                                        text = vm.statusText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            },
                            actions = {
                                if (vm.sources.isNotEmpty() || vm.tracks.isNotEmpty() || vm.attachments.isNotEmpty() || vm.chapters.isNotEmpty() || vm.tags.isNotEmpty()) {
                                    TextButton(onClick = { vm.confirmClearWorkspace = true }) {
                                        Text(s.clear)
                                    }
                                }
                            }
                        )
                        if (vm.isProcessing) {
                            val runningJob = vm.jobs.firstOrNull { it.status == JobStatus.RUNNING }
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
                    if (!isLandscapeWide) {
                        NavigationBar {
                            navItems.forEach { (idx, label, icon) ->
                                NavigationBarItem(
                                    selected = vm.bottomTab == idx,
                                    onClick = {
                                        if (vm.bottomTab != idx) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        vm.bottomTab = idx
                                    },
                                    icon = { Icon(icon, contentDescription = label) },
                                    label = { Text(label, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) }
                                )
                            }
                        }
                    }
                },
                floatingActionButton = {
                    if (vm.bottomTab == 0) {
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FloatingActionButton(
                                onClick = {
                                    if (vm.muxerSection == MuxerSection.ATTACHMENTS) {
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
                                    contentDescription = if (vm.muxerSection == MuxerSection.ATTACHMENTS) s.addAttachment else s.addFiles
                                )
                            }

                            ExtendedFloatingActionButton(
                                onClick = {
                                    if (vm.sources.isEmpty()) {
                                        vm.recordStatus(s.statusAddMediaFirst)
                                    } else {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        vm.showExportSheet = true
                                    }
                                },
                                icon = { Icon(MkvIcons.Play, contentDescription = null) },
                                text = { Text(if (vm.isAppendMode) s.joinPartsMode else "${s.export} ${vm.outputContainer.ext.uppercase()}") }
                            )
                        }
                    }
                }
            ) { innerPadding ->
                val shiftPx = with(density) { 36.dp.toPx() }
                val activeScale = 1f - 0.06f * predictiveBackProgress
                val activeShift = (if (predictiveBackEdge == BackEventCompat.EDGE_LEFT) 1f else -1f) * predictiveBackProgress * shiftPx
                val cornerRadiusDp = (predictiveBackProgress * 26f).dp

                Box(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = activeScale
                            scaleY = activeScale
                            translationX = activeShift
                        }
                        .then(if (predictiveBackProgress > 0f) Modifier.clip(RoundedCornerShape(cornerRadiusDp)) else Modifier)
                ) {
                    AnimatedContent(
                        targetState = vm.bottomTab,
                        transitionSpec = {
                            fadeIn(tween(180)) togetherWith fadeOut(tween(130))
                        },
                        label = "mainTabTransition"
                    ) { tab ->
                        when (tab) {
                            0 -> MuxerScreen(
                                section = vm.muxerSection,
                                onSelectSection = { vm.muxerSection = it },
                                sources = vm.sources,
                                tracks = vm.tracks,
                                attachments = vm.attachments,
                                templatesCount = vm.templates.size,
                                isAppendMode = vm.isAppendMode,
                                isProcessing = vm.isProcessing,
                                isLandscapeWide = isLandscapeWide,
                                onToggleAppendMode = { append ->
                                    vm.isAppendMode = append
                                    val firstSource = vm.sources.firstOrNull()
                                    if (firstSource != null) {
                                        val suffix = if (append) "_joined" else prefs.defaultOutputSuffix.ifBlank { "_muxed" }
                                        val ext = if (append) "mkv" else vm.outputContainer.ext
                                        vm.outputFileName = "${firstSource.name.substringBeforeLast('.')}$suffix.$ext"
                                    }
                                },
                                onAddFiles = { multiFilePicker.launch(arrayOf("*/*")) },
                                onAddAttachments = { attachmentPicker.launch(arrayOf("*/*")) },
                                onOpenTemplates = { vm.showTemplatesSheet = true },
                                onRemoveSource = { src ->
                                    val srcIdx = vm.sources.indexOfFirst { it.id == src.id }
                                    val removedTracks = vm.tracks.filter { it.sourceId == src.id }
                                    val nextSources = vm.sources.filterNot { it.id == src.id }
                                    val nextTracks = vm.tracks.filterNot { it.sourceId == src.id }
                                    vm.sources = nextSources
                                    vm.tracks = nextTracks

                                    var clearedChapters: List<ChapterItem> = emptyList()
                                    var clearedTags: List<TagEntry> = emptyList()
                                    var clearedGlobalTitle = ""
                                    var clearedInfoDump = ""
                                    if (nextSources.isEmpty() && nextTracks.isEmpty()) {
                                        clearedChapters = vm.chapters
                                        clearedTags = vm.tags
                                        clearedGlobalTitle = vm.globalTitle
                                        clearedInfoDump = vm.infoDump
                                        vm.chapters = emptyList()
                                        vm.tags = emptyList()
                                        vm.globalTitle = ""
                                        vm.infoDump = s.inspectorNoMediaBody
                                        vm.outputFileName = "output${prefs.defaultOutputSuffix.ifBlank { "_muxed" }}.${vm.outputContainer.ext}"
                                    }

                                    vm.recordStatus("${s.statusRemovedPrefix} ${src.name}")
                                    showUndoSnackbar(
                                        "${s.statusRemovedPrefix} ${src.name}",
                                        UndoAction.SourceRemoved(
                                            source = src,
                                            sourceIndex = srcIdx.coerceAtLeast(0),
                                            tracks = removedTracks,
                                            clearedChapters = clearedChapters,
                                            clearedTags = clearedTags,
                                            clearedGlobalTitle = clearedGlobalTitle,
                                            clearedInfoDump = clearedInfoDump
                                        )
                                    )
                                },
                                onMoveSource = { from, to ->
                                    if (from in vm.sources.indices && to in vm.sources.indices && from != to) {
                                        vm.sources = vm.sources.toMutableList().apply { add(to, removeAt(from)) }
                                    }
                                },
                                onSelectAllTracks = { select ->
                                    vm.tracks = vm.tracks.map { it.copy(selected = select) }
                                },
                                onToggleTrack = { track, checked ->
                                    vm.tracks = vm.tracks.map { if (it.id == track.id) it.copy(selected = checked) else it }
                                },
                                onEditTrack = { vm.editingTrack = it },
                                onMoveTrack = { from, to ->
                                    if (from in vm.tracks.indices && to in vm.tracks.indices && from != to) {
                                        vm.tracks = vm.tracks.toMutableList().apply { add(to, removeAt(from)) }
                                    }
                                },
                                onExtractTrack = { track ->
                                    val src = vm.sources.find { it.id == track.sourceId } ?: return@MuxerScreen
                                    vm.isProcessing = true
                                    vm.recordStatus("${s.statusExtractingPrefix} ${track.codec} [${track.language}]")
                                    vm.vmScope.launch(Dispatchers.IO) {
                                        val res = MkvEngine.extractTrackToDownloads(appContext, src, track)
                                        withContext(Dispatchers.Main.immediate) {
                                            vm.isProcessing = false
                                            vm.recordStatus(res.fold(onSuccess = { it }, onFailure = { "${latestStringsState.value.jobStatusFailed}: ${it.message}" }))
                                        }
                                    }
                                },
                                onRemoveTrack = { track ->
                                    val idx = vm.tracks.indexOfFirst { it.id == track.id }
                                    if (idx >= 0) {
                                        val nextTracks = vm.tracks.filterNot { it.id == track.id }
                                        vm.tracks = nextTracks

                                        var removedSrc: SourceFile? = null
                                        var removedSrcIdx = 0
                                        if (!vm.isAppendMode && nextTracks.none { it.sourceId == track.sourceId }) {
                                            val sIdx = vm.sources.indexOfFirst { it.id == track.sourceId }
                                            if (sIdx >= 0) {
                                                removedSrc = vm.sources[sIdx]
                                                removedSrcIdx = sIdx
                                                vm.sources = vm.sources.filterNot { it.id == track.sourceId }
                                            }
                                        }

                                        var clearedChapters: List<ChapterItem> = emptyList()
                                        var clearedTags: List<TagEntry> = emptyList()
                                        var clearedGlobalTitle = ""
                                        var clearedInfoDump = ""
                                        if (vm.sources.isEmpty() && nextTracks.isEmpty()) {
                                            clearedChapters = vm.chapters
                                            clearedTags = vm.tags
                                            clearedGlobalTitle = vm.globalTitle
                                            clearedInfoDump = vm.infoDump
                                            vm.chapters = emptyList()
                                            vm.tags = emptyList()
                                            vm.globalTitle = ""
                                            vm.infoDump = s.inspectorNoMediaBody
                                            vm.outputFileName = "output${prefs.defaultOutputSuffix.ifBlank { "_muxed" }}.${vm.outputContainer.ext}"
                                        }

                                        vm.recordStatus("${s.statusRemovedPrefix} ${track.codec} [${track.language}]")
                                        showUndoSnackbar(
                                            "${s.statusRemovedPrefix} ${track.codec} [${track.language}]",
                                            UndoAction.TrackRemoved(
                                                track = track,
                                                index = idx,
                                                removedSource = removedSrc,
                                                removedSourceIndex = removedSrcIdx,
                                                clearedChapters = clearedChapters,
                                                clearedTags = clearedTags,
                                                clearedGlobalTitle = clearedGlobalTitle,
                                                clearedInfoDump = clearedInfoDump
                                            )
                                        )
                                    }
                                },
                                onRemoveAttachment = { att ->
                                    val idx = vm.attachments.indexOfFirst { it.id == att.id }
                                    vm.attachments = vm.attachments.filterNot { it.id == att.id }
                                    vm.recordStatus("${s.statusRemovedPrefix} ${att.name}")
                                    showUndoSnackbar(
                                        "${s.statusRemovedPrefix} ${att.name}",
                                        UndoAction.AttachmentRemoved(att, idx.coerceAtLeast(0))
                                    )
                                }
                            )

                            1 -> ChaptersAndTagsScreen(
                                section = vm.chaptersTagsSection,
                                onSelectSection = { vm.chaptersTagsSection = it },
                                chapters = vm.chapters,
                                primaryDurationMs = ((vm.sources.firstOrNull()?.durationSec ?: 0.0) * 1000).toLong(),
                                isLandscapeWide = isLandscapeWide,
                                onAddChapter = {
                                    val nextStart = vm.chapters.lastOrNull()?.endMs ?: 0L
                                    vm.chapters = vm.chapters + ChapterItem(
                                        startMs = nextStart,
                                        endMs = nextStart + 60000L,
                                        title = "Chapter ${vm.chapters.size + 1}"
                                    )
                                },
                                onAutoGenerate = { generated -> vm.chapters = generated },
                                onImportChapters = { chapterImportPicker.launch(arrayOf("text/*", "application/xml", "*/*")) },
                                onExportChapters = { asXml ->
                                    val base = vm.sources.firstOrNull()?.name ?: vm.outputFileName
                                    vm.vmScope.launch(Dispatchers.IO) {
                                        val res = MkvEngine.exportChaptersToDownloads(appContext, vm.chapters, base, asXml)
                                        withContext(Dispatchers.Main.immediate) {
                                            vm.recordStatus(res.fold(onSuccess = { it }, onFailure = { "${latestStringsState.value.jobStatusFailed}: ${it.message}" }))
                                        }
                                    }
                                },
                                onEditChapter = { vm.editingChapter = it },
                                onDeleteChapter = { ch ->
                                    val idx = vm.chapters.indexOfFirst { it.id == ch.id }
                                    vm.chapters = vm.chapters.filterNot { it.id == ch.id }
                                    showUndoSnackbar("${s.statusRemovedPrefix} '${ch.title}'", UndoAction.ChapterRemoved(ch, idx.coerceAtLeast(0)))
                                },
                                tags = vm.tags,
                                onAddTag = { key, value ->
                                    if (key.isNotBlank() && value.isNotBlank()) {
                                        vm.tags = vm.tags + TagEntry(key = key.trim(), value = value.trim())
                                    }
                                },
                                onRemoveTag = { tag ->
                                    val idx = vm.tags.indexOfFirst { it.id == tag.id }
                                    vm.tags = vm.tags.filterNot { it.id == tag.id }
                                    showUndoSnackbar("${s.statusRemovedPrefix} '${tag.key}'", UndoAction.TagRemoved(tag, idx.coerceAtLeast(0)))
                                }
                            )

                            2 -> JobsScreen(
                                section = vm.jobsSection,
                                onSelectSection = { vm.jobsSection = it },
                                jobs = vm.jobs,
                                history = vm.history,
                                canQueueCurrent = if (vm.isAppendMode) vm.sources.size >= 2 else vm.tracks.any { it.selected },
                                isProcessing = vm.isProcessing,
                                isLandscapeWide = isLandscapeWide,
                                onQueueCurrentWorkspace = {
                                    vm.jobs = vm.jobs + vm.buildCurrentMuxJob()
                                    vm.recordStatus(s.statusAddedToQueue)
                                },
                                onOpenBatchWizard = { vm.showBatchWizard = true },
                                onRunQueue = {
                                    if (prefs.notificationsEnabled && !hasNotifPermission) {
                                        requestNotificationPermissionIfNeeded(forceAsk = false)
                                    }
                                    vm.launchQueuedJobs(appContext, null, { latestPrefsState.value }, { latestStringsState.value })
                                },
                                onCancelRunningJob = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    MkvEngine.cancelActiveJob()
                                    vm.recordStatus(s.statusCancelling)
                                },
                                onRetryJob = { failedJob ->
                                    if (prefs.notificationsEnabled && !hasNotifPermission) {
                                        requestNotificationPermissionIfNeeded(forceAsk = false)
                                    }
                                    vm.jobs = vm.jobs.map {
                                        if (it.id == failedJob.id) it.copy(status = JobStatus.PENDING, progress = 0f, etaText = "", resultMessage = "")
                                        else it
                                    }
                                    vm.launchQueuedJobs(appContext, setOf(failedJob.id), { latestPrefsState.value }, { latestStringsState.value })
                                },
                                onDuplicateJob = { job ->
                                    vm.duplicateJob(job, s)
                                },
                                onRemoveJob = { job -> vm.jobs = vm.jobs.filterNot { it.id == job.id } },
                                onShareHistoryEntry = { entry ->
                                    val ok = MkvEngine.shareOutputUri(context, entry.outputUriString, entry.mimeType, entry.outputFileName)
                                    if (!ok) vm.recordStatus(s.statusShareUnavailable)
                                },
                                canDuplicateHistoryEntry = { entry -> entry.id in vm.historyJobSnapshots },
                                onDuplicateHistoryEntry = { entry ->
                                    vm.duplicateHistoryEntry(entry, s)
                                },
                                onRemoveHistoryEntry = { entry ->
                                    vm.history = vm.history.filterNot { it.id == entry.id }
                                    vm.historyJobSnapshots = vm.historyJobSnapshots - entry.id
                                    MkvHistoryStore.save(context, vm.history)
                                },
                                onClearHistory = {
                                    vm.confirmClearHistory = true
                                }
                            )

                            3 -> ToolsScreen(
                                section = vm.toolsSection,
                                onSelectSection = { vm.toolsSection = it },
                                isProcessing = vm.isProcessing,
                                isLandscapeWide = isLandscapeWide,
                                headerSource = vm.headerSource,
                                headerTracks = vm.headerTracks,
                                headerTitle = vm.headerTitle,
                                headerOutputName = vm.headerOutputName,
                                canUseCurrentSource = vm.sources.isNotEmpty(),
                                onPickHeaderFile = { headerFilePicker.launch(arrayOf("*/*")) },
                                onLoadCurrentForHeaderEdit = {
                                    val first = vm.sources.firstOrNull()
                                    if (first != null) {
                                        vm.headerSource = first
                                        vm.headerTracks = vm.tracks.filter { it.sourceId == first.id }
                                        vm.headerTitle = vm.globalTitle
                                        vm.headerOutputName = "${first.name.substringBeforeLast('.')}_headers.mkv"
                                        vm.recordStatus("${s.headerEditorTitle}: ${first.name}")
                                    }
                                },
                                onHeaderTitleChange = { vm.headerTitle = it },
                                onHeaderOutputNameChange = { vm.headerOutputName = it },
                                onEditHeaderTrack = { vm.editingHeaderTrack = it },
                                onApplyHeaderEdits = {
                                    val src = vm.headerSource ?: return@ToolsScreen
                                    if (prefs.notificationsEnabled && !hasNotifPermission) {
                                        requestNotificationPermissionIfNeeded(forceAsk = false)
                                    }
                                    vm.isProcessing = true
                                    val editedTracksSnapshot = vm.headerTracks
                                    val segmentTitleSnapshot = vm.headerTitle
                                    val outputNameSnapshot = vm.headerOutputName
                                    val jobTitle = "${s.segHeaders}: ${src.name}"
                                    vm.recordStatus(s.statusApplyingHeaders)
                                    val startWall = System.currentTimeMillis()
                                    if (prefs.notificationsEnabled) {
                                        MkvJobNotifications.showProgress(appContext, jobTitle, 0f, s.calculating, 0L)
                                    }
                                    vm.vmScope.launch(Dispatchers.IO) {
                                        val outcome = MkvEngine.applyHeaderEditsToDownloads(
                                            context = appContext,
                                            source = src,
                                            editedTracks = editedTracksSnapshot,
                                            segmentTitle = segmentTitleSnapshot,
                                            outputFileName = outputNameSnapshot
                                        ) { progress, etaText, elapsedMs ->
                                            if (latestPrefsState.value.notificationsEnabled) {
                                                MkvJobNotifications.showProgress(appContext, jobTitle, progress, etaText, elapsedMs)
                                            }
                                        }
                                        val elapsed = (System.currentTimeMillis() - startWall).coerceAtLeast(0L)
                                        withContext(Dispatchers.Main.immediate) {
                                            vm.isProcessing = false
                                            vm.recordStatus(outcome.message)
                                            if (outcome.succeeded) {
                                                vm.pendingShareBanner = PendingShareBanner(
                                                    message = outcome.message,
                                                    uriString = outcome.outputUriString,
                                                    mimeType = outcome.mimeType,
                                                    fileName = outputNameSnapshot
                                                )
                                            }
                                            vm.appendHistory(
                                                appContext,
                                                JobHistoryEntry(
                                                    title = jobTitle,
                                                    outputFileName = outputNameSnapshot,
                                                    containerLabel = "MKV Headers",
                                                    tracksSummary = "${editedTracksSnapshot.size} streams",
                                                    succeeded = outcome.succeeded,
                                                    cancelled = outcome.cancelled,
                                                    outputUriString = outcome.outputUriString,
                                                    mimeType = outcome.mimeType,
                                                    resultMessage = outcome.message,
                                                    elapsedMs = elapsed
                                                )
                                            )
                                            if (latestPrefsState.value.notificationsEnabled) {
                                                MkvJobNotifications.showCompleted(
                                                    context = appContext,
                                                    jobId = "hdr_${System.currentTimeMillis()}",
                                                    jobTitle = jobTitle,
                                                    succeeded = outcome.succeeded,
                                                    cancelled = outcome.cancelled,
                                                    resultMessage = outcome.message,
                                                    elapsedMs = elapsed
                                                )
                                            } else {
                                                MkvJobNotifications.dismissProgress(appContext)
                                            }
                                        }
                                    }
                                },
                                infoDump = vm.infoDump,
                                sources = vm.sources,
                                tracks = vm.tracks,
                                chapters = vm.chapters,
                                tags = vm.tags,
                                attachments = vm.attachments,
                                globalTitle = vm.globalTitle
                            )

                            4 -> SettingsScreen(
                                prefs = prefs,
                                hasNotificationPermission = hasNotifPermission,
                                manifestHasNotificationPermission = manifestHasNotifPerm,
                                isLandscapeWide = isLandscapeWide,
                                onRequestNotificationPermission = {
                                    if (!manifestHasNotifPerm) {
                                        vm.recordStatus(s.manifestPermMissingTitle)
                                    } else {
                                        requestNotificationPermissionIfNeeded(forceAsk = true)
                                    }
                                },
                                onOpenAndroidNotificationSettings = {
                                    MkvJobNotifications.openAppNotificationSettings(context)
                                },
                                onSendTestNotification = {
                                    val sent = MkvJobNotifications.sendTestNotification(context)
                                    vm.recordStatus(if (sent) s.sendTestAlert else s.systemSettings)
                                },
                                onUpdatePrefs = { updated ->
                                    val prevChaptersPref = prefs.preserveChaptersByDefault
                                    onPrefsChange(updated)
                                    if (prevChaptersPref != updated.preserveChaptersByDefault) {
                                        vm.keepChapters = updated.preserveChaptersByDefault
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (vm.showExportSheet) {
        ExportModalBottomSheet(
            isAppendMode = vm.isAppendMode,
            sourcesCount = vm.sources.size,
            selectedTracksCount = vm.tracks.count { it.selected },
            attachmentsCount = vm.attachments.size,
            chaptersCount = vm.chapters.size,
            tagsCount = vm.tags.size,
            globalTitle = vm.globalTitle,
            onGlobalTitleChange = { vm.globalTitle = it },
            outputFileName = vm.outputFileName,
            onOutputFileNameChange = { vm.outputFileName = it },
            outputContainer = vm.outputContainer,
            onOutputContainerChange = { fmt ->
                vm.outputContainer = fmt
                val base = vm.outputFileName.substringBeforeLast('.')
                vm.outputFileName = "$base.${fmt.ext}"
            },
            splitMode = vm.splitMode,
            onSplitModeChange = { vm.splitMode = it },
            splitValue = vm.splitValue,
            onSplitValueChange = { vm.splitValue = it },
            trimStart = vm.trimStart,
            onTrimStartChange = { vm.trimStart = it },
            trimEnd = vm.trimEnd,
            onTrimEndChange = { vm.trimEnd = it },
            keepChapters = vm.keepChapters,
            onKeepChaptersChange = { vm.keepChapters = it },
            keepAttachments = vm.keepAttachments,
            onKeepAttachmentsChange = { vm.keepAttachments = it },
            keepTags = vm.keepTags,
            onKeepTagsChange = { vm.keepTags = it },
            isProcessing = vm.isProcessing,
            estimatedBytes = estimatedBytes,
            isEstimateApproximate = isEstimateApprox,
            onDismiss = { vm.showExportSheet = false },
            onQueueJob = {
                vm.jobs = vm.jobs + vm.buildCurrentMuxJob()
                vm.showExportSheet = false
                vm.bottomTab = 2
                vm.jobsSection = JobsSection.CURRENT
                vm.recordStatus(s.statusAddedToQueue)
            },
            onStartExport = {
                if (prefs.notificationsEnabled && !hasNotifPermission) {
                    requestNotificationPermissionIfNeeded(forceAsk = false)
                }
                val job = vm.buildCurrentMuxJob()
                vm.jobs = vm.jobs + job
                vm.showExportSheet = false
                vm.bottomTab = 2
                vm.jobsSection = JobsSection.CURRENT
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                vm.launchQueuedJobs(appContext, setOf(job.id), { latestPrefsState.value }, { latestStringsState.value })
            }
        )
    }

    if (vm.showTemplatesSheet) {
        TemplatesModalBottomSheet(
            templates = vm.templates,
            onApplyTemplate = { applyTrackTemplate(it) },
            onSaveTemplate = { newTpl ->
                val updated = listOf(newTpl) + vm.templates
                vm.templates = updated
                MkvTemplateStore.save(context, updated)
                vm.recordStatus("${s.save}: ${newTpl.name}")
            },
            onDeleteTemplate = { tpl ->
                val updated = vm.templates.filterNot { it.id == tpl.id }
                vm.templates = updated
                MkvTemplateStore.save(context, updated)
                vm.recordStatus("${s.statusRemovedPrefix} ${tpl.name}")
            },
            onDismiss = { vm.showTemplatesSheet = false }
        )
    }

    if (vm.showBatchWizard) {
        BatchRuleDialog(
            initialRule = vm.pendingBatchRule,
            templates = vm.templates,
            onDismiss = { vm.showBatchWizard = false },
            onPickBatchFiles = { rule ->
                vm.pendingBatchRule = rule
                vm.showBatchWizard = false
                batchEpisodePicker.launch(arrayOf("*/*"))
            }
        )
    }

    vm.editingTrack?.let { track ->
        TrackEditDialog(
            track = track,
            isHeaderEditOnly = false,
            onDismiss = { vm.editingTrack = null },
            onSave = { updated ->
                vm.tracks = vm.tracks.map { if (it.id == track.id) updated else it }
                vm.editingTrack = null
            }
        )
    }

    vm.editingHeaderTrack?.let { track ->
        TrackEditDialog(
            track = track,
            isHeaderEditOnly = true,
            onDismiss = { vm.editingHeaderTrack = null },
            onSave = { updated ->
                vm.headerTracks = vm.headerTracks.map { if (it.id == track.id) updated else it }
                vm.editingHeaderTrack = null
            }
        )
    }

    vm.editingChapter?.let { ch ->
        ChapterEditDialog(
            chapter = ch,
            onDismiss = { vm.editingChapter = null },
            onSave = { updated ->
                vm.chapters = vm.chapters.map { if (it.id == ch.id) updated else it }
                vm.editingChapter = null
            }
        )
    }

    if (vm.showLogSheet) {
        ActivityLogModalBottomSheet(
            logs = vm.statusLogs,
            onCopyAll = {
                val dump = vm.statusLogs.joinToString("\n") { "[${it.timeLabel}] ${it.message}" }
                clipboardManager.setText(AnnotatedString(dump))
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            },
            onClearLog = {
                vm.clearLogs()
            },
            onDismiss = { vm.showLogSheet = false }
        )
    }

    if (vm.confirmClearWorkspace) {
        ConfirmActionDialog(
            title = s.confirmClearWorkspaceTitle,
            body = s.confirmClearWorkspaceBody,
            confirmLabel = s.clear,
            cancelLabel = s.cancel,
            isDestructive = true,
            onConfirm = {
                vm.confirmClearWorkspace = false
                vm.sources = emptyList()
                vm.tracks = emptyList()
                vm.attachments = emptyList()
                vm.chapters = emptyList()
                vm.tags = emptyList()
                vm.infoDump = s.workspaceCleared
                vm.globalTitle = ""
                vm.outputFileName = "output${prefs.defaultOutputSuffix.ifBlank { "_muxed" }}.${vm.outputContainer.ext}"
                vm.splitMode = SplitMode.NONE
                vm.splitValue = ""
                vm.trimStart = ""
                vm.trimEnd = ""
                vm.keepChapters = prefs.preserveChaptersByDefault
                vm.recordStatus(s.workspaceCleared)
            },
            onDismiss = { vm.confirmClearWorkspace = false }
        )
    }

    if (vm.confirmClearHistory) {
        ConfirmActionDialog(
            title = s.confirmClearHistoryTitle,
            body = s.confirmClearHistoryBody,
            confirmLabel = s.clear,
            cancelLabel = s.cancel,
            isDestructive = true,
            onConfirm = {
                vm.confirmClearHistory = false
                vm.history = emptyList()
                vm.historyJobSnapshots = emptyMap()
                MkvHistoryStore.save(context, emptyList())
            },
            onDismiss = { vm.confirmClearHistory = false }
        )
    }
}
