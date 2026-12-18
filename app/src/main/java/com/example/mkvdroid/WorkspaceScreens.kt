package com.example.mkvdroid

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object MkvIcons {
    val Add: ImageVector by lazy {
        ImageVector.Builder("Add", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 5f); lineTo(12f, 19f)
                moveTo(5f, 12f); lineTo(19f, 12f)
            }
        }.build()
    }

    val Check: ImageVector by lazy {
        ImageVector.Builder("Check", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 12.5f); lineTo(9.5f, 17f); lineTo(19f, 7.5f)
            }
        }.build()
    }

    val Close: ImageVector by lazy {
        ImageVector.Builder("Close", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6f, 6f); lineTo(18f, 18f)
                moveTo(18f, 6f); lineTo(6f, 18f)
            }
        }.build()
    }

    val Delete: ImageVector by lazy {
        ImageVector.Builder("Delete", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 6f); lineTo(20f, 6f)
                moveTo(9f, 6f); lineTo(9f, 4f); lineTo(15f, 4f); lineTo(15f, 6f)
                moveTo(6f, 6f); lineTo(7f, 20f); lineTo(17f, 20f); lineTo(18f, 6f)
                moveTo(10f, 10f); lineTo(10f, 16f)
                moveTo(14f, 10f); lineTo(14f, 16f)
            }
        }.build()
    }

    val Edit: ImageVector by lazy {
        ImageVector.Builder("Edit", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(16.5f, 3.5f); lineTo(20.5f, 7.5f); lineTo(8f, 20f); lineTo(4f, 20f); lineTo(4f, 16f); close()
                moveTo(14f, 6f); lineTo(18f, 10f)
            }
        }.build()
    }

    val Info: ImageVector by lazy {
        ImageVector.Builder("Info", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3f)
                arcTo(9f, 9f, 0f, false, true, 12f, 21f)
                arcTo(9f, 9f, 0f, false, true, 12f, 3f)
                moveTo(12f, 11f); lineTo(12f, 16f)
                moveTo(12f, 8f); lineTo(12f, 8.05f)
            }
        }.build()
    }

    val Workspace: ImageVector by lazy {
        ImageVector.Builder("Workspace", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3f); lineTo(21f, 7.5f); lineTo(12f, 12f); lineTo(3f, 7.5f); close()
                moveTo(3f, 12f); lineTo(12f, 16.5f); lineTo(21f, 12f)
                moveTo(3f, 16.5f); lineTo(12f, 21f); lineTo(21f, 16.5f)
            }
        }.build()
    }

    val Play: ImageVector by lazy {
        ImageVector.Builder("Play", 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(7f, 5f); lineTo(19f, 12f); lineTo(7f, 19f); close()
            }
        }.build()
    }

    val Settings: ImageVector by lazy {
        ImageVector.Builder("Settings", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 6f); lineTo(13f, 6f); moveTo(17f, 6f); lineTo(20f, 6f)
                moveTo(13f, 4f); lineTo(17f, 4f); lineTo(17f, 8f); lineTo(13f, 8f); close()
                moveTo(4f, 12f); lineTo(7f, 12f); moveTo(11f, 12f); lineTo(20f, 12f)
                moveTo(7f, 10f); lineTo(11f, 10f); lineTo(11f, 14f); lineTo(7f, 14f); close()
                moveTo(4f, 18f); lineTo(14f, 18f); moveTo(18f, 18f); lineTo(20f, 18f)
                moveTo(14f, 16f); lineTo(18f, 16f); lineTo(18f, 20f); lineTo(14f, 20f); close()
            }
        }.build()
    }

    val Queue: ImageVector by lazy {
        ImageVector.Builder("Queue", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 6f); lineTo(16f, 6f)
                moveTo(4f, 11f); lineTo(16f, 11f)
                moveTo(4f, 16f); lineTo(11f, 16f)
                moveTo(15f, 14f); lineTo(20f, 17f); lineTo(15f, 20f); close()
            }
        }.build()
    }

    val Tools: ImageVector by lazy {
        ImageVector.Builder("Tools", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(14.7f, 6.3f)
                arcTo(4.5f, 4.5f, 0f, false, false, 9.2f, 12.6f)
                lineTo(4.5f, 17.3f)
                lineTo(6.7f, 19.5f)
                lineTo(11.4f, 14.8f)
                arcTo(4.5f, 4.5f, 0f, false, false, 17.7f, 9.3f)
                lineTo(15f, 12f)
                lineTo(12f, 9f)
                close()
            }
        }.build()
    }

    val Bell: ImageVector by lazy {
        ImageVector.Builder("Bell", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(18f, 16f)
                lineTo(6f, 16f)
                lineTo(7.5f, 13.5f)
                lineTo(7.5f, 10f)
                arcTo(4.5f, 4.5f, 0f, false, true, 16.5f, 10f)
                lineTo(16.5f, 13.5f)
                close()
                moveTo(10f, 19f)
                arcTo(2f, 2f, 0f, false, false, 14f, 19f)
            }
        }.build()
    }
}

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

val QuickIsoLanguages = listOf("und", "eng", "jpn", "hun", "spa", "fre", "ger", "kor")
val QuickTagPresets = listOf("ARTIST", "DIRECTOR", "GENRE", "DATE_RELEASED", "COMMENT", "COPYRIGHT", "ALBUM")

enum class AppThemeMode(val label: String) {
    SYSTEM("System"),
    DARK("Dark"),
    LIGHT("Light"),
    AMOLED("AMOLED")
}

enum class AccentOption(
    val label: String,
    val primaryDark: Color,
    val primaryLight: Color,
    val onPrimaryDark: Color,
    val containerDark: Color,
    val containerLight: Color
) {
    CYAN("Cyan", Color(0xFF22D3EE), Color(0xFF0891B2), Color(0xFF00363D), Color(0xFF083344), Color(0xFFCFFAFE)),
    EMERALD("Emerald", Color(0xFF34D399), Color(0xFF059669), Color(0xFF003824), Color(0xFF064E3B), Color(0xFFD1FAE5)),
    VIOLET("Violet", Color(0xFFA78BFA), Color(0xFF7C3AED), Color(0xFF2E1065), Color(0xFF3B0764), Color(0xFFEDE9FE)),
    AMBER("Amber", Color(0xFFFBBF24), Color(0xFFD97706), Color(0xFF451A03), Color(0xFF78350F), Color(0xFFFEF3C7)),
    CORAL("Coral", Color(0xFFFB7185), Color(0xFFE11D48), Color(0xFF4C0519), Color(0xFF881337), Color(0xFFFFE4E6))
}

