package com.example.mkvdroid

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

val SourcePalette = listOf(
    Color(0xFF4FC3F7),
    Color(0xFF81C784),
    Color(0xFFFFB74D),
    Color(0xFFBA68C8),
    Color(0xFFE57373),
    Color(0xFF4DD0E1),
    Color(0xFFFFF176),
    Color(0xFFF06292)
)

fun colorForSource(index: Int): Color = SourcePalette[index % SourcePalette.size]

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MkvToolNixApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MkvToolNixApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableIntStateOf(0) }
    var sources by remember { mutableStateOf<List<SourceFile>>(emptyList()) }
    var tracks by remember { mutableStateOf<List<MediaTrack>>(emptyList()) }
    var attachments by remember { mutableStateOf<List<AttachmentItem>>(emptyList()) }
    var chapters by remember { mutableStateOf<List<ChapterItem>>(emptyList()) }
    var tags by remember { mutableStateOf<List<TagEntry>>(emptyList()) }
    var infoDump by remember { mutableStateOf("Load files in Input tab to inspect container & stream details.") }

    var editingTrack by remember { mutableStateOf<MediaTrack?>(null) }
    var editingChapter by remember { mutableStateOf<ChapterItem?>(null) }

    var isAppendMode by remember { mutableStateOf(false) }
    var globalTitle by remember { mutableStateOf("") }
    var outputFileName by remember { mutableStateOf("output.mkv") }
    var splitTimeSeconds by remember { mutableStateOf("") }
    var trimStart by remember { mutableStateOf("") }
    var trimEnd by remember { mutableStateOf("") }
    var keepChapters by remember { mutableStateOf(true) }

    var isProcessing by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Add video, audio, or subtitle files in Input tab.") }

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
                    infoDump = if (wasEmpty) {
                        res.rawSummary
                    } else {
                        listOf(infoDump, res.rawSummary).joinToString(System.lineSeparator() + System.lineSeparator())
                    }
                    if (wasEmpty && res.sources.isNotEmpty()) {
                        val suffix = if (isAppendMode) "_joined.mkv" else "_muxed.mkv"
                        outputFileName = "${res.sources.first().name.substringBeforeLast('.')}$suffix"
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

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("MKVDroid") },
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
                                outputFileName = "output.mkv"
                                splitTimeSeconds = ""
                                trimStart = ""
                                trimEnd = ""
                                statusText = "Workspace cleared."
                            }) { Text("Clear All") }
                        }
                    }
                )
                PrimaryScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 8.dp) {
                    Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Input (${tracks.count { it.selected }})") })
                    Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Chapters (${chapters.size})") })
                    Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Attach (${attachments.size})") })
                    Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }, text = { Text("Tags (${tags.size})") })
                    Tab(selected = selectedTab == 4, onClick = { selectedTab = 4 }, text = { Text("Output & Info") })
                }
            }
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = {
                            isProcessing = true
                            statusText = if (isAppendMode) "Appending files sequentially..." else "Multiplexing into MKV..."
                            scope.launch(Dispatchers.IO) {
                                val res = if (isAppendMode) {
                                    MkvEngine.appendFilesToDownloads(context, sources, globalTitle, outputFileName)
                                } else {
                                    val active = tracks.filter { it.selected }
                                    MkvEngine.muxToDownloads(
                                        context, sources, active, attachments, chapters, tags,
                                        globalTitle, outputFileName, splitTimeSeconds, trimStart, trimEnd, keepChapters
                                    )
                                }
                                withContext(Dispatchers.Main) {
                                    isProcessing = false
                                    statusText = res.fold(
                                        onSuccess = { it },
                                        onFailure = { "Error: ${it.message}" }
                                    )
                                }
                            }
                        },
                        enabled = !isProcessing && (if (isAppendMode) sources.size >= 2 else tracks.any { it.selected }),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val btnLabel = when {
                            isProcessing -> "Working..."
                            isAppendMode -> "Append ${sources.size} Files into MKV"
                            else -> "Start Multiplexing"
                        }
                        Text(btnLabel)
                    }
                    Text(statusText, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (selectedTab) {
                0 -> InputTab(
                    sources = sources,
                    tracks = tracks,
                    isAppendMode = isAppendMode,
                    isProcessing = isProcessing,
                    onToggleAppendMode = { isAppendMode = it },
                    onAddFiles = { multiFilePicker.launch(arrayOf("*/*")) },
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
                        val src = sources.find { it.id == track.sourceId } ?: return@InputTab
                        isProcessing = true
                        statusText = "Extracting ${track.type} track..."
                        scope.launch(Dispatchers.IO) {
                            val res = MkvEngine.extractTrackToDownloads(context, src, track)
                            withContext(Dispatchers.Main) {
                                isProcessing = false
                                statusText = res.fold(onSuccess = { it }, onFailure = { "Extract Error: ${it.message}" })
                            }
                        }
                    }
                )
                1 -> ChaptersTab(
                    chapters = chapters,
                    primaryDurationMs = ((sources.firstOrNull()?.durationSec ?: 0.0) * 1000).toLong(),
                    onAddChapter = {
                        val nextStart = chapters.lastOrNull()?.endMs ?: 0L
                        val newCh = ChapterItem(
                            startMs = nextStart,
                            endMs = nextStart + 60000L,
                            title = "Chapter ${chapters.size + 1}"
                        )
                        chapters = chapters + newCh
                    },
                    onAutoGenerate = { generated -> chapters = generated },
                    onEditChapter = { editingChapter = it },
                    onDeleteChapter = { ch -> chapters = chapters.filterNot { it.id == ch.id } }
                )
                2 -> AttachmentsTab(
                    attachments = attachments,
                    onAddAttachments = { attachmentPicker.launch(arrayOf("*/*")) },
                    onRemoveAttachment = { att ->
                        attachments = attachments.filterNot { it.id == att.id }
                        statusText = "Removed attachment ${att.name}"
                    }
                )
                3 -> TagsTab(
                    tags = tags,
                    onAddTag = { key, value ->
                        if (key.isNotBlank() && value.isNotBlank()) {
                            tags = tags + TagEntry(key = key.trim(), value = value.trim())
                        }
                    },
                    onRemoveTag = { tag -> tags = tags.filterNot { it.id == tag.id } }
                )
                4 -> OutputAndInfoTab(
                    globalTitle = globalTitle,
                    onGlobalTitleChange = { globalTitle = it },
                    outputFileName = outputFileName,
                    onOutputFileNameChange = { outputFileName = it },
                    splitTimeSeconds = splitTimeSeconds,
                    onSplitTimeChange = { splitTimeSeconds = it },
                    trimStart = trimStart,
                    onTrimStartChange = { trimStart = it },
                    trimEnd = trimEnd,
                    onTrimEndChange = { trimEnd = it },
                    keepChapters = keepChapters,
                    onKeepChaptersChange = { keepChapters = it },
                    infoDump = infoDump
                )
            }
        }
    }

    editingTrack?.let { track ->
        var editTitle by remember { mutableStateOf(track.title) }
        var editLang by remember { mutableStateOf(track.language) }
        var editDelay by remember { mutableStateOf(track.delayMs.toString()) }
        var editAspect by remember { mutableStateOf(track.aspectRatio) }
        var editRotation by remember { mutableStateOf(track.rotation) }
        var editDefault by remember { mutableStateOf(track.isDefault) }
        var editForced by remember { mutableStateOf(track.isForced) }
        var editHI by remember { mutableStateOf(track.isHearingImpaired) }
        var editComm by remember { mutableStateOf(track.isCommentary) }
        var editOrig by remember { mutableStateOf(track.isOriginal) }

        AlertDialog(
            onDismissRequest = { editingTrack = null },
            title = { Text("Edit ${track.type.uppercase()} Track") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = editTitle,
                        onValueChange = { editTitle = it },
                        label = { Text("Track Name (e.g. English 5.1)") },
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = editLang,
                            onValueChange = { editLang = it },
                            label = { Text("Lang (eng, hun)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = editDelay,
                            onValueChange = { editDelay = it },
                            label = { Text("Delay (ms)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (track.type == "video") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = editAspect,
                                onValueChange = { editAspect = it },
                                label = { Text("Aspect (16:9)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = editRotation,
                                onValueChange = { editRotation = it },
                                label = { Text("Rotate (90/180)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = editDefault, onCheckedChange = { editDefault = it })
                        Text("Default track flag")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = editForced, onCheckedChange = { editForced = it })
                        Text("Forced display flag")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = editHI, onCheckedChange = { editHI = it })
                        Text("Hearing impaired (SDH)")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = editComm, onCheckedChange = { editComm = it })
                        Text("Commentary track")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = editOrig, onCheckedChange = { editOrig = it })
                        Text("Original language track")
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    tracks = tracks.map {
                        if (it.id == track.id) it.copy(
                            title = editTitle,
                            language = editLang,
                            delayMs = editDelay.trim().toLongOrNull() ?: 0L,
                            aspectRatio = editAspect,
                            rotation = editRotation,
                            isDefault = editDefault,
                            isForced = editForced,
                            isHearingImpaired = editHI,
                            isCommentary = editComm,
                            isOriginal = editOrig
                        ) else it
                    }
                    editingTrack = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editingTrack = null }) { Text("Cancel") }
            }
        )
    }

    editingChapter?.let { ch ->
        var chTitle by remember { mutableStateOf(ch.title) }
        var chStart by remember { mutableStateOf(MkvEngine.formatTimestamp(ch.startMs)) }
        var chEnd by remember { mutableStateOf(MkvEngine.formatTimestamp(ch.endMs)) }

        AlertDialog(
            onDismissRequest = { editingChapter = null },
            title = { Text("Edit Chapter") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = chTitle,
                        onValueChange = { chTitle = it },
                        label = { Text("Chapter Title") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = chStart,
                        onValueChange = { chStart = it },
                        label = { Text("Start (HH:MM:SS.mmm)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = chEnd,
                        onValueChange = { chEnd = it },
                        label = { Text("End (HH:MM:SS.mmm)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val sMs = MkvEngine.parseTimestampToMs(chStart) ?: ch.startMs
                    val eMs = MkvEngine.parseTimestampToMs(chEnd) ?: ch.endMs
                    chapters = chapters.map {
                        if (it.id == ch.id) it.copy(title = chTitle, startMs = sMs, endMs = eMs) else it
                    }
                    editingChapter = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editingChapter = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun InputTab(
    sources: List<SourceFile>,
    tracks: List<MediaTrack>,
    isAppendMode: Boolean,
    isProcessing: Boolean,
    onToggleAppendMode: (Boolean) -> Unit,
    onAddFiles: () -> Unit,
    onRemoveSource: (SourceFile) -> Unit,
    onMoveSource: (Int, Int) -> Unit,
    onSelectAllTracks: (Boolean) -> Unit,
    onToggleTrack: (MediaTrack, Boolean) -> Unit,
    onEditTrack: (MediaTrack) -> Unit,
    onMoveTrack: (Int, Int) -> Unit,
    onExtractTrack: (MediaTrack) -> Unit
) {
    val density = LocalDensity.current
    var draggedSourceId by remember { mutableStateOf<String?>(null) }
    var sourceDragDeltaY by remember { mutableFloatStateOf(0f) }

    var draggedTrackId by remember { mutableStateOf<String?>(null) }
    var trackDragDeltaY by remember { mutableFloatStateOf(0f) }

    val currentSources by rememberUpdatedState(sources)
    val currentTracks by rememberUpdatedState(tracks)

    Column(
        modifier = Modifier.padding(16.dp).fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Sources (${sources.size})", style = MaterialTheme.typography.titleMedium)
            Button(onClick = onAddFiles) { Text("+ Add Files") }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = !isAppendMode,
                onClick = { onToggleAppendMode(false) },
                label = { Text("Multiplex Mode") }
            )
            FilterChip(
                selected = isAppendMode,
                onClick = { onToggleAppendMode(true) },
                label = { Text("Append Mode (Join Parts)") }
            )
        }

        if (sources.isNotEmpty()) {
            Text(
                "Long-press & drag a source card to reorder • Tap × to remove",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                sources.forEachIndexed { index, src ->
                    key(src.id) {
                        val badgeColor = colorForSource(src.colorIndex)
                        val isBeingDragged = draggedSourceId == src.id
                        val elevation by animateDpAsState(
                            targetValue = if (isBeingDragged) 8.dp else 1.dp,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "srcElev"
                        )

                        Surface(
                            shadowElevation = elevation,
                            tonalElevation = if (isBeingDragged) 6.dp else 2.dp,
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(if (isBeingDragged) 2.dp else 1.dp, badgeColor.copy(alpha = if (isBeingDragged) 1f else 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .zIndex(if (isBeingDragged) 10f else 0f)
                                .graphicsLayer {
                                    translationY = if (isBeingDragged) sourceDragDeltaY else 0f
                                    scaleX = if (isBeingDragged) 1.02f else 1f
                                    scaleY = if (isBeingDragged) 1.02f else 1f
                                }
                                .pointerInput(src.id) {
                                    val slotHeightPx = with(density) { 48.dp.toPx() }
                                    detectDragGesturesAfterLongPress(
                                        onDragStart = {
                                            draggedSourceId = src.id
                                            sourceDragDeltaY = 0f
                                        },
                                        onDragEnd = {
                                            draggedSourceId = null
                                            sourceDragDeltaY = 0f
                                        },
                                        onDragCancel = {
                                            draggedSourceId = null
                                            sourceDragDeltaY = 0f
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            sourceDragDeltaY += dragAmount.y
                                            val curIdx = currentSources.indexOfFirst { it.id == src.id }
                                            if (curIdx >= 0) {
                                                if (sourceDragDeltaY > slotHeightPx && curIdx < currentSources.lastIndex) {
                                                    onMoveSource(curIdx, curIdx + 1)
                                                    sourceDragDeltaY -= slotHeightPx
                                                } else if (sourceDragDeltaY < -slotHeightPx && curIdx > 0) {
                                                    onMoveSource(curIdx, curIdx - 1)
                                                    sourceDragDeltaY += slotHeightPx
                                                }
                                            }
                                        }
                                    )
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "⋮⋮",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = badgeColor,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(badgeColor)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "[#${index + 1}] ${src.name}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { onRemoveSource(src) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Text("×", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.titleMedium)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (!isAppendMode) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Tracks (Long-press drag • Tap edit)", style = MaterialTheme.typography.titleSmall)
                if (tracks.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(
                            onClick = { onSelectAllTracks(true) },
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            modifier = Modifier.height(28.dp)
                        ) { Text("All", style = MaterialTheme.typography.labelSmall) }
                        TextButton(
                            onClick = { onSelectAllTracks(false) },
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            modifier = Modifier.height(28.dp)
                        ) { Text("None", style = MaterialTheme.typography.labelSmall) }
                    }
                }
            }

            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                itemsIndexed(tracks, key = { _, item -> item.id }) { _, track ->
                    val srcColor = colorForSource(track.sourceColorIndex)
                    val titleSuffix = if (track.title.isNotBlank()) " - [${track.title}]" else ""
                    val extraSuffix = if (track.details.isNotBlank()) " (${track.details})" else ""
                    val headerLabel = "${track.type.uppercase()} • ${track.codec}$extraSuffix [${track.language}]$titleSuffix"
                    val isTrackDragged = draggedTrackId == track.id

                    Card(
                        border = BorderStroke(if (isTrackDragged) 2.5.dp else 1.5.dp, srcColor.copy(alpha = if (isTrackDragged) 1f else 0.75f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .zIndex(if (isTrackDragged) 10f else 0f)
                            .graphicsLayer {
                                translationY = if (isTrackDragged) trackDragDeltaY else 0f
                                scaleX = if (isTrackDragged) 1.02f else 1f
                                scaleY = if (isTrackDragged) 1.02f else 1f
                            }
                            .pointerInput(track.id) {
                                val rowSlotPx = with(density) { 68.dp.toPx() }
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        draggedTrackId = track.id
                                        trackDragDeltaY = 0f
                                    },
                                    onDragEnd = {
                                        draggedTrackId = null
                                        trackDragDeltaY = 0f
                                    },
                                    onDragCancel = {
                                        draggedTrackId = null
                                        trackDragDeltaY = 0f
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        trackDragDeltaY += dragAmount.y
                                        val cur = currentTracks.indexOfFirst { it.id == track.id }
                                        if (cur >= 0) {
                                            if (trackDragDeltaY > rowSlotPx && cur < currentTracks.lastIndex) {
                                                onMoveTrack(cur, cur + 1)
                                                trackDragDeltaY -= rowSlotPx
                                            } else if (trackDragDeltaY < -rowSlotPx && cur > 0) {
                                                onMoveTrack(cur, cur - 1)
                                                trackDragDeltaY += rowSlotPx
                                            }
                                        }
                                    }
                                )
                            }
                            .clickable { onEditTrack(track) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "⋮⋮",
                                style = MaterialTheme.typography.titleMedium,
                                color = srcColor,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )

                            Checkbox(
                                checked = track.selected,
                                onCheckedChange = { onToggleTrack(track, it) }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = headerLabel,
                                    fontWeight = FontWeight.SemiBold,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(srcColor))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${track.sourceName} (#${track.streamIndex})",
                                        color = srcColor,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                val badges = buildList {
                                    if (track.delayMs != 0L) add("Delay: ${track.delayMs}ms")
                                    if (track.aspectRatio.isNotBlank()) add("AR: ${track.aspectRatio}")
                                    if (track.rotation.isNotBlank()) add("Rot: ${track.rotation}°")
                                    if (track.isDefault) add("Default")
                                    if (track.isForced) add("Forced")
                                    if (track.isHearingImpaired) add("SDH")
                                    if (track.isCommentary) add("Commentary")
                                    if (track.isOriginal) add("Original")
                                }
                                if (badges.isNotEmpty()) {
                                    Text(
                                        text = badges.joinToString(" • "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }

                            if (track.type in listOf("audio", "subtitle")) {
                                TextButton(
                                    onClick = { onExtractTrack(track) },
                                    enabled = !isProcessing,
                                    contentPadding = PaddingValues(horizontal = 6.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Text("Extract", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Card(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Append Mode Active", fontWeight = FontWeight.Bold)
                    Text(
                        "Long-press and drag your source files above into playback order (e.g. Part 1, Part 2). All parts will be joined back-to-back into a single continuous MKV without re-encoding.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun ChaptersTab(
    chapters: List<ChapterItem>,
    primaryDurationMs: Long,
    onAddChapter: () -> Unit,
    onAutoGenerate: (List<ChapterItem>) -> Unit,
    onEditChapter: (ChapterItem) -> Unit,
    onDeleteChapter: (ChapterItem) -> Unit
) {
    var autoCount by remember { mutableStateOf("10") }

    Column(
        modifier = Modifier.padding(16.dp).fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Chapter Editor (${chapters.size})", style = MaterialTheme.typography.titleMedium)
            Button(onClick = onAddChapter) { Text("+ Add Chapter") }
        }

        // Quick Auto-Generate Equal Chapters Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = autoCount,
                onValueChange = { autoCount = it },
                label = { Text("Parts") },
                singleLine = true,
                modifier = Modifier.width(90.dp)
            )
            OutlinedButton(
                onClick = {
                    val n = autoCount.trim().toIntOrNull() ?: 10
                    onAutoGenerate(MkvEngine.generateEqualChapters(primaryDurationMs, n))
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Auto-Generate Equal Chapters")
            }
        }

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            itemsIndexed(chapters, key = { _, ch -> ch.id }) { idx, ch ->
                Card(modifier = Modifier.fillMaxWidth().clickable { onEditChapter(ch) }) {
                    Row(
                        modifier = Modifier.padding(12.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("#${idx + 1} • ${ch.title}", fontWeight = FontWeight.SemiBold)
                            Text(
                                "${MkvEngine.formatTimestamp(ch.startMs)}  →  ${MkvEngine.formatTimestamp(ch.endMs)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        TextButton(onClick = { onDeleteChapter(ch) }) {
                            Text("Delete", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AttachmentsTab(
    attachments: List<AttachmentItem>,
    onAddAttachments: () -> Unit,
    onRemoveAttachment: (AttachmentItem) -> Unit
) {
    Column(
        modifier = Modifier.padding(16.dp).fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Embedded Attachments", style = MaterialTheme.typography.titleMedium)
            Button(onClick = onAddAttachments) { Text("+ Add Fonts / Cover") }
        }
        Text(
            "Attach .ttf/.otf fonts for styled .ass subtitles or cover art.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(attachments, key = { _, item -> item.id }) { _, att ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(att.name, fontWeight = FontWeight.SemiBold)
                            Text("MIME: ${att.mimeType}", style = MaterialTheme.typography.bodySmall)
                        }
                        TextButton(onClick = { onRemoveAttachment(att) }) {
                            Text("Remove", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TagsTab(
    tags: List<TagEntry>,
    onAddTag: (String, String) -> Unit,
    onRemoveTag: (TagEntry) -> Unit
) {
    var newKey by remember { mutableStateOf("") }
    var newVal by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.padding(16.dp).fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Global Matroska Tags & Metadata", style = MaterialTheme.typography.titleMedium)
        Text(
            "Add or edit container tags (e.g., ARTIST, DIRECTOR, COMMENT, COPYRIGHT, DATE_RELEASED).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = newKey,
                onValueChange = { newKey = it },
                label = { Text("Tag Name") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = newVal,
                onValueChange = { newVal = it },
                label = { Text("Value") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(onClick = {
                onAddTag(newKey, newVal)
                newKey = ""
                newVal = ""
            }) { Text("Add") }
        }

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            itemsIndexed(tags, key = { _, t -> t.id }) { _, tag ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tag.key.uppercase(), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Text(tag.value, style = MaterialTheme.typography.bodyMedium)
                        }
                        TextButton(onClick = { onRemoveTag(tag) }) {
                            Text("Remove", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OutputAndInfoTab(
    globalTitle: String,
    onGlobalTitleChange: (String) -> Unit,
    outputFileName: String,
    onOutputFileNameChange: (String) -> Unit,
    splitTimeSeconds: String,
    onSplitTimeChange: (String) -> Unit,
    trimStart: String,
    onTrimStartChange: (String) -> Unit,
    trimEnd: String,
    onTrimEndChange: (String) -> Unit,
    keepChapters: Boolean,
    onKeepChaptersChange: (Boolean) -> Unit,
    infoDump: String
) {
    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("General & Segment Settings", style = MaterialTheme.typography.titleMedium)

        OutlinedTextField(
            value = globalTitle,
            onValueChange = onGlobalTitleChange,
            label = { Text("Segment / File Title (Metadata)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = outputFileName,
            onValueChange = onOutputFileNameChange,
            label = { Text("Destination Filename (.mkv)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = keepChapters, onCheckedChange = onKeepChaptersChange)
            Text("Include chapters in output MKV")
        }

        HorizontalDivider()

        Text("Trim / Cut Range & Splitting", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = trimStart,
                onValueChange = onTrimStartChange,
                label = { Text("Start (00:01:30)") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = trimEnd,
                onValueChange = onTrimEndChange,
                label = { Text("End (00:10:00)") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = splitTimeSeconds,
            onValueChange = onSplitTimeChange,
            label = { Text("Split duration in seconds (optional, e.g. 600)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        HorizontalDivider()

        Text("Media Info Inspector (MKVInfo)", style = MaterialTheme.typography.titleMedium)
        Card(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = infoDump,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}