enum class MuxerSection {
    STREAMS,
    ATTACHMENTS
}

enum class JobsSection {
    CURRENT,
    HISTORY
}

enum class ToolsSection {
    HEADER_EDITOR,
    MEDIA_INFO
}

enum class ChaptersTagsSection {
    CHAPTERS,
    TAGS
}

data class BatchRuleConfig(
    val keepLanguagesCsv: String = "",
    val stripSubtitles: Boolean = false,
    val outputSuffix: String = "_batch"
)

data class MkvPreferences(
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val accent: AccentOption = AccentOption.CYAN,
    val defaultOutputSuffix: String = "_muxed",
    val preserveChaptersByDefault: Boolean = true,
    val notificationsEnabled: Boolean = true
)

object MkvPrefsStore {
    private const val PREF_NAME = "mkvdroid_prefs"
    private const val KEY_THEME = "theme_mode"
    private const val KEY_ACCENT = "accent_option"
    private const val KEY_SUFFIX = "default_suffix"
    private const val KEY_CHAPTERS = "preserve_chapters"
    private const val KEY_NOTIFICATIONS = "notifications_enabled"

    fun load(context: Context): MkvPreferences {
        val sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val themeName = sp.getString(KEY_THEME, AppThemeMode.DARK.name)
        val accentName = sp.getString(KEY_ACCENT, AccentOption.CYAN.name)
        val theme = AppThemeMode.entries.find { it.name == themeName } ?: AppThemeMode.DARK
        val accent = AccentOption.entries.find { it.name == accentName } ?: AccentOption.CYAN
        val suffix = sp.getString(KEY_SUFFIX, "_muxed") ?: "_muxed"
        val keepCh = sp.getBoolean(KEY_CHAPTERS, true)
        val notifOn = sp.getBoolean(KEY_NOTIFICATIONS, true)
        return MkvPreferences(theme, accent, suffix, keepCh, notifOn)
    }

    fun save(context: Context, prefs: MkvPreferences) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_THEME, prefs.themeMode.name)
            .putString(KEY_ACCENT, prefs.accent.name)
            .putString(KEY_SUFFIX, prefs.defaultOutputSuffix)
            .putBoolean(KEY_CHAPTERS, prefs.preserveChaptersByDefault)
            .putBoolean(KEY_NOTIFICATIONS, prefs.notificationsEnabled)
            .apply()
    }
}

@Composable
fun MkvDroidTheme(
    themeMode: AppThemeMode,
    accent: AccentOption,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        AppThemeMode.SYSTEM -> systemDark
        AppThemeMode.DARK, AppThemeMode.AMOLED -> true
        AppThemeMode.LIGHT -> false
    }

    val colorScheme = if (!useDark) {
        lightColorScheme(
            primary = accent.primaryLight,
            onPrimary = Color.White,
            primaryContainer = accent.containerLight,
            onPrimaryContainer = Color(0xFF0F172A),
            secondary = accent.primaryLight,
            secondaryContainer = accent.containerLight,
            onSecondaryContainer = Color(0xFF0F172A),
            background = Color(0xFFF8FAFC),
            surface = Color(0xFFFFFFFF),
            surfaceVariant = Color(0xFFE2E8F0)
        )
    } else if (themeMode == AppThemeMode.AMOLED) {
        darkColorScheme(
            primary = accent.primaryDark,
            onPrimary = accent.onPrimaryDark,
            primaryContainer = accent.containerDark,
            onPrimaryContainer = Color(0xFFF8FAFC),
            secondary = accent.primaryDark,
            secondaryContainer = accent.containerDark,
            onSecondaryContainer = Color(0xFFF8FAFC),
            background = Color.Black,
            surface = Color.Black,
            surfaceContainerLow = Color.Black,
            surfaceContainer = Color(0xFF0C0C0F),
            surfaceContainerHigh = Color(0xFF16161B),
            surfaceVariant = Color(0xFF16161B),
            outline = Color(0xFF2E2E38)
        )
    } else {
        darkColorScheme(
            primary = accent.primaryDark,
            onPrimary = accent.onPrimaryDark,
            primaryContainer = accent.containerDark,
            onPrimaryContainer = Color(0xFFF8FAFC),
            secondary = accent.primaryDark,
            secondaryContainer = accent.containerDark,
            onSecondaryContainer = Color(0xFFF8FAFC),
            background = Color(0xFF0F1117),
            surface = Color(0xFF141720),
            surfaceContainerLow = Color(0xFF141720),
            surfaceContainer = Color(0xFF1B1F2B),
            surfaceContainerHigh = Color(0xFF232837),
            surfaceVariant = Color(0xFF232837)
        )
    }

    MaterialTheme(colorScheme = colorScheme, content = content)
}

@Composable
fun MkvSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEachIndexed { idx, label ->
                val selected = idx == selectedIndex
                Surface(
                    shape = CircleShape,
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .clickable { onSelect(idx) }
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MuxerScreen(
    section: MuxerSection,
    onSelectSection: (MuxerSection) -> Unit,
    sources: List<SourceFile>,
    tracks: List<MediaTrack>,
    attachments: List<AttachmentItem>,
    isAppendMode: Boolean,
    isProcessing: Boolean,
    onToggleAppendMode: (Boolean) -> Unit,
    onAddFiles: () -> Unit,
    onAddAttachments: () -> Unit,
    onRemoveSource: (SourceFile) -> Unit,
    onMoveSource: (Int, Int) -> Unit,
    onSelectAllTracks: (Boolean) -> Unit,
    onToggleTrack: (MediaTrack, Boolean) -> Unit,
    onEditTrack: (MediaTrack) -> Unit,
    onMoveTrack: (Int, Int) -> Unit,
    onExtractTrack: (MediaTrack) -> Unit,
    onRemoveAttachment: (AttachmentItem) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Clean full-width segmented switchers (zero horizontal scrolling)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MkvSegmentedControl(
                options = listOf(
                    "Streams (${tracks.count { it.selected }})",
                    "Attachments (${attachments.size})"
                ),
                selectedIndex = if (section == MuxerSection.STREAMS) 0 else 1,
                onSelect = { idx ->
                    onSelectSection(if (idx == 0) MuxerSection.STREAMS else MuxerSection.ATTACHMENTS)
                }
            )

            if (section == MuxerSection.STREAMS) {
                MkvSegmentedControl(
                    options = listOf("Multiplex Mode", "Join Parts Mode"),
                    selectedIndex = if (isAppendMode) 1 else 0,
                    onSelect = { idx -> onToggleAppendMode(idx == 1) }
                )
            }
        }

        when (section) {
            MuxerSection.STREAMS -> StreamsSubScreen(
                sources = sources,
                tracks = tracks,
                isAppendMode = isAppendMode,
                isProcessing = isProcessing,
                onAddFiles = onAddFiles,
                onRemoveSource = onRemoveSource,
                onMoveSource = onMoveSource,
                onSelectAllTracks = onSelectAllTracks,
                onToggleTrack = onToggleTrack,
                onEditTrack = onEditTrack,
                onMoveTrack = onMoveTrack,
                onExtractTrack = onExtractTrack
            )
            MuxerSection.ATTACHMENTS -> AttachmentsSubScreen(
                attachments = attachments,
                onAddAttachments = onAddAttachments,
                onRemoveAttachment = onRemoveAttachment
            )
        }
    }
}

@Composable
private fun StreamsSubScreen(
    sources: List<SourceFile>,
    tracks: List<MediaTrack>,
    isAppendMode: Boolean,
    isProcessing: Boolean,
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
    val spacingPx = with(density) { 8.dp.toPx() }

    var draggedSourceId by remember { mutableStateOf<String?>(null) }
    var sourceDragDeltaY by remember { mutableFloatStateOf(0f) }

    var draggedTrackId by remember { mutableStateOf<String?>(null) }
    var trackDragDeltaY by remember { mutableFloatStateOf(0f) }

    val currentSources by rememberUpdatedState(sources)
    val currentTracks by rememberUpdatedState(tracks)

    if (sources.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("No Media Loaded", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Tap + to add MKV, MP4, audio, or subtitle files. Long-press any source or track card to reorder within its list.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(onClick = onAddFiles) {
                        Icon(MkvIcons.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Media Files")
                    }
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 152.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Sources (${sources.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    "Long-press & drag to reorder",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        itemsIndexed(sources, key = { _, s -> "src_${s.id}" }) { index, src ->
            val badgeColor = colorForSource(src.colorIndex)
            val isBeingDragged = draggedSourceId == src.id
            var itemHeightPx by remember { mutableFloatStateOf(with(density) { 46.dp.toPx() }) }
            val elevation by animateDpAsState(
                targetValue = if (isBeingDragged) 8.dp else 1.dp,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "srcElev"
            )

            Surface(
                shadowElevation = elevation,
                tonalElevation = if (isBeingDragged) 6.dp else 2.dp,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(
                    if (isBeingDragged) 2.dp else 1.dp,
                    badgeColor.copy(alpha = if (isBeingDragged) 1f else 0.65f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .onSizeChanged { if (it.height > 0) itemHeightPx = it.height.toFloat() }
                    .zIndex(if (isBeingDragged) 10f else 0f)
                    .graphicsLayer {
                        translationY = if (isBeingDragged) sourceDragDeltaY else 0f
                        scaleX = if (isBeingDragged) 1.02f else 1f
                        scaleY = if (isBeingDragged) 1.02f else 1f
                    }
                    .pointerInput(src.id) {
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
                                val curIdx = currentSources.indexOfFirst { it.id == src.id }
                                if (curIdx < 0) return@detectDragGesturesAfterLongPress
                                val pitchPx = (itemHeightPx + spacingPx).coerceAtLeast(1f)
                                val minAllowed = if (curIdx == 0) 0f else -pitchPx * 1.15f
                                val maxAllowed = if (curIdx == currentSources.lastIndex) 0f else pitchPx * 1.15f
                                sourceDragDeltaY = (sourceDragDeltaY + dragAmount.y).coerceIn(minAllowed, maxAllowed)

                                if (sourceDragDeltaY >= pitchPx * 0.65f && curIdx < currentSources.lastIndex) {
                                    onMoveSource(curIdx, curIdx + 1)
                                    sourceDragDeltaY -= pitchPx
                                    if (curIdx + 1 == currentSources.lastIndex) {
                                        sourceDragDeltaY = sourceDragDeltaY.coerceAtMost(0f)
                                    }
                                } else if (sourceDragDeltaY <= -pitchPx * 0.65f && curIdx > 0) {
                                    onMoveSource(curIdx, curIdx - 1)
                                    sourceDragDeltaY += pitchPx
                                    if (curIdx - 1 == 0) {
                                        sourceDragDeltaY = sourceDragDeltaY.coerceAtLeast(0f)
                                    }
                                }
                            }
                        )
                    }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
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
                        text = "#${index + 1}  ${src.name}",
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
                        Icon(
                            MkvIcons.Close,
                            contentDescription = "Remove source",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        if (!isAppendMode) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Tracks (${tracks.count { it.selected }}/${tracks.size}) • Tap to edit",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (tracks.isNotEmpty()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            TextButton(
                                onClick = { onSelectAllTracks(true) },
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier.height(30.dp)
                            ) { Text("All", style = MaterialTheme.typography.labelSmall) }
                            TextButton(
                                onClick = { onSelectAllTracks(false) },
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier.height(30.dp)
                            ) { Text("None", style = MaterialTheme.typography.labelSmall) }
                        }
                    }
                }
            }

            itemsIndexed(tracks, key = { _, item -> "trk_${item.id}" }) { _, track ->
                val srcColor = colorForSource(track.sourceColorIndex)
                val titleSuffix = if (track.title.isNotBlank()) " • ${track.title}" else ""
                val extraSuffix = if (track.details.isNotBlank()) " (${track.details})" else ""
                val headerLabel = "${track.type.uppercase()} • ${track.codec}$extraSuffix [${track.language}]$titleSuffix"
                val isTrackDragged = draggedTrackId == track.id
                var trackHeightPx by remember { mutableFloatStateOf(with(density) { 68.dp.toPx() }) }

                Card(
                    border = BorderStroke(
                        if (isTrackDragged) 2.5.dp else 1.5.dp,
                        srcColor.copy(alpha = if (isTrackDragged) 1f else 0.75f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onSizeChanged { if (it.height > 0) trackHeightPx = it.height.toFloat() }
                        .zIndex(if (isTrackDragged) 10f else 0f)
                        .graphicsLayer {
                            translationY = if (isTrackDragged) trackDragDeltaY else 0f
                            scaleX = if (isTrackDragged) 1.02f else 1f
                            scaleY = if (isTrackDragged) 1.02f else 1f
                        }
                        .pointerInput(track.id) {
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
                                    val cur = currentTracks.indexOfFirst { it.id == track.id }
                                    if (cur < 0) return@detectDragGesturesAfterLongPress
                                    val pitchPx = (trackHeightPx + spacingPx).coerceAtLeast(1f)
                                    val minAllowed = if (cur == 0) 0f else -pitchPx * 1.15f
                                    val maxAllowed = if (cur == currentTracks.lastIndex) 0f else pitchPx * 1.15f
                                    trackDragDeltaY = (trackDragDeltaY + dragAmount.y).coerceIn(minAllowed, maxAllowed)

                                    if (trackDragDeltaY >= pitchPx * 0.65f && cur < currentTracks.lastIndex) {
                                        onMoveTrack(cur, cur + 1)
                                        trackDragDeltaY -= pitchPx
                                        if (cur + 1 == currentTracks.lastIndex) {
                                            trackDragDeltaY = trackDragDeltaY.coerceAtMost(0f)
                                        }
                                    } else if (trackDragDeltaY <= -pitchPx * 0.65f && cur > 0) {
                                        onMoveTrack(cur, cur - 1)
                                        trackDragDeltaY += pitchPx
                                        if (cur - 1 == 0) {
                                            trackDragDeltaY = trackDragDeltaY.coerceAtLeast(0f)
                                        }
                                    }
                                }
                            )
                        }
                        .clickable { onEditTrack(track) }
                ) {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 8.dp)
                            .fillMaxWidth(),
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
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(srcColor)
                                )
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
                                if (track.stretchFactor.isNotBlank()) add("Stretch: ${track.stretchFactor}x")
                                if (track.aspectRatio.isNotBlank()) add("AR: ${track.aspectRatio}")
                                if (track.rotation.isNotBlank()) add("Rot: ${track.rotation}°")
                                if (track.isDefault) add("Default")
                                if (track.isForced) add("Forced")
                                if (track.isHearingImpaired) add("SDH")
                                if (track.isVisualImpaired) add("AD")
                                if (track.isCommentary) add("Commentary")
                                if (track.isOriginal) add("Original")
                            }
                            if (badges.isNotEmpty()) {
                                Text(
                                    text = badges.joinToString(" • "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        if (track.type in listOf("audio", "subtitle")) {
                            TextButton(
                                onClick = { onExtractTrack(track) },
                                enabled = !isProcessing,
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text("Extract", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        } else {
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Join Parts Mode Active", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(
                            "Long-press and drag your source files above into playback order (Part 1, Part 2, etc.). Tap Join Parts below to stitch them into one synced MKV.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AttachmentsSubScreen(
    attachments: List<AttachmentItem>,
    onAddAttachments: () -> Unit,
    onRemoveAttachment: (AttachmentItem) -> Unit
) {
    if (attachments.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("No Attachments", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Attach .ttf or .otf fonts for styled ASS/SSA subtitles, or cover art images (.jpg / .png).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(onClick = onAddAttachments) {
                        Icon(MkvIcons.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Fonts / Cover Art")
                    }
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 152.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(attachments, key = { _, item -> item.id }) { _, att ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .padding(14.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(att.name, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            "MIME: ${att.mimeType}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { onRemoveAttachment(att) }) {
                        Icon(
                            MkvIcons.Delete,
                            contentDescription = "Remove attachment",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun JobsScreen(
    section: JobsSection,
    onSelectSection: (JobsSection) -> Unit,
    jobs: List<MuxJob>,
    history: List<JobHistoryEntry>,
    canQueueCurrent: Boolean,
    isProcessing: Boolean,
    onQueueCurrentWorkspace: () -> Unit,
    onOpenBatchWizard: () -> Unit,
    onRunQueue: () -> Unit,
    onRetryJob: (MuxJob) -> Unit,
    onRemoveJob: (MuxJob) -> Unit,
    onRemoveHistoryEntry: (JobHistoryEntry) -> Unit,
    onClearHistory: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            MkvSegmentedControl(
                options = listOf(
                    "Current (${jobs.size})",
                    "History (${history.size})"
                ),
                selectedIndex = if (section == JobsSection.CURRENT) 0 else 1,
                onSelect = { idx ->
                    onSelectSection(if (idx == 0) JobsSection.CURRENT else JobsSection.HISTORY)
                }
            )
        }

        when (section) {
            JobsSection.CURRENT -> CurrentJobsSubScreen(
                jobs = jobs,
                canQueueCurrent = canQueueCurrent,
                isProcessing = isProcessing,
                onQueueCurrent = onQueueCurrentWorkspace,
                onOpenBatchWizard = onOpenBatchWizard,
                onRunQueue = onRunQueue,
                onRetryJob = onRetryJob,
                onRemoveJob = onRemoveJob
            )
            JobsSection.HISTORY -> HistorySubScreen(
                history = history,
                onRemoveEntry = onRemoveHistoryEntry,
                onClearHistory = onClearHistory
            )
        }
    }
}

@Composable
private fun CurrentJobsSubScreen(
    jobs: List<MuxJob>,
    canQueueCurrent: Boolean,
    isProcessing: Boolean,
    onQueueCurrent: () -> Unit,
    onOpenBatchWizard: () -> Unit,
    onRunQueue: () -> Unit,
    onRetryJob: (MuxJob) -> Unit,
    onRemoveJob: (MuxJob) -> Unit
) {
    val pendingCount = jobs.count { it.status == JobStatus.PENDING || it.status == JobStatus.FAILED }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(MkvIcons.Queue, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Text("Current Jobs & Queue", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                    Text(
                        "Monitor active exports with live progress and ETA, queue workspace tasks, or batch-process multiple episodes.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = onQueueCurrent,
                            enabled = canQueueCurrent && !isProcessing,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Queue Current", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Button(
                            onClick = onOpenBatchWizard,
                            enabled = !isProcessing,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Batch Episodes", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    if (pendingCount > 0 || isProcessing) {
                        Button(
                            onClick = onRunQueue,
                            enabled = pendingCount > 0 && !isProcessing,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (isProcessing) "Processing Active Job..." else "Run Queued Jobs ($pendingCount)")
                        }
                    }
                }
            }
        }

        if (jobs.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("No Active or Queued Jobs", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(
                            "Start an export in Muxer, tap 'Queue Current' to stage tracks, or open History to review completed jobs.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            itemsIndexed(jobs, key = { _, j -> j.id }) { idx, job ->
                val isRunning = job.status == JobStatus.RUNNING
                val statusColor = when (job.status) {
                    JobStatus.PENDING -> MaterialTheme.colorScheme.onSurfaceVariant
                    JobStatus.RUNNING -> MaterialTheme.colorScheme.primary
                    JobStatus.DONE -> Color(0xFF34D399)
                    JobStatus.FAILED -> MaterialTheme.colorScheme.error
                }
                Card(
                    border = if (isRunning) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .padding(14.dp)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "#${idx + 1} • ${job.title}",
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Surface(color = statusColor.copy(alpha = 0.16f), shape = CircleShape) {
                                        Text(
                                            job.status.label,
                                            color = statusColor,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    "${job.outputFileName} • ${job.outputContainer.label} • ${if (job.isAppendMode) "${job.sources.size} parts" else "${job.activeTracks.size} tracks"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (job.status == JobStatus.FAILED && !isProcessing) {
                                TextButton(onClick = { onRetryJob(job) }) {
                                    Text("Retry")
                                }
                            }
                            IconButton(onClick = { onRemoveJob(job) }, enabled = !isRunning) {
                                Icon(MkvIcons.Delete, contentDescription = "Remove job", tint = MaterialTheme.colorScheme.error)
                            }
                        }

                        if (isRunning) {
                            if (job.progress > 0f) {
                                LinearProgressIndicator(
                                    progress = { job.progress.coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (job.progress > 0f) "${(job.progress * 100f).toInt()}% • Elapsed ${MkvEngine.formatDurationShort(job.elapsedMs)}" else "Preparing...",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "ETA: ${job.etaText.ifBlank { "Calculating..." }}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        if (job.status == JobStatus.FAILED && job.resultMessage.isNotBlank()) {
                            Text(
                                job.resultMessage,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistorySubScreen(
    history: List<JobHistoryEntry>,
    onRemoveEntry: (JobHistoryEntry) -> Unit,
    onClearHistory: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (history.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Past Jobs (${history.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    TextButton(onClick = onClearHistory) {
                        Text("Clear History")
                    }
                }
            }
        }

        if (history.isEmpty()) {
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("No Job History Yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            "Finished exports, joined parts, header edits, and batch runs will appear here with completion time and output details.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            itemsIndexed(history, key = { _, e -> e.id }) { _, entry ->
                val statusColor = if (entry.succeeded) Color(0xFF34D399) else MaterialTheme.colorScheme.error
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .padding(14.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    entry.title,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Surface(color = statusColor.copy(alpha = 0.16f), shape = CircleShape) {
                                    Text(
                                        if (entry.succeeded) "Done" else "Failed",
                                        color = statusColor,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                "${entry.outputFileName} • ${entry.containerLabel}${if (entry.tracksSummary.isNotBlank()) " • ${entry.tracksSummary}" else ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "${dateFormat.format(Date(entry.timestampMs))} • Took ${MkvEngine.formatDurationShort(entry.elapsedMs)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (entry.resultMessage.isNotBlank()) {
                                Text(
                                    entry.resultMessage,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (entry.succeeded) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        IconButton(onClick = { onRemoveEntry(entry) }) {
                            Icon(MkvIcons.Delete, contentDescription = "Remove history entry", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ToolsScreen(
    section: ToolsSection,
    onSelectSection: (ToolsSection) -> Unit,
    isProcessing: Boolean,
    headerSource: SourceFile?,
    headerTracks: List<MediaTrack>,
    headerTitle: String,
    headerOutputName: String,
    canUseCurrentSource: Boolean,
    onPickHeaderFile: () -> Unit,
    onLoadCurrentForHeaderEdit: () -> Unit,
    onHeaderTitleChange: (String) -> Unit,
    onHeaderOutputNameChange: (String) -> Unit,
    onEditHeaderTrack: (MediaTrack) -> Unit,
    onApplyHeaderEdits: () -> Unit,
    infoDump: String
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            MkvSegmentedControl(
                options = listOf("Headers", "Media Info"),
                selectedIndex = if (section == ToolsSection.HEADER_EDITOR) 0 else 1,
                onSelect = { idx ->
                    onSelectSection(if (idx == 0) ToolsSection.HEADER_EDITOR else ToolsSection.MEDIA_INFO)
                }
            )
        }

        when (section) {
            ToolsSection.HEADER_EDITOR -> HeaderEditorSubScreen(
                headerSource = headerSource,
                headerTracks = headerTracks,
                headerTitle = headerTitle,
                headerOutputName = headerOutputName,
                canUseCurrentSource = canUseCurrentSource,
                isProcessing = isProcessing,
                onPickFile = onPickHeaderFile,
                onUseCurrentSource = onLoadCurrentForHeaderEdit,
                onTitleChange = onHeaderTitleChange,
                onOutputNameChange = onHeaderOutputNameChange,
                onEditTrack = onEditHeaderTrack,
                onApplyEdits = onApplyHeaderEdits
            )
            ToolsSection.MEDIA_INFO -> MediaInfoSubScreen(infoDump = infoDump)
        }
    }
}

@Composable
private fun HeaderEditorSubScreen(
    headerSource: SourceFile?,
    headerTracks: List<MediaTrack>,
    headerTitle: String,
    headerOutputName: String,
    canUseCurrentSource: Boolean,
    isProcessing: Boolean,
    onPickFile: () -> Unit,
    onUseCurrentSource: () -> Unit,
    onTitleChange: (String) -> Unit,
    onOutputNameChange: (String) -> Unit,
    onEditTrack: (MediaTrack) -> Unit,
    onApplyEdits: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Matroska Header Editor", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Quickly modify Segment Title, track names, ISO languages, aspect ratios, and Default/Forced/SDH flags while preserving all streams, chapters, and attachments.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(onClick = onPickFile, enabled = !isProcessing, modifier = Modifier.weight(1f)) {
                            Text("Open File")
                        }
                        if (canUseCurrentSource) {
                            OutlinedButton(onClick = onUseCurrentSource, enabled = !isProcessing, modifier = Modifier.weight(1f)) {
                                Text("Load Muxer #1")
                            }
                        }
                    }
                }
            }
        }

        if (headerSource != null) {
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Source: ${headerSource.name}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        OutlinedTextField(
                            value = headerTitle,
                            onValueChange = onTitleChange,
                            label = { Text("Segment Title") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = headerOutputName,
                            onValueChange = onOutputNameChange,
                            label = { Text("Output Filename (.mkv)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = onApplyEdits,
                            enabled = !isProcessing && headerTracks.isNotEmpty(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (isProcessing) "Saving Headers..." else "Save Header Edits to Downloads")
                        }
                    }
                }
            }

            item {
                Text("Streams (${headerTracks.size}) • Tap any stream to edit headers", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            }

            itemsIndexed(headerTracks, key = { _, t -> "hdr_${t.id}" }) { _, track ->
                Card(modifier = Modifier.fillMaxWidth().clickable { onEditTrack(track) }) {
                    Row(
                        modifier = Modifier.padding(12.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            val tName = if (track.title.isNotBlank()) " • ${track.title}" else ""
                            Text(
                                "#${track.streamIndex} ${track.type.uppercase()} • ${track.codec} [${track.language}]$tName",
                                fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            val flags = buildList {
                                if (track.isDefault) add("Default")
                                if (track.isForced) add("Forced")
                                if (track.isHearingImpaired) add("SDH")
                                if (track.isVisualImpaired) add("AD")
                                if (track.isCommentary) add("Commentary")
                                if (track.isOriginal) add("Original")
                                if (track.aspectRatio.isNotBlank()) add("AR: ${track.aspectRatio}")
                                if (track.rotation.isNotBlank()) add("Rot: ${track.rotation}°")
                            }
                            Text(
                                if (flags.isNotEmpty()) flags.joinToString(" • ") else "No flags set",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (flags.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(MkvIcons.Edit, contentDescription = "Edit headers", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun MediaInfoSubScreen(infoDump: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(MkvIcons.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Text("Container & Stream Inspector", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = infoDump,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                modifier = Modifier.padding(14.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChaptersAndTagsScreen(
    section: ChaptersTagsSection,
    onSelectSection: (ChaptersTagsSection) -> Unit,
    chapters: List<ChapterItem>,
    primaryDurationMs: Long,
    onAddChapter: () -> Unit,
    onAutoGenerate: (List<ChapterItem>) -> Unit,
    onImportChapters: () -> Unit,
    onExportChapters: (Boolean) -> Unit,
    onEditChapter: (ChapterItem) -> Unit,
    onDeleteChapter: (ChapterItem) -> Unit,
    tags: List<TagEntry>,
    onAddTag: (String, String) -> Unit,
    onRemoveTag: (TagEntry) -> Unit
) {
    var autoCount by remember { mutableStateOf("10") }
    var newTagKey by remember { mutableStateOf("") }
    var newTagVal by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            MkvSegmentedControl(
                options = listOf("Chapters (${chapters.size})", "Global Tags (${tags.size})"),
                selectedIndex = if (section == ChaptersTagsSection.CHAPTERS) 0 else 1,
                onSelect = { idx ->
                    onSelectSection(if (idx == 0) ChaptersTagsSection.CHAPTERS else ChaptersTagsSection.TAGS)
                }
            )
        }

        if (section == ChaptersTagsSection.CHAPTERS) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Chapter Editor", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Button(onClick = onAddChapter) {
                        Icon(MkvIcons.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = onImportChapters, modifier = Modifier.weight(1f)) {
                        Text("Import", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onExportChapters(false) },
                        enabled = chapters.isNotEmpty(),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save .txt", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onExportChapters(true) },
                        enabled = chapters.isNotEmpty(),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save .xml", maxLines = 1)
                    }
                }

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
                        modifier = Modifier.width(88.dp)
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

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(chapters, key = { _, ch -> ch.id }) { idx, ch ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onEditChapter(ch) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .fillMaxWidth(),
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
                                IconButton(onClick = { onEditChapter(ch) }) {
                                    Icon(MkvIcons.Edit, contentDescription = "Edit chapter", modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onDeleteChapter(ch) }) {
                                    Icon(
                                        MkvIcons.Delete,
                                        contentDescription = "Delete chapter",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Global Matroska Tags", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    QuickTagPresets.forEach { preset ->
                        FilterChip(
                            selected = newTagKey.equals(preset, ignoreCase = true),
                            onClick = { newTagKey = preset },
                            shape = CircleShape,
                            label = { Text(preset, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newTagKey,
                        onValueChange = { newTagKey = it },
                        label = { Text("Tag Name") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = newTagVal,
                        onValueChange = { newTagVal = it },
                        label = { Text("Value") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            onAddTag(newTagKey, newTagVal)
                            newTagKey = ""
                            newTagVal = ""
                        }
                    ) { Text("Add") }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(tags, key = { _, t -> t.id }) { _, tag ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        tag.key.uppercase(),
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(tag.value, style = MaterialTheme.typography.bodyMedium)
                                }
                                IconButton(onClick = { onRemoveTag(tag) }) {
                                    Icon(
                                        MkvIcons.Delete,
                                        contentDescription = "Remove tag",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    prefs: MkvPreferences,
    hasNotificationPermission: Boolean,
    manifestHasNotificationPermission: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onOpenAndroidNotificationSettings: () -> Unit,
    onSendTestNotification: () -> Unit,
    onUpdatePrefs: (MkvPreferences) -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(MkvIcons.Bell, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    Text("Notifications", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text("Job progress & completion alerts", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text(
                            "Shows a live progress bar with ETA while processing and notifies when a job finishes. Tapping opens Jobs & History.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = prefs.notificationsEnabled,
                        onCheckedChange = { enabled ->
                            onUpdatePrefs(prefs.copy(notificationsEnabled = enabled))
                            if (enabled && !hasNotificationPermission) {
                                onRequestNotificationPermission()
                            }
                        }
                    )
                }
                if (!manifestHasNotificationPermission) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                "Manifest Permission Missing",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                "Android 13+ locks notifications until you add <uses-permission android:name=\"android.permission.POST_NOTIFICATIONS\" /> inside AndroidManifest.xml (above <application>) and rebuild.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                } else if (prefs.notificationsEnabled && !hasNotificationPermission) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = onRequestNotificationPermission,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Allow Alerts", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = onOpenAndroidNotificationSettings,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("System Settings", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                } else if (prefs.notificationsEnabled) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = onSendTestNotification,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Send Test Alert", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = onOpenAndroidNotificationSettings,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("System Settings", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Appearance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("Theme Mode", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                MkvSegmentedControl(
                    options = AppThemeMode.entries.map { it.label },
                    selectedIndex = AppThemeMode.entries.indexOf(prefs.themeMode).coerceAtLeast(0),
                    onSelect = { idx ->
                        onUpdatePrefs(prefs.copy(themeMode = AppThemeMode.entries[idx]))
                    }
                )

                HorizontalDivider()

                Text("Accent Color", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AccentOption.entries.forEach { option ->
                        val isSelected = prefs.accent == option
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(MaterialTheme.shapes.small)
                                .clickable { onUpdatePrefs(prefs.copy(accent = option)) }
                                .padding(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(option.primaryDark)
                                    .then(
                                        if (isSelected) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                        else Modifier
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        MkvIcons.Check,
                                        contentDescription = option.label,
                                        tint = option.onPrimaryDark,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Text(
                                option.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }

        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Muxing Defaults", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = prefs.defaultOutputSuffix,
                    onValueChange = { onUpdatePrefs(prefs.copy(defaultOutputSuffix = it)) },
                    label = { Text("Default Output Suffix (e.g. _muxed)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Preserve chapters by default", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text(
                            "Automatically include source or edited chapters when exporting",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = prefs.preserveChaptersByDefault,
                        onCheckedChange = { onUpdatePrefs(prefs.copy(preserveChaptersByDefault = it)) }
                    )
                }
            }
        }

        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("About MKVDroid", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = CircleShape) {
                        Text(
                            "v1.1",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Text(
                    "Open-source Android Matroska container utility inspired by the desktop MKVToolNix workflow.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "License: MKVDroid app source is licensed under MIT. Media processing is powered by FFmpegKit under LGPL v3.0. No GPL source code from Moritz Bunkus's MKVToolNix is used.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = {
                        try {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/LumpySkate6816/MKVDroid"))
                            context.startActivity(intent)
                        } catch (_: Exception) {
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Open GitHub Repository")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportModalBottomSheet(
    isAppendMode: Boolean,
    sourcesCount: Int,
    selectedTracksCount: Int,
    attachmentsCount: Int,
    chaptersCount: Int,
    tagsCount: Int,
    globalTitle: String,
    onGlobalTitleChange: (String) -> Unit,
    outputFileName: String,
    onOutputFileNameChange: (String) -> Unit,
    outputContainer: OutputContainer,
    onOutputContainerChange: (OutputContainer) -> Unit,
    splitMode: SplitMode,
    onSplitModeChange: (SplitMode) -> Unit,
    splitValue: String,
    onSplitValueChange: (String) -> Unit,
    trimStart: String,
    onTrimStartChange: (String) -> Unit,
    trimEnd: String,
    onTrimEndChange: (String) -> Unit,
    keepChapters: Boolean,
    onKeepChaptersChange: (Boolean) -> Unit,
    keepAttachments: Boolean,
    onKeepAttachmentsChange: (Boolean) -> Unit,
    keepTags: Boolean,
    onKeepTagsChange: (Boolean) -> Unit,
    isProcessing: Boolean,
    onDismiss: () -> Unit,
    onQueueJob: () -> Unit,
    onStartExport: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val canExport = if (isAppendMode) sourcesCount >= 2 else selectedTracksCount > 0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (isAppendMode) "Join Parts into MKV" else "Export Container",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                val summary = if (isAppendMode) {
                    "$sourcesCount source files queued for seamless join"
                } else {
                    "$selectedTracksCount tracks • $attachmentsCount attachments • $chaptersCount chapters • $tagsCount tags"
                }
                Text(
                    text = summary,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }

            if (!isAppendMode) {
                Text("Container Format", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                MkvSegmentedControl(
                    options = OutputContainer.entries.map { it.label },
                    selectedIndex = OutputContainer.entries.indexOf(outputContainer).coerceAtLeast(0),
                    onSelect = { idx -> onOutputContainerChange(OutputContainer.entries[idx]) }
                )
            }

            OutlinedTextField(
                value = outputFileName,
                onValueChange = onOutputFileNameChange,
                label = { Text("Output Filename (.${if (isAppendMode) "mkv" else outputContainer.ext})") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = globalTitle,
                onValueChange = onGlobalTitleChange,
                label = { Text("Container / Segment Title (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (!isAppendMode) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = trimStart,
                        onValueChange = onTrimStartChange,
                        label = { Text("Trim Start (00:01:30)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = trimEnd,
                        onValueChange = onTrimEndChange,
                        label = { Text("Trim End (00:10:00)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text("Splitting", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                MkvSegmentedControl(
                    options = SplitMode.entries.map { it.label },
                    selectedIndex = SplitMode.entries.indexOf(splitMode).coerceAtLeast(0),
                    onSelect = { idx -> onSplitModeChange(SplitMode.entries[idx]) }
                )

                if (splitMode != SplitMode.NONE) {
                    OutlinedTextField(
                        value = splitValue,
                        onValueChange = onSplitValueChange,
                        label = {
                            Text(
                                if (splitMode == SplitMode.DURATION) "Duration in seconds (e.g. 600)"
                                else "Timestamps CSV (e.g. 00:10:00,00:25:00)"
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Include chapters", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = keepChapters, onCheckedChange = onKeepChaptersChange)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Include attachments (fonts/cover)", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = keepAttachments, onCheckedChange = onKeepAttachmentsChange)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Include global tags", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = keepTags, onCheckedChange = onKeepTagsChange)
                }
            }

            if (!canExport) {
                Text(
                    text = if (isAppendMode) "Add at least 2 source files to join parts." else "Select at least 1 track in Streams to export.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = onQueueJob,
                    enabled = !isProcessing && canExport,
                    modifier = Modifier.weight(1f).height(50.dp)
                ) {
                    Text("Add to Queue")
                }
                Button(
                    onClick = onStartExport,
                    enabled = !isProcessing && canExport,
                    modifier = Modifier.weight(1.3f).height(50.dp)
                ) {
                    Text(
                        text = when {
                            isProcessing -> "Processing..."
                            isAppendMode -> "Join $sourcesCount Parts"
                            else -> "Export ${outputContainer.ext.uppercase()}"
                        },
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun BatchRuleDialog(
    initialRule: BatchRuleConfig,
    onDismiss: () -> Unit,
    onPickBatchFiles: (BatchRuleConfig) -> Unit
) {
    var langCsv by remember { mutableStateOf(initialRule.keepLanguagesCsv) }
    var stripSubs by remember { mutableStateOf(initialRule.stripSubtitles) }
    var suffix by remember { mutableStateOf(initialRule.outputSuffix) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Batch Episode Mux Rules") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Pick multiple episode files and automatically filter audio/subtitle languages into queued MKV jobs.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = langCsv,
                    onValueChange = { langCsv = it },
                    label = { Text("Keep languages (CSV, blank = all)") },
                    placeholder = { Text("e.g. eng, jpn, hun") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = suffix,
                    onValueChange = { suffix = it },
                    label = { Text("Output Suffix") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Strip all subtitle tracks", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = stripSubs, onCheckedChange = { stripSubs = it })
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onPickBatchFiles(BatchRuleConfig(langCsv, stripSubs, suffix.ifBlank { "_batch" }))
            }) {
                Text("Select Files")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackEditDialog(
    track: MediaTrack,
    isHeaderEditOnly: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (MediaTrack) -> Unit
) {
    var editTitle by remember { mutableStateOf(track.title) }
    var editLang by remember { mutableStateOf(track.language) }
    var editDelay by remember { mutableStateOf(track.delayMs.toString()) }
    var editStretch by remember { mutableStateOf(track.stretchFactor) }
    var editAspect by remember { mutableStateOf(track.aspectRatio) }
    var editRotation by remember { mutableStateOf(track.rotation) }
    var editDefault by remember { mutableStateOf(track.isDefault) }
    var editForced by remember { mutableStateOf(track.isForced) }
    var editHI by remember { mutableStateOf(track.isHearingImpaired) }
    var editVI by remember { mutableStateOf(track.isVisualImpaired) }
    var editComm by remember { mutableStateOf(track.isCommentary) }
    var editOrig by remember { mutableStateOf(track.isOriginal) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${if (isHeaderEditOnly) "Header:" else "Edit"} ${track.type.uppercase()} #${track.streamIndex}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = editTitle,
                    onValueChange = { editTitle = it },
                    label = { Text("Track Name (e.g. English 5.1)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = editLang,
                    onValueChange = { editLang = it },
                    label = { Text("ISO 639-2 Language (eng, hun, jpn)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    QuickIsoLanguages.forEach { code ->
                        FilterChip(
                            selected = editLang.equals(code, ignoreCase = true),
                            onClick = { editLang = code },
                            shape = CircleShape,
                            label = { Text(code, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                if (!isHeaderEditOnly) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = editDelay,
                            onValueChange = { editDelay = it },
                            label = { Text("Delay (ms)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = editStretch,
                            onValueChange = { editStretch = it },
                            label = { Text("Stretch (1.0427)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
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
                    Checkbox(checked = editVI, onCheckedChange = { editVI = it })
                    Text("Visual impaired (Audio Desc)")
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
                onSave(
                    track.copy(
                        title = editTitle,
                        language = editLang.trim().ifBlank { "und" },
                        delayMs = editDelay.trim().toLongOrNull() ?: 0L,
                        stretchFactor = editStretch.trim(),
                        aspectRatio = editAspect,
                        rotation = editRotation,
                        isDefault = editDefault,
                        isForced = editForced,
                        isHearingImpaired = editHI,
                        isVisualImpaired = editVI,
                        isCommentary = editComm,
                        isOriginal = editOrig
                    )
                )
            }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ChapterEditDialog(
    chapter: ChapterItem,
    onDismiss: () -> Unit,
    onSave: (ChapterItem) -> Unit
) {
    var chTitle by remember { mutableStateOf(chapter.title) }
    var chStart by remember { mutableStateOf(MkvEngine.formatTimestamp(chapter.startMs)) }
    var chEnd by remember { mutableStateOf(MkvEngine.formatTimestamp(chapter.endMs)) }

    AlertDialog(
        onDismissRequest = onDismiss,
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
                val sMs = MkvEngine.parseTimestampToMs(chStart) ?: chapter.startMs
                val eMs = MkvEngine.parseTimestampToMs(chEnd) ?: chapter.endMs
                onSave(chapter.copy(title = chTitle, startMs = sMs, endMs = eMs))
            }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
