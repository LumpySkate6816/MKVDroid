package com.lumpyskate.mkvdroid

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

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

    val Search: ImageVector by lazy {
        ImageVector.Builder("Search", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(11f, 4f)
                arcTo(7f, 7f, 0f, false, true, 11f, 18f)
                arcTo(7f, 7f, 0f, false, true, 11f, 4f)
                moveTo(16.2f, 16.2f)
                lineTo(20.5f, 20.5f)
            }
        }.build()
    }

    val Share: ImageVector by lazy {
        ImageVector.Builder("Share", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 14f); lineTo(12f, 4f)
                moveTo(8f, 8f); lineTo(12f, 4f); lineTo(16f, 8f)
                moveTo(5f, 13f); lineTo(5f, 19f); lineTo(19f, 19f); lineTo(19f, 13f)
            }
        }.build()
    }

    val Download: ImageVector by lazy {
        ImageVector.Builder("Download", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 4f); lineTo(12f, 15f)
                moveTo(7.5f, 10.5f); lineTo(12f, 15f); lineTo(16.5f, 10.5f)
                moveTo(5f, 19f); lineTo(19f, 19f)
            }
        }.build()
    }

    val Bookmark: ImageVector by lazy {
        ImageVector.Builder("Bookmark", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6f, 4f); lineTo(18f, 4f); lineTo(18f, 20f); lineTo(12f, 15.5f); lineTo(6f, 20f); close()
            }
        }.build()
    }

    val Refresh: ImageVector by lazy {
        ImageVector.Builder("Refresh", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19f, 12f)
                arcTo(7f, 7f, 0f, true, true, 16.5f, 6.6f)
                moveTo(19f, 4f); lineTo(19f, 8.5f); lineTo(14.5f, 8.5f)
            }
        }.build()
    }

    val Copy: ImageVector by lazy {
        ImageVector.Builder("Copy", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 9f); lineTo(19f, 9f); lineTo(19f, 20f); lineTo(9f, 20f); close()
                moveTo(5f, 15f); lineTo(5f, 4f); lineTo(15f, 4f)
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

val QuickIsoLanguages = listOf("und", "eng", "hun", "jpn", "ger", "spa", "fre", "pol", "ron", "kor")
val QuickTagPresets = listOf("ARTIST", "DIRECTOR", "GENRE", "DATE_RELEASED", "COMMENT", "COPYRIGHT", "ALBUM")

data class StatusLogEntry(
    val id: String = java.util.UUID.randomUUID().toString(),
    val timeLabel: String,
    val message: String
)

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
    val notificationsEnabled: Boolean = true,
    val language: AppLanguage = AppLanguage.SYSTEM
)

object MkvPrefsStore {
    private const val PREF_NAME = "mkvdroid_prefs"
    private const val KEY_THEME = "theme_mode"
    private const val KEY_ACCENT = "accent_option"
    private const val KEY_SUFFIX = "default_suffix"
    private const val KEY_CHAPTERS = "preserve_chapters"
    private const val KEY_NOTIFICATIONS = "notifications_enabled"
    private const val KEY_LANGUAGE = "app_language"

    fun load(context: Context): MkvPreferences {
        val sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val themeName = sp.getString(KEY_THEME, AppThemeMode.DARK.name)
        val accentName = sp.getString(KEY_ACCENT, AccentOption.CYAN.name)
        val theme = AppThemeMode.entries.find { it.name == themeName } ?: AppThemeMode.DARK
        val accent = AccentOption.entries.find { it.name == accentName } ?: AccentOption.CYAN
        val suffix = sp.getString(KEY_SUFFIX, "_muxed") ?: "_muxed"
        val keepCh = sp.getBoolean(KEY_CHAPTERS, true)
        val notifOn = sp.getBoolean(KEY_NOTIFICATIONS, true)
        val lang = AppLanguage.fromCodeOrName(sp.getString(KEY_LANGUAGE, AppLanguage.SYSTEM.code))
        return MkvPreferences(theme, accent, suffix, keepCh, notifOn, lang)
    }

    fun save(context: Context, prefs: MkvPreferences) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_THEME, prefs.themeMode.name)
            .putString(KEY_ACCENT, prefs.accent.name)
            .putString(KEY_SUFFIX, prefs.defaultOutputSuffix)
            .putBoolean(KEY_CHAPTERS, prefs.preserveChaptersByDefault)
            .putBoolean(KEY_NOTIFICATIONS, prefs.notificationsEnabled)
            .putString(KEY_LANGUAGE, prefs.language.code)
            .apply()
    }
}

@Composable
fun MkvDroidTheme(
    themeMode: AppThemeMode,
    accent: AccentOption,
    language: AppLanguage = AppLanguage.SYSTEM,
    content: @Composable () -> Unit
) {
    val resolvedStrings = remember(language) { MkvI18n.forLanguage(language) }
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

    CompositionLocalProvider(LocalMkvStrings provides resolvedStrings) {
        MaterialTheme(colorScheme = colorScheme, content = content)
    }
}

@Composable
fun MkvSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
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
                val pillColor by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                    animationSpec = tween(180),
                    label = "segColor"
                )
                val labelColor by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(180),
                    label = "segLabelColor"
                )
                Surface(
                    shape = CircleShape,
                    color = pillColor,
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .clickable {
                            if (!selected) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelect(idx)
                            }
                        }
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = labelColor,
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
    templatesCount: Int,
    isAppendMode: Boolean,
    isProcessing: Boolean,
    isLandscapeWide: Boolean = false,
    onToggleAppendMode: (Boolean) -> Unit,
    onAddFiles: () -> Unit,
    onAddAttachments: () -> Unit,
    onOpenTemplates: () -> Unit,
    onRemoveSource: (SourceFile) -> Unit,
    onMoveSource: (Int, Int) -> Unit,
    onSelectAllTracks: (Boolean) -> Unit,
    onToggleTrack: (MediaTrack, Boolean) -> Unit,
    onEditTrack: (MediaTrack) -> Unit,
    onMoveTrack: (Int, Int) -> Unit,
    onExtractTrack: (MediaTrack) -> Unit,
    onRemoveTrack: (MediaTrack) -> Unit,
    onRemoveAttachment: (AttachmentItem) -> Unit
) {
    val s = LocalMkvStrings.current
    Column(modifier = Modifier.fillMaxSize()) {
        if (isLandscapeWide && section == MuxerSection.STREAMS) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MkvSegmentedControl(
                    options = listOf(
                        "${s.segStreams} (${tracks.count { it.selected }})",
                        "${s.segAttachments} (${attachments.size})"
                    ),
                    selectedIndex = 0,
                    onSelect = { idx ->
                        onSelectSection(if (idx == 0) MuxerSection.STREAMS else MuxerSection.ATTACHMENTS)
                    },
                    modifier = Modifier.weight(1f)
                )
                MkvSegmentedControl(
                    options = listOf(s.segStreams, s.joinPartsMode),
                    selectedIndex = if (isAppendMode) 1 else 0,
                    onSelect = { idx -> onToggleAppendMode(idx == 1) },
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMedium))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MkvSegmentedControl(
                    options = listOf(
                        "${s.segStreams} (${tracks.count { it.selected }})",
                        "${s.segAttachments} (${attachments.size})"
                    ),
                    selectedIndex = if (section == MuxerSection.STREAMS) 0 else 1,
                    onSelect = { idx ->
                        onSelectSection(if (idx == 0) MuxerSection.STREAMS else MuxerSection.ATTACHMENTS)
                    }
                )

                AnimatedVisibility(
                    visible = section == MuxerSection.STREAMS,
                    enter = fadeIn(tween(180)),
                    exit = fadeOut(tween(140))
                ) {
                    MkvSegmentedControl(
                        options = listOf(s.segStreams, s.joinPartsMode),
                        selectedIndex = if (isAppendMode) 1 else 0,
                        onSelect = { idx -> onToggleAppendMode(idx == 1) }
                    )
                }
            }
        }

        AnimatedContent(
            targetState = section,
            transitionSpec = {
                val forward = targetState.ordinal >= initialState.ordinal
                (slideInHorizontally(tween(200)) { if (forward) it / 6 else -it / 6 } + fadeIn(tween(180))) togetherWith
                    (slideOutHorizontally(tween(160)) { if (forward) -it / 6 else it / 6 } + fadeOut(tween(140)))
            },
            label = "muxerSection"
        ) { activeSection ->
            when (activeSection) {
                MuxerSection.STREAMS -> StreamsSubScreen(
                    sources = sources,
                    tracks = tracks,
                    templatesCount = templatesCount,
                    isAppendMode = isAppendMode,
                    isProcessing = isProcessing,
                    isLandscapeWide = isLandscapeWide,
                    onAddFiles = onAddFiles,
                    onOpenTemplates = onOpenTemplates,
                    onRemoveSource = onRemoveSource,
                    onMoveSource = onMoveSource,
                    onSelectAllTracks = onSelectAllTracks,
                    onToggleTrack = onToggleTrack,
                    onEditTrack = onEditTrack,
                    onMoveTrack = onMoveTrack,
                    onExtractTrack = onExtractTrack,
                    onRemoveTrack = onRemoveTrack
                )
                MuxerSection.ATTACHMENTS -> AttachmentsSubScreen(
                    attachments = attachments,
                    isLandscapeWide = isLandscapeWide,
                    onAddAttachments = onAddAttachments,
                    onRemoveAttachment = onRemoveAttachment
                )
            }
        }
    }
}

@Composable
private fun MuxerSummaryStrip(
    sources: List<SourceFile>,
    tracks: List<MediaTrack>,
    isAppendMode: Boolean
) {
    val s = LocalMkvStrings.current
    val totalDurSec = remember(sources, isAppendMode) {
        if (isAppendMode) sources.sumOf { it.durationSec }
        else sources.maxOfOrNull { it.durationSec } ?: 0.0
    }
    val selectedBitrate = remember(sources, tracks) {
        val trkBps = tracks.filter { it.selected && it.bitrateBps > 0L }.sumOf { it.bitrateBps }
        if (trkBps > 0L) trkBps else sources.sumOf { it.overallBitrateBps }
    }
    val totalSize = remember(sources) { sources.sumOf { it.sizeBytes } }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isAppendMode) "${sources.size} ${s.partsWord}" else "${tracks.count { it.selected }}/${tracks.size} ${s.tracksWord}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (totalDurSec > 0.0) {
                    Text(
                        text = MkvEngine.formatDurationShort((totalDurSec * 1000.0).toLong()),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (selectedBitrate > 0L) {
                    Text(
                        text = MkvEngine.formatBitrate(selectedBitrate),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (totalSize > 0L) {
                    Text(
                        text = MkvEngine.formatBytes(totalSize),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StreamsSubScreen(
    sources: List<SourceFile>,
    tracks: List<MediaTrack>,
    templatesCount: Int,
    isAppendMode: Boolean,
    isProcessing: Boolean,
    isLandscapeWide: Boolean = false,
    onAddFiles: () -> Unit,
    onOpenTemplates: () -> Unit,
    onRemoveSource: (SourceFile) -> Unit,
    onMoveSource: (Int, Int) -> Unit,
    onSelectAllTracks: (Boolean) -> Unit,
    onToggleTrack: (MediaTrack, Boolean) -> Unit,
    onEditTrack: (MediaTrack) -> Unit,
    onMoveTrack: (Int, Int) -> Unit,
    onExtractTrack: (MediaTrack) -> Unit,
    onRemoveTrack: (MediaTrack) -> Unit
) {
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val s = LocalMkvStrings.current
    val spacingPx = with(density) { 8.dp.toPx() }
    val swipeThresholdPx = with(density) { 84.dp.toPx() }

    var draggedSourceId by remember { mutableStateOf<String?>(null) }
    var sourceDragDeltaY by remember { mutableFloatStateOf(0f) }

    var draggedTrackId by remember { mutableStateOf<String?>(null) }
    var trackDragDeltaY by remember { mutableFloatStateOf(0f) }

    var trackSearchQuery by remember { mutableStateOf("") }
    var trackTypeFilter by remember { mutableStateOf("all") }

    val currentSources by rememberUpdatedState(sources)
    val currentTracks by rememberUpdatedState(tracks)

    val isFiltered = trackSearchQuery.isNotBlank() || trackTypeFilter != "all"
    val filteredTracks = remember(tracks, trackSearchQuery, trackTypeFilter) {
        val q = trackSearchQuery.trim().lowercase()
        tracks.filter { track ->
            val typeOk = trackTypeFilter == "all" || track.type.equals(trackTypeFilter, ignoreCase = true)
            val queryOk = q.isEmpty() ||
                track.title.lowercase().contains(q) ||
                track.language.lowercase().contains(q) ||
                track.codec.lowercase().contains(q) ||
                track.sourceName.lowercase().contains(q) ||
                track.type.lowercase().contains(q)
            typeOk && queryOk
        }
    }

    if (sources.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            ElevatedCard(modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(s.noFilesTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        s.noFilesBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(onClick = onAddFiles) {
                        Icon(MkvIcons.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.addFiles)
                    }
                }
            }
        }
        return
    }

    if (isLandscapeWide) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(0.42f)
                    .fillMaxHeight(),
                contentPadding = PaddingValues(top = 4.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    MuxerSummaryStrip(sources = sources, tracks = tracks, isAppendMode = isAppendMode)
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${s.sourceFilesTitle} (${sources.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(
                            s.longPressReorder,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                itemsIndexed(sources, key = { _, item -> "lsrc_${item.id}" }) { index, src ->
                    val badgeColor = colorForSource(src.colorIndex)
                    val isBeingDragged = draggedSourceId == src.id
                    var itemHeightPx by remember { mutableFloatStateOf(with(density) { 46.dp.toPx() }) }
                    val elevation by animateDpAsState(
                        targetValue = if (isBeingDragged) 8.dp else 1.dp,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "lsrcElev"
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
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        draggedSourceId = src.id
                                        sourceDragDeltaY = 0f
                                    },
                                    onDragEnd = { draggedSourceId = null; sourceDragDeltaY = 0f },
                                    onDragCancel = { draggedSourceId = null; sourceDragDeltaY = 0f },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        val curIdx = currentSources.indexOfFirst { it.id == src.id }
                                        if (curIdx < 0) return@detectDragGesturesAfterLongPress
                                        val pitchPx = (itemHeightPx + spacingPx).coerceAtLeast(1f)
                                        val minAllowed = if (curIdx == 0) 0f else -pitchPx * 1.15f
                                        val maxAllowed = if (curIdx == currentSources.lastIndex) 0f else pitchPx * 1.15f
                                        sourceDragDeltaY = (sourceDragDeltaY + dragAmount.y).coerceIn(minAllowed, maxAllowed)
                                        if (sourceDragDeltaY >= pitchPx * 0.65f && curIdx < currentSources.lastIndex) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onMoveSource(curIdx, curIdx + 1)
                                            sourceDragDeltaY -= pitchPx
                                        } else if (sourceDragDeltaY <= -pitchPx * 0.65f && curIdx > 0) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onMoveSource(curIdx, curIdx - 1)
                                            sourceDragDeltaY += pitchPx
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
                            Text("⋮⋮", style = MaterialTheme.typography.titleMedium, color = badgeColor, modifier = Modifier.padding(end = 8.dp))
                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(badgeColor))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("#${index + 1}  ${src.name}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                val meta = listOfNotNull(
                                    if (src.sizeBytes > 0L) MkvEngine.formatBytes(src.sizeBytes) else null,
                                    if (src.durationSec > 0.0) MkvEngine.formatDurationShort((src.durationSec * 1000.0).toLong()) else null
                                ).joinToString(" · ")
                                if (meta.isNotBlank()) {
                                    Text(meta, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            IconButton(onClick = { onRemoveSource(src) }, modifier = Modifier.size(28.dp)) {
                                Icon(MkvIcons.Close, contentDescription = s.swipeRemove, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(0.58f)
                    .fillMaxHeight(),
                contentPadding = PaddingValues(top = 4.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!isAppendMode) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${s.tracksTitle} (${tracks.count { it.selected }}/${tracks.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                                    TextButton(
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onOpenTemplates()
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp),
                                        modifier = Modifier.height(30.dp)
                                    ) {
                                        Icon(MkvIcons.Bookmark, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("${s.templates} ($templatesCount)", style = MaterialTheme.typography.labelSmall)
                                    }
                                    if (tracks.isNotEmpty()) {
                                        TextButton(onClick = { onSelectAllTracks(true) }, contentPadding = PaddingValues(horizontal = 8.dp), modifier = Modifier.height(30.dp)) {
                                            Text(s.all, style = MaterialTheme.typography.labelSmall)
                                        }
                                        TextButton(onClick = { onSelectAllTracks(false) }, contentPadding = PaddingValues(horizontal = 8.dp), modifier = Modifier.height(30.dp)) {
                                            Text(s.none, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                            if (tracks.isNotEmpty()) {
                                OutlinedTextField(
                                    value = trackSearchQuery,
                                    onValueChange = { trackSearchQuery = it },
                                    placeholder = { Text(s.searchTracksPlaceholder, style = MaterialTheme.typography.bodySmall) },
                                    leadingIcon = { Icon(MkvIcons.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                    trailingIcon = {
                                        if (trackSearchQuery.isNotEmpty()) {
                                            IconButton(onClick = { trackSearchQuery = "" }, modifier = Modifier.size(32.dp)) {
                                                Icon(MkvIcons.Close, contentDescription = s.clear, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf("all" to s.all, "video" to s.video, "audio" to s.audio, "subtitle" to s.subtitles).forEach { (key, label) ->
                                        FilterChip(
                                            selected = trackTypeFilter == key,
                                            onClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                trackTypeFilter = key
                                            },
                                            shape = CircleShape,
                                            label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (filteredTracks.isEmpty() && tracks.isNotEmpty()) {
                        item {
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(s.noMatchingTracks, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                    TextButton(onClick = { trackSearchQuery = ""; trackTypeFilter = "all" }) { Text(s.clearSearchFilters) }
                                }
                            }
                        }
                    }
                    itemsIndexed(filteredTracks, key = { _, item -> "ltrk_${item.id}" }) { _, track ->
                        val srcColor = colorForSource(track.sourceColorIndex)
                        val titleSuffix = if (track.title.isNotBlank()) " · ${track.title}" else ""
                        val extraSuffix = if (track.details.isNotBlank()) " (${track.details})" else ""
                        val headerLabel = "${track.type.uppercase()} · ${track.codec}$extraSuffix [${track.language}]$titleSuffix"
                        val canExtract = track.type in listOf("audio", "subtitle")
                        Card(
                            border = BorderStroke(1.5.dp, srcColor.copy(alpha = 0.75f)),
                            modifier = Modifier.fillMaxWidth().clickable { onEditTrack(track) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp).fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = track.selected, onCheckedChange = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onToggleTrack(track, it)
                                })
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(headerLabel, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text("${track.sourceName} (#${track.streamIndex})", color = srcColor, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                if (canExtract) {
                                    IconButton(onClick = { onExtractTrack(track) }, enabled = !isProcessing, modifier = Modifier.size(34.dp)) {
                                        Icon(MkvIcons.Download, contentDescription = s.extract, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    }
                                }
                                IconButton(onClick = { onRemoveTrack(track) }, enabled = !isProcessing, modifier = Modifier.size(34.dp)) {
                                    Icon(MkvIcons.Delete, contentDescription = s.swipeRemove, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                } else {
                    item {
                        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(s.joinPartsActiveTitle, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(s.joinPartsActiveBody, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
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
            MuxerSummaryStrip(sources = sources, tracks = tracks, isAppendMode = isAppendMode)
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${s.sourceFilesTitle} (${sources.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    s.longPressReorder,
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
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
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
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onMoveSource(curIdx, curIdx + 1)
                                    sourceDragDeltaY -= pitchPx
                                    if (curIdx + 1 == currentSources.lastIndex) {
                                        sourceDragDeltaY = sourceDragDeltaY.coerceAtMost(0f)
                                    }
                                } else if (sourceDragDeltaY <= -pitchPx * 0.65f && curIdx > 0) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "#${index + 1}  ${src.name}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val meta = listOfNotNull(
                            if (src.sizeBytes > 0L) MkvEngine.formatBytes(src.sizeBytes) else null,
                            if (src.durationSec > 0.0) MkvEngine.formatDurationShort((src.durationSec * 1000.0).toLong()) else null
                        ).joinToString(" · ")
                        if (meta.isNotBlank()) {
                            Text(
                                text = meta,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(
                        onClick = { onRemoveSource(src) },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            MkvIcons.Close,
                            contentDescription = s.swipeRemove,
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
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${s.tracksTitle} (${tracks.count { it.selected }}/${tracks.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onOpenTemplates()
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Icon(MkvIcons.Bookmark, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("${s.templates} ($templatesCount)", style = MaterialTheme.typography.labelSmall)
                            }
                            if (tracks.isNotEmpty()) {
                                TextButton(
                                    onClick = { onSelectAllTracks(true) },
                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                    modifier = Modifier.height(30.dp)
                                ) { Text(s.all, style = MaterialTheme.typography.labelSmall) }
                                TextButton(
                                    onClick = { onSelectAllTracks(false) },
                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                    modifier = Modifier.height(30.dp)
                                ) { Text(s.none, style = MaterialTheme.typography.labelSmall) }
                            }
                        }
                    }

                    if (tracks.isNotEmpty()) {
                        OutlinedTextField(
                            value = trackSearchQuery,
                            onValueChange = { trackSearchQuery = it },
                            placeholder = { Text(s.searchTracksPlaceholder, style = MaterialTheme.typography.bodySmall) },
                            leadingIcon = { Icon(MkvIcons.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            trailingIcon = {
                                if (trackSearchQuery.isNotEmpty()) {
                                    IconButton(onClick = { trackSearchQuery = "" }, modifier = Modifier.size(32.dp)) {
                                        Icon(MkvIcons.Close, contentDescription = s.clear, modifier = Modifier.size(16.dp))
                                    }
                                }
                            },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("all" to s.all, "video" to s.video, "audio" to s.audio, "subtitle" to s.subtitles).forEach { (key, label) ->
                                FilterChip(
                                    selected = trackTypeFilter == key,
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        trackTypeFilter = key
                                    },
                                    shape = CircleShape,
                                    label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                        Text(
                            text = if (isFiltered) {
                                "${filteredTracks.size} / ${tracks.size} · → ${s.swipeExtract} · ← ${s.swipeRemove}"
                            } else {
                                "${s.longPressReorder} · → ${s.swipeExtract} · ← ${s.swipeRemove}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (filteredTracks.isEmpty() && tracks.isNotEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(s.noMatchingTracks, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                            TextButton(onClick = {
                                trackSearchQuery = ""
                                trackTypeFilter = "all"
                            }) {
                                Text(s.clearSearchFilters)
                            }
                        }
                    }
                }
            }

            itemsIndexed(filteredTracks, key = { _, item -> "trk_${item.id}" }) { _, track ->
                val srcColor = colorForSource(track.sourceColorIndex)
                val titleSuffix = if (track.title.isNotBlank()) " · ${track.title}" else ""
                val extraSuffix = if (track.details.isNotBlank()) " (${track.details})" else ""
                val headerLabel = "${track.type.uppercase()} · ${track.codec}$extraSuffix [${track.language}]$titleSuffix"
                val isTrackDragged = draggedTrackId == track.id
                var trackHeightPx by remember { mutableFloatStateOf(with(density) { 68.dp.toPx() }) }

                var rawSwipeX by remember(track.id) { mutableFloatStateOf(0f) }
                var snappedThreshold by remember(track.id) { mutableStateOf(false) }
                val swipeOffsetX by animateFloatAsState(
                    targetValue = rawSwipeX,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "swipeX"
                )
                val canExtract = track.type in listOf("audio", "subtitle")
                val swipeBgAlpha = (abs(swipeOffsetX) / swipeThresholdPx).coerceIn(0f, 1f)
                val isRightSwipe = swipeOffsetX > 0f
                val trackElevation by animateDpAsState(
                    targetValue = if (isTrackDragged) 8.dp else 0.dp,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "trkElev"
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .zIndex(if (isTrackDragged) 10f else 0f)
                        .graphicsLayer {
                            translationY = if (isTrackDragged) trackDragDeltaY else 0f
                            scaleX = if (isTrackDragged) 1.02f else 1f
                            scaleY = if (isTrackDragged) 1.02f else 1f
                        }
                        .clip(MaterialTheme.shapes.medium)
                ) {
                    if (abs(swipeOffsetX) > 6f) {
                        val actionColor = if (isRightSwipe && canExtract) {
                            Color(0xFF14B8A6)
                        } else {
                            MaterialTheme.colorScheme.error
                        }
                        Row(
                            modifier = Modifier
                                .matchParentSize()
                                .background(actionColor.copy(alpha = 0.2f + swipeBgAlpha * 0.5f))
                                .padding(horizontal = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = if (isRightSwipe) Arrangement.Start else Arrangement.End
                        ) {
                            if (isRightSwipe && canExtract) {
                                Icon(MkvIcons.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(s.swipeExtract, color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            } else if (!isRightSwipe) {
                                Text(s.swipeRemove, color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(MkvIcons.Delete, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    Card(
                        border = BorderStroke(
                            if (isTrackDragged) 2.5.dp else 1.5.dp,
                            srcColor.copy(alpha = if (isTrackDragged) 1f else 0.75f)
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = trackElevation),
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer { translationX = swipeOffsetX }
                            .onSizeChanged { if (it.height > 0) trackHeightPx = it.height.toFloat() }
                            .pointerInput(track.id, canExtract, isProcessing) {
                                detectHorizontalDragGestures(
                                    onDragEnd = {
                                        val finalOffset = rawSwipeX
                                        rawSwipeX = 0f
                                        snappedThreshold = false
                                        if (finalOffset >= swipeThresholdPx && canExtract && !isProcessing) {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onExtractTrack(track)
                                        } else if (finalOffset <= -swipeThresholdPx && !isProcessing) {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onRemoveTrack(track)
                                        }
                                    },
                                    onDragCancel = {
                                        rawSwipeX = 0f
                                        snappedThreshold = false
                                    },
                                    onHorizontalDrag = { change, dragAmount ->
                                        if (draggedTrackId != null) return@detectHorizontalDragGestures
                                        val maxRight = if (canExtract && !isProcessing) swipeThresholdPx * 1.35f else 0f
                                        val maxLeft = if (!isProcessing) -swipeThresholdPx * 1.35f else 0f
                                        val next = (rawSwipeX + dragAmount).coerceIn(maxLeft, maxRight)
                                        if (next != rawSwipeX) {
                                            change.consume()
                                            rawSwipeX = next
                                            val crossed = abs(next) >= swipeThresholdPx
                                            if (crossed && !snappedThreshold) {
                                                snappedThreshold = true
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            } else if (!crossed && snappedThreshold) {
                                                snappedThreshold = false
                                            }
                                        }
                                    }
                                )
                            }
                            .pointerInput(track.id, isFiltered) {
                                if (isFiltered) return@pointerInput
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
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
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onMoveTrack(cur, cur + 1)
                                            trackDragDeltaY -= pitchPx
                                            if (cur + 1 == currentTracks.lastIndex) {
                                                trackDragDeltaY = trackDragDeltaY.coerceAtMost(0f)
                                            }
                                        } else if (trackDragDeltaY <= -pitchPx * 0.65f && cur > 0) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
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
                                color = srcColor.copy(alpha = if (isFiltered) 0.3f else 1f),
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            Checkbox(
                                checked = track.selected,
                                onCheckedChange = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onToggleTrack(track, it)
                                }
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
                                        text = badges.joinToString(" · "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            if (canExtract) {
                                IconButton(
                                    onClick = { onExtractTrack(track) },
                                    enabled = !isProcessing,
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        MkvIcons.Download,
                                        contentDescription = s.extract,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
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
                        Text(s.joinPartsActiveTitle, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(
                            s.joinPartsActiveBody,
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
    isLandscapeWide: Boolean = false,
    onAddAttachments: () -> Unit,
    onRemoveAttachment: (AttachmentItem) -> Unit
) {
    val s = LocalMkvStrings.current
    if (attachments.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            ElevatedCard(modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(s.noAttachments, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        s.noAttachmentsBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(onClick = onAddAttachments) {
                        Icon(MkvIcons.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.addAttachment)
                    }
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = if (isLandscapeWide) 104.dp else 152.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (isLandscapeWide) {
            itemsIndexed(attachments.chunked(2), key = { idx, pair -> "att_row_${idx}_${pair.first().id}" }) { _, pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pair.forEach { att ->
                        Card(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.padding(14.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(att.name, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("MIME: ${att.mimeType}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { onRemoveAttachment(att) }) {
                                    Icon(MkvIcons.Delete, contentDescription = s.swipeRemove, tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        } else {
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
                                contentDescription = s.swipeRemove,
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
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
    isLandscapeWide: Boolean = false,
    onQueueCurrentWorkspace: () -> Unit,
    onOpenBatchWizard: () -> Unit,
    onRunQueue: () -> Unit,
    onCancelRunningJob: () -> Unit,
    onRetryJob: (MuxJob) -> Unit,
    onDuplicateJob: (MuxJob) -> Unit = {},
    onRemoveJob: (MuxJob) -> Unit,
    onShareHistoryEntry: (JobHistoryEntry) -> Unit,
    canDuplicateHistoryEntry: (JobHistoryEntry) -> Boolean = { false },
    onDuplicateHistoryEntry: (JobHistoryEntry) -> Unit = {},
    onRemoveHistoryEntry: (JobHistoryEntry) -> Unit,
    onClearHistory: () -> Unit
) {
    val s = LocalMkvStrings.current
    if (isLandscapeWide) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                CurrentJobsSubScreen(
                    jobs = jobs,
                    canQueueCurrent = canQueueCurrent,
                    isProcessing = isProcessing,
                    onQueueCurrent = onQueueCurrentWorkspace,
                    onOpenBatchWizard = onOpenBatchWizard,
                    onRunQueue = onRunQueue,
                    onCancelRunningJob = onCancelRunningJob,
                    onRetryJob = onRetryJob,
                    onDuplicateJob = onDuplicateJob,
                    onRemoveJob = onRemoveJob
                )
            }
            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                HistorySubScreen(
                    history = history,
                    onShareEntry = onShareHistoryEntry,
                    canDuplicateEntry = canDuplicateHistoryEntry,
                    onDuplicateEntry = onDuplicateHistoryEntry,
                    onRemoveEntry = onRemoveHistoryEntry,
                    onClearHistory = onClearHistory
                )
            }
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            MkvSegmentedControl(
                options = listOf(
                    "${s.segCurrent} (${jobs.size})",
                    "${s.segHistory} (${history.size})"
                ),
                selectedIndex = if (section == JobsSection.CURRENT) 0 else 1,
                onSelect = { idx ->
                    onSelectSection(if (idx == 0) JobsSection.CURRENT else JobsSection.HISTORY)
                }
            )
        }

        AnimatedContent(
            targetState = section,
            transitionSpec = {
                val forward = targetState.ordinal >= initialState.ordinal
                (slideInHorizontally(tween(200)) { if (forward) it / 6 else -it / 6 } + fadeIn(tween(180))) togetherWith
                    (slideOutHorizontally(tween(160)) { if (forward) -it / 6 else it / 6 } + fadeOut(tween(140)))
            },
            label = "jobsSection"
        ) { activeSection ->
            when (activeSection) {
                JobsSection.CURRENT -> CurrentJobsSubScreen(
                    jobs = jobs,
                    canQueueCurrent = canQueueCurrent,
                    isProcessing = isProcessing,
                    onQueueCurrent = onQueueCurrentWorkspace,
                    onOpenBatchWizard = onOpenBatchWizard,
                    onRunQueue = onRunQueue,
                    onCancelRunningJob = onCancelRunningJob,
                    onRetryJob = onRetryJob,
                    onDuplicateJob = onDuplicateJob,
                    onRemoveJob = onRemoveJob
                )
                JobsSection.HISTORY -> HistorySubScreen(
                    history = history,
                    onShareEntry = onShareHistoryEntry,
                    canDuplicateEntry = canDuplicateHistoryEntry,
                    onDuplicateEntry = onDuplicateHistoryEntry,
                    onRemoveEntry = onRemoveHistoryEntry,
                    onClearHistory = onClearHistory
                )
            }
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
    onCancelRunningJob: () -> Unit,
    onRetryJob: (MuxJob) -> Unit,
    onDuplicateJob: (MuxJob) -> Unit,
    onRemoveJob: (MuxJob) -> Unit
) {
    val s = LocalMkvStrings.current
    val pendingCount = jobs.count {
        it.status == JobStatus.PENDING || it.status == JobStatus.FAILED || it.status == JobStatus.CANCELLED
    }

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
                        Text(s.jobsHeaderTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                    Text(
                        s.jobsHeaderDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = onQueueCurrent,
                            enabled = canQueueCurrent && !isProcessing,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(s.queueCurrent, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Button(
                            onClick = onOpenBatchWizard,
                            enabled = !isProcessing,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(s.batchEpisodes, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    if (pendingCount > 0 || isProcessing) {
                        Button(
                            onClick = onRunQueue,
                            enabled = pendingCount > 0 && !isProcessing,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (isProcessing) s.queueRunning else "${s.runQueue} ($pendingCount)")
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
                        Text(s.noActiveJobs, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(
                            s.noJobsBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            itemsIndexed(jobs, key = { _, j -> j.id }) { idx, job ->
                val isRunning = job.status == JobStatus.RUNNING
                val canRetry = (job.status == JobStatus.FAILED || job.status == JobStatus.CANCELLED) && !isProcessing
                val statusColor = when (job.status) {
                    JobStatus.PENDING -> MaterialTheme.colorScheme.onSurfaceVariant
                    JobStatus.RUNNING -> MaterialTheme.colorScheme.primary
                    JobStatus.DONE -> Color(0xFF34D399)
                    JobStatus.CANCELLED -> Color(0xFFF59E0B)
                    JobStatus.FAILED -> MaterialTheme.colorScheme.error
                }
                val animatedProgress by animateFloatAsState(
                    targetValue = job.progress.coerceIn(0f, 1f),
                    animationSpec = tween(260),
                    label = "jobProgress"
                )
                Card(
                    border = if (isRunning) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMedium))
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
                                        "#${idx + 1} · ${job.title}",
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Surface(color = statusColor.copy(alpha = 0.16f), shape = CircleShape) {
                                        Text(
                                            s.jobStatusLabel(job.status),
                                            color = statusColor,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    "${job.outputFileName} · ${job.outputContainer.label} · ${if (job.isAppendMode) "${job.sources.size} ${s.partsWord}" else "${job.activeTracks.size} ${s.tracksWord}"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (canRetry) {
                                TextButton(onClick = { onRetryJob(job) }) {
                                    Icon(MkvIcons.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(s.retry)
                                }
                            }
                            if (isRunning) {
                                OutlinedButton(
                                    onClick = onCancelRunningJob,
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Text(s.cancel, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                                }
                            } else {
                                IconButton(onClick = { onDuplicateJob(job) }) {
                                    Icon(MkvIcons.Copy, contentDescription = s.duplicate, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onRemoveJob(job) }) {
                                    Icon(MkvIcons.Delete, contentDescription = s.swipeRemove, tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }

                        if (isRunning) {
                            if (job.progress > 0f) {
                                LinearProgressIndicator(
                                    progress = { animatedProgress },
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
                                    text = if (job.progress > 0f) "${(job.progress * 100f).toInt()}% · ${s.elapsedLabel}: ${MkvEngine.formatDurationShort(job.elapsedMs)}" else s.preparing,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${s.etaLabel}: ${job.etaText.ifBlank { s.calculating }}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        if ((job.status == JobStatus.FAILED || job.status == JobStatus.CANCELLED) && job.resultMessage.isNotBlank()) {
                            Text(
                                job.resultMessage,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (job.status == JobStatus.CANCELLED) Color(0xFFF59E0B) else MaterialTheme.colorScheme.error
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
    onShareEntry: (JobHistoryEntry) -> Unit,
    canDuplicateEntry: (JobHistoryEntry) -> Boolean = { false },
    onDuplicateEntry: (JobHistoryEntry) -> Unit = {},
    onRemoveEntry: (JobHistoryEntry) -> Unit,
    onClearHistory: () -> Unit
) {
    val s = LocalMkvStrings.current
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
                        "${s.pastJobs} (${history.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    TextButton(onClick = onClearHistory) {
                        Text(s.clearHistory)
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
                        Text(s.noHistory, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            s.noHistoryBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            itemsIndexed(history, key = { _, e -> e.id }) { _, entry ->
                val statusColor = when {
                    entry.cancelled -> Color(0xFFF59E0B)
                    entry.succeeded -> Color(0xFF34D399)
                    else -> MaterialTheme.colorScheme.error
                }
                val statusLabel = when {
                    entry.cancelled -> s.jobStatusCancelled
                    entry.succeeded -> s.jobStatusDone
                    else -> s.jobStatusFailed
                }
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
                                        statusLabel,
                                        color = statusColor,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                "${entry.outputFileName} · ${entry.containerLabel}${if (entry.tracksSummary.isNotBlank()) " · ${entry.tracksSummary}" else ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "${dateFormat.format(Date(entry.timestampMs))} · ${s.tookLabel}: ${MkvEngine.formatDurationShort(entry.elapsedMs)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (entry.resultMessage.isNotBlank()) {
                                Text(
                                    entry.resultMessage,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when {
                                        entry.cancelled -> Color(0xFFF59E0B)
                                        entry.succeeded -> MaterialTheme.colorScheme.onSurfaceVariant
                                        else -> MaterialTheme.colorScheme.error
                                    },
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (canDuplicateEntry(entry)) {
                            IconButton(onClick = { onDuplicateEntry(entry) }) {
                                Icon(MkvIcons.Copy, contentDescription = s.duplicate, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            }
                        }
                        if (entry.succeeded && entry.outputUriString.isNotBlank()) {
                            IconButton(onClick = { onShareEntry(entry) }) {
                                Icon(MkvIcons.Share, contentDescription = s.share, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                        IconButton(onClick = { onRemoveEntry(entry) }) {
                            Icon(MkvIcons.Delete, contentDescription = s.swipeRemove, tint = MaterialTheme.colorScheme.error)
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
    isLandscapeWide: Boolean = false,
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
    infoDump: String,
    sources: List<SourceFile> = emptyList(),
    tracks: List<MediaTrack> = emptyList(),
    chapters: List<ChapterItem> = emptyList(),
    tags: List<TagEntry> = emptyList(),
    attachments: List<AttachmentItem> = emptyList(),
    globalTitle: String = ""
) {
    val s = LocalMkvStrings.current
    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            MkvSegmentedControl(
                options = listOf(s.segHeaders, s.segMediaInfo),
                selectedIndex = if (section == ToolsSection.HEADER_EDITOR) 0 else 1,
                onSelect = { idx ->
                    onSelectSection(if (idx == 0) ToolsSection.HEADER_EDITOR else ToolsSection.MEDIA_INFO)
                }
            )
        }

        AnimatedContent(
            targetState = section,
            transitionSpec = {
                fadeIn(tween(180)) togetherWith fadeOut(tween(120))
            },
            label = "tools_section_transition",
            modifier = Modifier.fillMaxSize()
        ) { target ->
            when (target) {
                ToolsSection.HEADER_EDITOR -> HeaderEditorSubScreen(
                    headerSource = headerSource,
                    headerTracks = headerTracks,
                    headerTitle = headerTitle,
                    headerOutputName = headerOutputName,
                    canUseCurrentSource = canUseCurrentSource,
                    isProcessing = isProcessing,
                    isLandscapeWide = isLandscapeWide,
                    onPickFile = onPickHeaderFile,
                    onUseCurrentSource = onLoadCurrentForHeaderEdit,
                    onTitleChange = onHeaderTitleChange,
                    onOutputNameChange = onHeaderOutputNameChange,
                    onEditTrack = onEditHeaderTrack,
                    onApplyEdits = onApplyHeaderEdits
                )
                ToolsSection.MEDIA_INFO -> MediaInfoSubScreen(
                    infoDump = infoDump,
                    sources = sources,
                    tracks = tracks,
                    chapters = chapters,
                    tags = tags,
                    attachments = attachments,
                    globalTitle = globalTitle,
                    isLandscapeWide = isLandscapeWide
                )
            }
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
    isLandscapeWide: Boolean = false,
    onPickFile: () -> Unit,
    onUseCurrentSource: () -> Unit,
    onTitleChange: (String) -> Unit,
    onOutputNameChange: (String) -> Unit,
    onEditTrack: (MediaTrack) -> Unit,
    onApplyEdits: () -> Unit
) {
    if (isLandscapeWide && headerSource != null) {
        val s = LocalMkvStrings.current
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            LazyColumn(
                modifier = Modifier.weight(0.45f).fillMaxHeight(),
                contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(s.headerEditorTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(onClick = onPickFile, enabled = !isProcessing, modifier = Modifier.weight(1f)) { Text(s.openFile) }
                                if (canUseCurrentSource) {
                                    OutlinedButton(onClick = onUseCurrentSource, enabled = !isProcessing, modifier = Modifier.weight(1f)) { Text(s.loadMuxerFirst) }
                                }
                            }
                        }
                    }
                }
                item {
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("${headerSource.name}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            OutlinedTextField(value = headerTitle, onValueChange = onTitleChange, label = { Text(s.segmentTitle) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = headerOutputName, onValueChange = onOutputNameChange, label = { Text(s.outputFilename) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Button(onClick = onApplyEdits, enabled = !isProcessing && headerTracks.isNotEmpty(), modifier = Modifier.fillMaxWidth()) {
                                Text(if (isProcessing) s.savingHeaders else s.saveHeaderEdits)
                            }
                        }
                    }
                }
            }
            LazyColumn(
                modifier = Modifier.weight(0.55f).fillMaxHeight(),
                contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text("${s.segStreams} (${headerTracks.size}) • ${s.tapToEditHeaders}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                }
                itemsIndexed(headerTracks, key = { _, t -> "lhdr_${t.id}" }) { _, track ->
                    Card(modifier = Modifier.fillMaxWidth().clickable { onEditTrack(track) }) {
                        Row(modifier = Modifier.padding(12.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                val tName = if (track.title.isNotBlank()) " • ${track.title}" else ""
                                Text("#${track.streamIndex} ${track.type.uppercase()} • ${track.codec} [${track.language}]$tName", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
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
                                    if (flags.isNotEmpty()) flags.joinToString(" • ") else s.noFlagsSet,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (flags.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(MkvIcons.Edit, contentDescription = s.editTrackHeadersTitle, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
        return
    }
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
                    val s = LocalMkvStrings.current
                    Text(s.headerEditorTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        s.headerEditorDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(onClick = onPickFile, enabled = !isProcessing, modifier = Modifier.weight(1f)) {
                            Text(s.openFile)
                        }
                        if (canUseCurrentSource) {
                            OutlinedButton(onClick = onUseCurrentSource, enabled = !isProcessing, modifier = Modifier.weight(1f)) {
                                Text(s.loadMuxerFirst)
                            }
                        }
                    }
                }
            }
        }

        if (headerSource != null) {
            item {
                val s = LocalMkvStrings.current
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("${headerSource.name}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        OutlinedTextField(
                            value = headerTitle,
                            onValueChange = onTitleChange,
                            label = { Text(s.segmentTitle) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = headerOutputName,
                            onValueChange = onOutputNameChange,
                            label = { Text(s.outputFilename) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = onApplyEdits,
                            enabled = !isProcessing && headerTracks.isNotEmpty(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (isProcessing) s.savingHeaders else s.saveHeaderEdits)
                        }
                    }
                }
            }

            item {
                val s = LocalMkvStrings.current
                Text("${s.segStreams} (${headerTracks.size}) • ${s.tapToEditHeaders}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            }

            itemsIndexed(headerTracks, key = { _, t -> "hdr_${t.id}" }) { _, track ->
                val s = LocalMkvStrings.current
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
                                if (flags.isNotEmpty()) flags.joinToString(" • ") else s.noFlagsSet,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (flags.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(MkvIcons.Edit, contentDescription = s.editTrackHeadersTitle, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

private enum class InspectorCategory(val label: String) {
    ALL("All"),
    VIDEO("Video"),
    AUDIO("Audio"),
    SUBTITLE("Subs"),
    META("Meta")
}

private enum class InspectorSort(val label: String) {
    INDEX("Stream #"),
    TYPE("Type"),
    LANGUAGE("Language"),
    BITRATE("Bitrate")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MediaInfoSubScreen(
    infoDump: String,
    sources: List<SourceFile>,
    tracks: List<MediaTrack>,
    chapters: List<ChapterItem>,
    tags: List<TagEntry>,
    attachments: List<AttachmentItem>,
    globalTitle: String,
    isLandscapeWide: Boolean = false
) {
    val clipboard = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current
    var showRaw by remember { mutableStateOf(false) }
    val s = LocalMkvStrings.current
    var copiedRaw by remember { mutableStateOf(false) }
    var category by remember { mutableStateOf(InspectorCategory.ALL) }
    var sortMode by remember { mutableStateOf(InspectorSort.TYPE) }
    val expandedSources = remember { mutableStateMapOf<String, Boolean>() }

    val videoCount = remember(tracks) { tracks.count { it.type == "video" } }
    val audioCount = remember(tracks) { tracks.count { it.type == "audio" } }
    val subCount = remember(tracks) { tracks.count { it.type == "subtitle" } }
    val metaCount = chapters.size + tags.size + attachments.size
    val totalSizeBytes = remember(sources, attachments) {
        sources.sumOf { it.sizeBytes } + attachments.sumOf { it.sizeBytes }
    }

    LaunchedEffect(copiedRaw) {
        if (copiedRaw) {
            kotlinx.coroutines.delay(1800L)
            copiedRaw = false
        }
    }

    fun typeRank(type: String): Int = when (type) {
        "video" -> 0
        "audio" -> 1
        "subtitle" -> 2
        else -> 3
    }

    fun sortTracks(list: List<MediaTrack>): List<MediaTrack> = when (sortMode) {
        InspectorSort.INDEX -> list.sortedBy { it.streamIndex }
        InspectorSort.TYPE -> list.sortedWith(compareBy({ typeRank(it.type) }, { it.streamIndex }))
        InspectorSort.LANGUAGE -> list.sortedWith(compareBy({ it.language.lowercase(Locale.US) }, { typeRank(it.type) }, { it.streamIndex }))
        InspectorSort.BITRATE -> list.sortedWith(compareByDescending<MediaTrack> { it.bitrateBps }.thenBy { it.streamIndex })
    }

    if (isLandscapeWide && !showRaw && (sources.isNotEmpty() || tracks.isNotEmpty() || metaCount > 0)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(MkvIcons.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text(s.inspectorTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = !showRaw, onClick = { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); showRaw = false }, label = { Text(s.inspectorStructured, style = MaterialTheme.typography.labelSmall) })
                    FilterChip(selected = showRaw, onClick = { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); showRaw = true }, label = { Text(s.inspectorRaw, style = MaterialTheme.typography.labelSmall) })
                }
            }
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.38f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                InspectorStatBox(label = s.inspectorFiles, value = "${sources.size}", modifier = Modifier.weight(1f))
                                InspectorStatBox(label = s.inspectorStreams, value = "${tracks.size}", modifier = Modifier.weight(1f))
                                InspectorStatBox(label = s.inspectorTotalSize, value = if (totalSizeBytes > 0L) MkvEngine.formatBytes(totalSizeBytes) else "—", modifier = Modifier.weight(1.2f))
                            }
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                InspectorBadge("${s.video}: $videoCount", Color(0xFF4FC3F7))
                                InspectorBadge("${s.audio}: $audioCount", Color(0xFF81C784))
                                InspectorBadge("${s.subsShort}: $subCount", Color(0xFFFFB74D))
                                InspectorBadge("${s.segChapters}: ${chapters.size}", MaterialTheme.colorScheme.primary)
                                InspectorBadge("${s.segTags}: ${tags.size}", MaterialTheme.colorScheme.primary)
                                if (attachments.isNotEmpty()) {
                                    InspectorBadge("${s.segAttachments}: ${attachments.size}", MaterialTheme.colorScheme.secondary)
                                }
                            }
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        InspectorCategory.entries.forEach { cat ->
                            val count = when (cat) {
                                InspectorCategory.ALL -> tracks.size + metaCount
                                InspectorCategory.VIDEO -> videoCount
                                InspectorCategory.AUDIO -> audioCount
                                InspectorCategory.SUBTITLE -> subCount
                                InspectorCategory.META -> metaCount
                            }
                            val catLabel = when (cat) {
                                InspectorCategory.ALL -> s.all
                                InspectorCategory.VIDEO -> s.video
                                InspectorCategory.AUDIO -> s.audio
                                InspectorCategory.SUBTITLE -> s.subsShort
                                InspectorCategory.META -> s.meta
                            }
                            FilterChip(selected = category == cat, onClick = { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); category = cat }, label = { Text("$catLabel ($count)", style = MaterialTheme.typography.labelSmall) })
                        }
                    }
                    if (category != InspectorCategory.META) {
                        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(s.sortLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(end = 2.dp))
                            InspectorSort.entries.forEach { mode ->
                                val modeLabel = when (mode) {
                                    InspectorSort.INDEX -> s.sortStreamIndex
                                    InspectorSort.TYPE -> s.sortType
                                    InspectorSort.LANGUAGE -> s.sortLanguage
                                    InspectorSort.BITRATE -> s.sortBitrate
                                }
                                FilterChip(selected = sortMode == mode, onClick = { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); sortMode = mode }, label = { Text(modeLabel, style = MaterialTheme.typography.labelSmall) })
                            }
                        }
                    }
                }
                LazyColumn(
                    modifier = Modifier.weight(0.62f).fillMaxHeight(),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (category != InspectorCategory.META) {
                        itemsIndexed(sources, key = { _, src -> "linsp_${src.id}" }) { sIdx, src ->
                            val sourceTracks = tracks.filter { t ->
                                t.sourceId == src.id && when (category) {
                                    InspectorCategory.ALL -> true
                                    InspectorCategory.VIDEO -> t.type == "video"
                                    InspectorCategory.AUDIO -> t.type == "audio"
                                    InspectorCategory.SUBTITLE -> t.type == "subtitle"
                                    InspectorCategory.META -> false
                                }
                            }
                            if (category != InspectorCategory.ALL && sourceTracks.isEmpty()) return@itemsIndexed
                            val isExpanded = expandedSources[src.id] ?: true
                            val srcColor = colorForSource(src.colorIndex)
                            val sortedTracks = sortTracks(sourceTracks)
                            val effectiveBitrate = when {
                                src.overallBitrateBps > 0L -> src.overallBitrateBps
                                src.durationSec > 0.0 && src.sizeBytes > 0L -> ((src.sizeBytes * 8.0) / src.durationSec).toLong()
                                else -> 0L
                            }
                            val containerBadge = src.formatName.substringBefore(',').ifBlank { src.name.substringAfterLast('.', "file") }.uppercase(Locale.US)
                            ElevatedCard(modifier = Modifier.fillMaxWidth().animateContentSize(tween(220))) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().clickable { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); expandedSources[src.id] = !isExpanded },
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(srcColor))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(src.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text("${sourceTracks.size} ${s.streamsWord} • ${if (isExpanded) s.inspectorTapCollapse else s.inspectorTapExpand}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        InspectorBadge(containerBadge, srcColor)
                                    }
                                    AnimatedVisibility(visible = isExpanded) {
                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Text(s.inspectorContainer, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    InspectorMetaCell(label = s.inspectorFormat, value = src.formatName.ifBlank { "—" }, modifier = Modifier.weight(1f))
                                                    InspectorMetaCell(label = s.inspectorDuration, value = if (src.durationSec > 0.0) MkvEngine.formatTimestamp((src.durationSec * 1000.0).toLong()) else "—", modifier = Modifier.weight(1f))
                                                }
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    InspectorMetaCell(label = s.inspectorFileSize, value = MkvEngine.formatBytes(src.sizeBytes), modifier = Modifier.weight(1f))
                                                    InspectorMetaCell(label = s.inspectorOverallBitrate, value = MkvEngine.formatBitrate(effectiveBitrate), modifier = Modifier.weight(1f))
                                                }
                                                if (sIdx == 0 && globalTitle.isNotBlank()) {
                                                    InspectorMetaCell(label = s.segmentTitle, value = globalTitle, modifier = Modifier.fillMaxWidth())
                                                }
                                            }
                                            if (sortedTracks.isEmpty()) {
                                                Text(s.inspectorNoStreamMatch, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            } else {
                                                sortedTracks.forEach { trk ->
                                                    val accent = when (trk.type) {
                                                        "video" -> Color(0xFF4FC3F7)
                                                        "audio" -> Color(0xFF81C784)
                                                        else -> Color(0xFFFFB74D)
                                                    }
                                                    InspectorStreamRow(track = trk, accent = accent)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if ((category == InspectorCategory.ALL || category == InspectorCategory.META) && metaCount > 0) {
                        item {
                            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(s.inspectorMetaExtras, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    if (chapters.isNotEmpty()) {
                                        Text("${s.segChapters}: ${chapters.size}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                    }
                                    if (tags.isNotEmpty()) {
                                        Text("${s.segTags}: ${tags.size}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                    }
                                    if (attachments.isNotEmpty()) {
                                        Text("${s.segAttachments}: ${attachments.size}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        MkvIcons.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        s.inspectorTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = !showRaw,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showRaw = false
                        },
                        label = { Text(s.inspectorStructured, style = MaterialTheme.typography.labelSmall) }
                    )
                    FilterChip(
                        selected = showRaw,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showRaw = true
                        },
                        label = { Text(s.inspectorRaw, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }

        if (showRaw) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                s.inspectorRawTitle,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            TextButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(infoDump))
                                    copiedRaw = true
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                            ) {
                                Icon(
                                    if (copiedRaw) MkvIcons.Check else MkvIcons.Copy,
                                    contentDescription = s.copy,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(if (copiedRaw) s.copied else s.copy)
                            }
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = infoDump,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                modifier = Modifier
                                    .horizontalScroll(rememberScrollState())
                                    .padding(12.dp)
                            )
                        }
                    }
                }
            }
        } else if (sources.isEmpty() && tracks.isEmpty() && metaCount == 0) {
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            MkvIcons.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(30.dp)
                        )
                        Text(
                            s.inspectorNoMediaTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            s.inspectorNoMediaBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            InspectorStatBox(
                                label = s.inspectorFiles,
                                value = "${sources.size}",
                                modifier = Modifier.weight(1f)
                            )
                            InspectorStatBox(
                                label = s.inspectorStreams,
                                value = "${tracks.size}",
                                modifier = Modifier.weight(1f)
                            )
                            InspectorStatBox(
                                label = s.inspectorTotalSize,
                                value = if (totalSizeBytes > 0L) MkvEngine.formatBytes(totalSizeBytes) else "—",
                                modifier = Modifier.weight(1.2f)
                            )
                        }
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            InspectorBadge("${s.video}: $videoCount", Color(0xFF4FC3F7))
                            InspectorBadge("${s.audio}: $audioCount", Color(0xFF81C784))
                            InspectorBadge("${s.subsShort}: $subCount", Color(0xFFFFB74D))
                            InspectorBadge("${s.segChapters}: ${chapters.size}", MaterialTheme.colorScheme.primary)
                            InspectorBadge("${s.segTags}: ${tags.size}", MaterialTheme.colorScheme.primary)
                            if (attachments.isNotEmpty()) {
                                InspectorBadge("${s.segAttachments}: ${attachments.size}", MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        InspectorCategory.entries.forEach { cat ->
                            val count = when (cat) {
                                InspectorCategory.ALL -> tracks.size + metaCount
                                InspectorCategory.VIDEO -> videoCount
                                InspectorCategory.AUDIO -> audioCount
                                InspectorCategory.SUBTITLE -> subCount
                                InspectorCategory.META -> metaCount
                            }
                            val catLabel = when (cat) {
                                InspectorCategory.ALL -> s.all
                                InspectorCategory.VIDEO -> s.video
                                InspectorCategory.AUDIO -> s.audio
                                InspectorCategory.SUBTITLE -> s.subsShort
                                InspectorCategory.META -> s.meta
                            }
                            FilterChip(
                                selected = category == cat,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    category = cat
                                },
                                label = { Text("$catLabel ($count)", style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    if (category != InspectorCategory.META) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                s.sortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(end = 2.dp)
                            )
                            InspectorSort.entries.forEach { mode ->
                                val modeLabel = when (mode) {
                                    InspectorSort.INDEX -> s.sortStreamIndex
                                    InspectorSort.TYPE -> s.sortType
                                    InspectorSort.LANGUAGE -> s.sortLanguage
                                    InspectorSort.BITRATE -> s.sortBitrate
                                }
                                FilterChip(
                                    selected = sortMode == mode,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        sortMode = mode
                                    },
                                    label = { Text(modeLabel, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
            }

            if (category != InspectorCategory.META) {
                itemsIndexed(sources, key = { _, src -> "insp_${src.id}" }) { sIdx, src ->
                    val sourceTracks = tracks.filter { t ->
                        t.sourceId == src.id && when (category) {
                            InspectorCategory.ALL -> true
                            InspectorCategory.VIDEO -> t.type == "video"
                            InspectorCategory.AUDIO -> t.type == "audio"
                            InspectorCategory.SUBTITLE -> t.type == "subtitle"
                            InspectorCategory.META -> false
                        }
                    }
                    if (category != InspectorCategory.ALL && sourceTracks.isEmpty()) return@itemsIndexed

                    val isExpanded = expandedSources[src.id] ?: true
                    val srcColor = colorForSource(src.colorIndex)
                    val sortedTracks = sortTracks(sourceTracks)
                    val effectiveBitrate = when {
                        src.overallBitrateBps > 0L -> src.overallBitrateBps
                        src.durationSec > 0.0 && src.sizeBytes > 0L -> ((src.sizeBytes * 8.0) / src.durationSec).toLong()
                        else -> 0L
                    }
                    val containerBadge = src.formatName
                        .substringBefore(',')
                        .ifBlank { src.name.substringAfterLast('.', "file") }
                        .uppercase(Locale.US)

                    ElevatedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(tween(220))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        expandedSources[src.id] = !isExpanded
                                    },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(srcColor)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        src.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "${sourceTracks.size} ${s.streamsWord} • ${if (isExpanded) s.inspectorTapCollapse else s.inspectorTapExpand}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                InspectorBadge(containerBadge, srcColor)
                            }

                            AnimatedVisibility(visible = isExpanded) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    // Container metadata grid
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            s.inspectorContainer,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            InspectorMetaCell(
                                                label = s.inspectorFormat,
                                                value = src.formatName.ifBlank { "—" },
                                                modifier = Modifier.weight(1f)
                                            )
                                            InspectorMetaCell(
                                                label = s.inspectorDuration,
                                                value = if (src.durationSec > 0.0) MkvEngine.formatTimestamp((src.durationSec * 1000.0).toLong()) else "—",
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            InspectorMetaCell(
                                                label = s.inspectorFileSize,
                                                value = MkvEngine.formatBytes(src.sizeBytes),
                                                modifier = Modifier.weight(1f)
                                            )
                                            InspectorMetaCell(
                                                label = s.inspectorOverallBitrate,
                                                value = MkvEngine.formatBitrate(effectiveBitrate),
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (sIdx == 0 && globalTitle.isNotBlank()) {
                                            InspectorMetaCell(
                                                label = s.segmentTitle,
                                                value = globalTitle,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }

                                    // Streams grouped by category when sorted by Type, or flat sorted list otherwise
                                    if (sortedTracks.isEmpty()) {
                                        Text(
                                            s.inspectorNoStreamMatch,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else if (sortMode == InspectorSort.TYPE && category == InspectorCategory.ALL) {
                                        val groups = listOf(
                                            Triple(s.video.uppercase(Locale.US), "video", Color(0xFF4FC3F7)),
                                            Triple(s.audio.uppercase(Locale.US), "audio", Color(0xFF81C784)),
                                            Triple(s.subtitles.uppercase(Locale.US), "subtitle", Color(0xFFFFB74D))
                                        )
                                        groups.forEach { (heading, typeKey, groupColor) ->
                                            val groupItems = sortedTracks.filter { it.type == typeKey }
                                            if (groupItems.isNotEmpty()) {
                                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Text(
                                                        "$heading (${groupItems.size})",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = groupColor
                                                    )
                                                    groupItems.forEach { trk ->
                                                        InspectorStreamRow(track = trk, accent = groupColor)
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        val activeSortLabel = when (sortMode) {
                                            InspectorSort.INDEX -> s.sortStreamIndex
                                            InspectorSort.TYPE -> s.sortType
                                            InspectorSort.LANGUAGE -> s.sortLanguage
                                            InspectorSort.BITRATE -> s.sortBitrate
                                        }
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(
                                                "${s.inspectorStreams.uppercase(Locale.US)} (${sortedTracks.size}) • ${s.inspectorSortedBy} ${activeSortLabel.uppercase(Locale.US)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            sortedTracks.forEach { trk ->
                                                val accent = when (trk.type) {
                                                    "video" -> Color(0xFF4FC3F7)
                                                    "audio" -> Color(0xFF81C784)
                                                    else -> Color(0xFFFFB74D)
                                                }
                                                InspectorStreamRow(track = trk, accent = accent)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if ((category == InspectorCategory.ALL || category == InspectorCategory.META) && metaCount > 0) {
                item {
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                s.inspectorMetaExtras,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            if (chapters.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        "${s.segChapters} (${chapters.size})",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    chapters.sortedBy { it.startMs }.forEachIndexed { idx, ch ->
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                            shape = MaterialTheme.shapes.small,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    "${idx + 1}. ${ch.title}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.Medium,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Spacer(Modifier.width(8.dp))
                                                Text(
                                                    MkvEngine.formatTimestamp(ch.startMs),
                                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (tags.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        "${s.segTags} (${tags.size})",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    tags.sortedBy { it.key.lowercase(Locale.US) }.forEach { tag ->
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                            shape = MaterialTheme.shapes.small,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    tag.key.uppercase(Locale.US),
                                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    tag.value,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (attachments.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        "${s.segAttachments} (${attachments.size})",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    attachments.sortedBy { it.name.lowercase(Locale.US) }.forEach { att ->
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                            shape = MaterialTheme.shapes.small,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        att.name,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        fontWeight = FontWeight.Medium,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        att.mimeType,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Spacer(Modifier.width(8.dp))
                                                Text(
                                                    if (att.sizeBytes > 0L) MkvEngine.formatBytes(att.sizeBytes) else "—",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary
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
        }
    }
}

@Composable
private fun InspectorStatBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        shape = MaterialTheme.shapes.small,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun InspectorMetaCell(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        shape = MaterialTheme.shapes.small,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                value,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun InspectorBadge(text: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.14f),
        shape = MaterialTheme.shapes.extraSmall,
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun InspectorStreamRow(track: MediaTrack, accent: Color) {
    val s = LocalMkvStrings.current
    val flags = buildList {
        if (!track.selected) add(s.excluded)
        if (track.isDefault) add("Default")
        if (track.isForced) add("Forced")
        if (track.isHearingImpaired) add("SDH")
        if (track.isVisualImpaired) add("AD")
        if (track.isCommentary) add("Commentary")
        if (track.isOriginal) add("Original")
        if (track.delayMs != 0L) add("Delay ${track.delayMs}ms")
        if (track.stretchFactor.isNotBlank()) add("Stretch ${track.stretchFactor}")
        if (track.aspectRatio.isNotBlank()) add("AR ${track.aspectRatio}")
        if (track.rotation.isNotBlank()) add("Rot ${track.rotation}°")
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (track.selected) 0.48f else 0.25f),
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, accent.copy(alpha = if (track.selected) 0.28f else 0.12f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    "#${track.streamIndex}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
                InspectorBadge(track.codec.uppercase(Locale.US), accent)
                InspectorBadge(track.language.uppercase(Locale.US), MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.weight(1f))
                if (track.bitrateBps > 0L) {
                    Text(
                        MkvEngine.formatBitrate(track.bitrateBps),
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
            val metaLine = listOf(track.title, track.details)
                .filter { it.isNotBlank() }
                .joinToString(" • ")
            if (metaLine.isNotBlank()) {
                Text(
                    metaLine,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (track.selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (flags.isNotEmpty()) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    flags.forEach { flag ->
                        val flagColor = if (flag == s.excluded) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        InspectorBadge(flag, flagColor)
                    }
                }
            }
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
    isLandscapeWide: Boolean = false,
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

    val s = LocalMkvStrings.current

    if (isLandscapeWide) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${s.chapterEditorTitle} (${chapters.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Button(onClick = onAddChapter) {
                        Icon(MkvIcons.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(s.addChapter)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onImportChapters, modifier = Modifier.weight(1f)) { Text(s.importChapters, maxLines = 1) }
                    OutlinedButton(onClick = { onExportChapters(false) }, enabled = chapters.isNotEmpty(), modifier = Modifier.weight(1f)) { Text(s.saveTxt, maxLines = 1) }
                    OutlinedButton(onClick = { onExportChapters(true) }, enabled = chapters.isNotEmpty(), modifier = Modifier.weight(1f)) { Text(s.saveXml, maxLines = 1) }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(value = autoCount, onValueChange = { autoCount = it }, label = { Text(s.partsCount) }, singleLine = true, modifier = Modifier.width(84.dp))
                    OutlinedButton(onClick = {
                        val n = autoCount.trim().toIntOrNull() ?: 10
                        onAutoGenerate(MkvEngine.generateEqualChapters(primaryDurationMs, n))
                    }, modifier = Modifier.weight(1f)) { Text(s.autoGenerateChapters, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                }
                LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(chapters, key = { _, ch -> "lch_${ch.id}" }) { idx, ch ->
                        Card(modifier = Modifier.fillMaxWidth().clickable { onEditChapter(ch) }) {
                            Row(modifier = Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("#${idx + 1} • ${ch.title}", fontWeight = FontWeight.SemiBold)
                                    Text("${MkvEngine.formatTimestamp(ch.startMs)}  →  ${MkvEngine.formatTimestamp(ch.endMs)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { onEditChapter(ch) }) { Icon(MkvIcons.Edit, contentDescription = s.editChapterTitle, modifier = Modifier.size(18.dp)) }
                                IconButton(onClick = { onDeleteChapter(ch) }) { Icon(MkvIcons.Delete, contentDescription = s.delete, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp)) }
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("${s.globalTagsTitle} (${tags.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    QuickTagPresets.forEach { preset ->
                        FilterChip(selected = newTagKey.equals(preset, ignoreCase = true), onClick = { newTagKey = preset }, shape = CircleShape, label = { Text(preset, style = MaterialTheme.typography.labelSmall) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(value = newTagKey, onValueChange = { newTagKey = it }, label = { Text(s.tagKey) }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = newTagVal, onValueChange = { newTagVal = it }, label = { Text(s.tagValue) }, singleLine = true, modifier = Modifier.weight(1f))
                    Button(onClick = { onAddTag(newTagKey, newTagVal); newTagKey = ""; newTagVal = "" }) { Text(s.addTag) }
                }
                LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(tags, key = { _, t -> "ltag_${t.id}" }) { _, tag ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tag.key.uppercase(), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    Text(tag.value, style = MaterialTheme.typography.bodyMedium)
                                }
                                IconButton(onClick = { onRemoveTag(tag) }) { Icon(MkvIcons.Delete, contentDescription = s.swipeRemove, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp)) }
                            }
                        }
                    }
                }
            }
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            MkvSegmentedControl(
                options = listOf("${s.segChapters} (${chapters.size})", "${s.segTags} (${tags.size})"),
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
                    Text(s.chapterEditorTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Button(onClick = onAddChapter) {
                        Icon(MkvIcons.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(s.addChapter)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = onImportChapters, modifier = Modifier.weight(1f)) {
                        Text(s.importChapters, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onExportChapters(false) },
                        enabled = chapters.isNotEmpty(),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(s.saveTxt, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onExportChapters(true) },
                        enabled = chapters.isNotEmpty(),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(s.saveXml, maxLines = 1)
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
                        label = { Text(s.partsCount) },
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
                        Text(s.autoGenerateChapters)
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
                                    Icon(MkvIcons.Edit, contentDescription = s.editChapterTitle, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onDeleteChapter(ch) }) {
                                    Icon(
                                        MkvIcons.Delete,
                                        contentDescription = s.delete,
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
                Text(s.globalTagsTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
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
                        label = { Text(s.tagKey) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = newTagVal,
                        onValueChange = { newTagVal = it },
                        label = { Text(s.tagValue) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            onAddTag(newTagKey, newTagVal)
                            newTagKey = ""
                            newTagVal = ""
                        }
                    ) { Text(s.addTag) }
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
                                        contentDescription = s.swipeRemove,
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
    isLandscapeWide: Boolean = false,
    onRequestNotificationPermission: () -> Unit,
    onOpenAndroidNotificationSettings: () -> Unit,
    onSendTestNotification: () -> Unit,
    onUpdatePrefs: (MkvPreferences) -> Unit
) {
    val context = LocalContext.current
    val s = LocalMkvStrings.current
    val haptics = LocalHapticFeedback.current
    val detectedDeviceLang = remember { AppLanguage.detectDevice() }

    val languageCard: @Composable () -> Unit = {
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
                    Text(s.languageTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = CircleShape) {
                        Text(
                            if (prefs.language == AppLanguage.SYSTEM) detectedDeviceLang.nativeName else prefs.language.nativeName,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
                Text(
                    s.languageDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppLanguage.entries.forEach { lang ->
                        val isSelected = prefs.language == lang
                        val chipText = if (lang == AppLanguage.SYSTEM) {
                            "${s.languageSystem} (${detectedDeviceLang.nativeName})"
                        } else {
                            lang.nativeName
                        }
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onUpdatePrefs(prefs.copy(language = lang))
                            },
                            label = { Text(chipText, style = MaterialTheme.typography.labelSmall, maxLines = 1) }
                        )
                    }
                }
            }
        }
    }

    val notificationsCard: @Composable () -> Unit = {
        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(MkvIcons.Bell, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    Text(s.notificationsTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(s.notificationsToggleTitle, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text(
                            s.notificationsToggleDesc,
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
                                s.manifestPermMissingTitle,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                s.manifestPermMissingBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                } else if (prefs.notificationsEnabled && !hasNotificationPermission) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(onClick = onRequestNotificationPermission, modifier = Modifier.weight(1f)) {
                            Text(s.allowAlerts, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(onClick = onOpenAndroidNotificationSettings, modifier = Modifier.weight(1f)) {
                            Text(s.systemSettings, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                } else if (prefs.notificationsEnabled) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = onSendTestNotification, modifier = Modifier.weight(1f)) {
                            Text(s.sendTestAlert, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(onClick = onOpenAndroidNotificationSettings, modifier = Modifier.weight(1f)) {
                            Text(s.systemSettings, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }

    val appearanceCard: @Composable () -> Unit = {
        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(s.appearanceTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(s.themeMode, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                MkvSegmentedControl(
                    options = listOf(s.themeSystem, s.themeDark, s.themeLight, s.themeAmoled),
                    selectedIndex = AppThemeMode.entries.indexOf(prefs.themeMode).coerceAtLeast(0),
                    onSelect = { idx ->
                        onUpdatePrefs(prefs.copy(themeMode = AppThemeMode.entries[idx]))
                    }
                )

                HorizontalDivider()

                Text(s.accentColor, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
    }

    val defaultsCard: @Composable () -> Unit = {
        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(s.muxingDefaultsTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = prefs.defaultOutputSuffix,
                    onValueChange = { onUpdatePrefs(prefs.copy(defaultOutputSuffix = it)) },
                    label = { Text(s.defaultOutputSuffix) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(s.preserveChaptersDefault, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text(
                            s.preserveChaptersDesc,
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
    }

    val aboutCard: @Composable () -> Unit = {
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
                    Text(s.aboutTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = CircleShape) {
                        Text(
                            "v1.2.2",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Text(
                    s.aboutDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    s.aboutLicense,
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
                    Text(s.openGithub)
                }
            }
        }
    }

    if (isLandscapeWide) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                languageCard()
                notificationsCard()
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                appearanceCard()
                defaultsCard()
                aboutCard()
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        languageCard()
        notificationsCard()
        appearanceCard()
        defaultsCard()
        aboutCard()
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
    estimatedBytes: Long = 0L,
    isEstimateApproximate: Boolean = false,
    onDismiss: () -> Unit,
    onQueueJob: () -> Unit,
    onStartExport: () -> Unit
) {
    val s = LocalMkvStrings.current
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
                text = if (isAppendMode) s.joinPartsMode else s.exportSheetTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val summary = if (isAppendMode) {
                        "$sourcesCount ${s.partsWord} · MKV"
                    } else {
                        "$selectedTracksCount ${s.tracksWord} · $attachmentsCount ${s.segAttachments.lowercase()} · $chaptersCount ${s.segChapters.lowercase()} · $tagsCount ${s.segTags.lowercase()}"
                    }
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    if (estimatedBytes > 0L && canExport) {
                        val prefix = if (isEstimateApproximate) "~" else ""
                        Text(
                            text = "${s.estimatedSize}: $prefix${MkvEngine.formatBytes(estimatedBytes)}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            if (!isAppendMode) {
                Text(s.containerFormat, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                MkvSegmentedControl(
                    options = OutputContainer.entries.map { it.label },
                    selectedIndex = OutputContainer.entries.indexOf(outputContainer).coerceAtLeast(0),
                    onSelect = { idx -> onOutputContainerChange(OutputContainer.entries[idx]) }
                )
            }

            OutlinedTextField(
                value = outputFileName,
                onValueChange = onOutputFileNameChange,
                label = { Text("${s.outputFilename} (.${if (isAppendMode) "mkv" else outputContainer.ext})") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = globalTitle,
                onValueChange = onGlobalTitleChange,
                label = { Text(s.segmentTitleOptional) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (!isAppendMode) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = trimStart,
                        onValueChange = onTrimStartChange,
                        label = { Text(s.trimStartLabel) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = trimEnd,
                        onValueChange = onTrimEndChange,
                        label = { Text(s.trimEndLabel) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(s.splittingLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                MkvSegmentedControl(
                    options = SplitMode.entries.map { s.splitModeLabel(it) },
                    selectedIndex = SplitMode.entries.indexOf(splitMode).coerceAtLeast(0),
                    onSelect = { idx -> onSplitModeChange(SplitMode.entries[idx]) }
                )

                if (splitMode != SplitMode.NONE) {
                    OutlinedTextField(
                        value = splitValue,
                        onValueChange = onSplitValueChange,
                        label = {
                            Text(
                                if (splitMode == SplitMode.DURATION) "600 (s)"
                                else "00:10:00,00:25:00"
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
                    Text(s.keepChapters, style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = keepChapters, onCheckedChange = onKeepChaptersChange)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(s.keepAttachments, style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = keepAttachments, onCheckedChange = onKeepAttachmentsChange)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(s.keepTags, style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = keepTags, onCheckedChange = onKeepTagsChange)
                }
            }

            if (!canExport) {
                Text(
                    text = if (isAppendMode) s.joinPartsActiveBody else s.statusAddMediaFirst,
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
                    Text(s.addToQueue, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Button(
                    onClick = onStartExport,
                    enabled = !isProcessing && canExport,
                    modifier = Modifier.weight(1.3f).height(50.dp)
                ) {
                    Text(
                        text = when {
                            isProcessing -> s.queueRunning
                            isAppendMode -> "${s.joinPartsMode} ($sourcesCount)"
                            else -> "${s.export} ${outputContainer.ext.uppercase()}"
                        },
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatchRuleDialog(
    initialRule: BatchRuleConfig,
    templates: List<TrackRuleTemplate> = emptyList(),
    onDismiss: () -> Unit,
    onPickBatchFiles: (BatchRuleConfig) -> Unit
) {
    val s = LocalMkvStrings.current
    var langCsv by remember { mutableStateOf(initialRule.keepLanguagesCsv) }
    var stripSubs by remember { mutableStateOf(initialRule.stripSubtitles) }
    var suffix by remember { mutableStateOf(initialRule.outputSuffix) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.batchDialogTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    s.batchDialogDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (templates.isNotEmpty()) {
                    Text(s.loadTemplate, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        templates.forEach { tpl ->
                            FilterChip(
                                selected = false,
                                onClick = {
                                    langCsv = tpl.preferredLanguagesCsv
                                    stripSubs = !tpl.keepSubtitles
                                    suffix = tpl.filenameSuffix.ifBlank { "_batch" }
                                },
                                shape = CircleShape,
                                label = { Text(tpl.name, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = langCsv,
                    onValueChange = { langCsv = it },
                    label = { Text(s.keepLangsCsv) },
                    placeholder = { Text(s.keepLangsHint) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = suffix,
                    onValueChange = { suffix = it },
                    label = { Text(s.outputSuffixLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(s.stripSubtitles, style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = stripSubs, onCheckedChange = { stripSubs = it })
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onPickBatchFiles(BatchRuleConfig(langCsv, stripSubs, suffix.ifBlank { "_batch" }))
            }) {
                Text(s.selectFiles)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplatesModalBottomSheet(
    templates: List<TrackRuleTemplate>,
    onApplyTemplate: (TrackRuleTemplate) -> Unit,
    onSaveTemplate: (TrackRuleTemplate) -> Unit,
    onDeleteTemplate: (TrackRuleTemplate) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalMkvStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showCreateForm by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var langs by remember { mutableStateOf("eng,und") }
    var suffix by remember { mutableStateOf("_muxed") }
    var keepVideo by remember { mutableStateOf(true) }
    var keepAudio by remember { mutableStateOf(true) }
    var keepSubs by remember { mutableStateOf(true) }
    var autoDefault by remember { mutableStateOf(true) }
    var autoForced by remember { mutableStateOf(false) }
    var container by remember { mutableStateOf(OutputContainer.MKV) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(s.templatesTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                TextButton(onClick = { showCreateForm = !showCreateForm }) {
                    Text(if (showCreateForm) s.close else "+ ${s.add}")
                }
            }

            AnimatedVisibility(visible = showCreateForm) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text(s.templateName) },
                            placeholder = { Text(s.templateNameHint) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = langs,
                            onValueChange = { langs = it },
                            label = { Text(s.preferredLanguages) },
                            placeholder = { Text(s.preferredLangsHint) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = suffix,
                            onValueChange = { suffix = it },
                            label = { Text(s.outputSuffixLabel) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        MkvSegmentedControl(
                            options = OutputContainer.entries.map { it.label },
                            selectedIndex = OutputContainer.entries.indexOf(container).coerceAtLeast(0),
                            onSelect = { idx -> container = OutputContainer.entries[idx] }
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(selected = keepVideo, onClick = { keepVideo = !keepVideo }, shape = CircleShape, label = { Text(s.video) })
                            FilterChip(selected = keepAudio, onClick = { keepAudio = !keepAudio }, shape = CircleShape, label = { Text(s.audio) })
                            FilterChip(selected = keepSubs, onClick = { keepSubs = !keepSubs }, shape = CircleShape, label = { Text(s.subsShort) })
                            FilterChip(selected = autoDefault, onClick = { autoDefault = !autoDefault }, shape = CircleShape, label = { Text(s.autoDefault) })
                            FilterChip(selected = autoForced, onClick = { autoForced = !autoForced }, shape = CircleShape, label = { Text(s.forcedMatch) })
                        }
                        Button(
                            onClick = {
                                if (name.isNotBlank()) {
                                    onSaveTemplate(
                                        TrackRuleTemplate(
                                            name = name.trim(),
                                            keepVideo = keepVideo,
                                            keepAudio = keepAudio,
                                            keepSubtitles = keepSubs,
                                            preferredLanguagesCsv = langs.trim(),
                                            autoDefaultFirstAudio = autoDefault,
                                            autoForcedMatch = autoForced,
                                            defaultContainer = container,
                                            filenameSuffix = suffix.trim().ifBlank { "_muxed" }
                                        )
                                    )
                                    name = ""
                                    showCreateForm = false
                                }
                            },
                            enabled = name.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(s.saveTemplate)
                        }
                    }
                }
            }

            templates.forEach { tpl ->
                val keptTypes = listOfNotNull(
                    if (tpl.keepVideo) s.video else null,
                    if (tpl.keepAudio) s.audio else null,
                    if (tpl.keepSubtitles) s.subsShort else null
                ).joinToString(", ").ifBlank { s.none }
                val langLabel = tpl.preferredLanguagesCsv.ifBlank { s.all }

                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(tpl.name, fontWeight = FontWeight.SemiBold)
                            Text(
                                "$keptTypes · $langLabel · ${tpl.defaultContainer.label} (${tpl.filenameSuffix})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = {
                                onApplyTemplate(tpl)
                                onDismiss()
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text(s.apply, style = MaterialTheme.typography.labelSmall)
                        }
                        IconButton(onClick = { onDeleteTemplate(tpl) }) {
                            Icon(MkvIcons.Delete, contentDescription = s.delete, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackEditDialog(
    track: MediaTrack,
    isHeaderEditOnly: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (MediaTrack) -> Unit
) {
    val s = LocalMkvStrings.current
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
        title = { Text("${if (isHeaderEditOnly) s.editTrackHeadersTitle else s.editTrackTitle} #${track.streamIndex}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = editTitle,
                    onValueChange = { editTitle = it },
                    label = { Text(s.trackNameHint) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = editLang,
                    onValueChange = { editLang = it },
                    label = { Text(s.isoLangHint) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    s.quickLanguages,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
                            label = { Text(s.delayMsLabel) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = editStretch,
                            onValueChange = { editStretch = it },
                            label = { Text(s.stretchLabel) },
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
                            label = { Text(s.aspectLabel) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = editRotation,
                            onValueChange = { editRotation = it },
                            label = { Text(s.rotateLabel) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = editDefault, onCheckedChange = { editDefault = it })
                    Text(s.flagDefault)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = editForced, onCheckedChange = { editForced = it })
                    Text(s.flagForced)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = editHI, onCheckedChange = { editHI = it })
                    Text(s.flagSdh)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = editVI, onCheckedChange = { editVI = it })
                    Text(s.flagVisualImpaired)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = editComm, onCheckedChange = { editComm = it })
                    Text(s.flagCommentary)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = editOrig, onCheckedChange = { editOrig = it })
                    Text(s.flagOriginal)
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
            }) { Text(s.save) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel) }
        }
    )
}

@Composable
fun ChapterEditDialog(
    chapter: ChapterItem,
    onDismiss: () -> Unit,
    onSave: (ChapterItem) -> Unit
) {
    val s = LocalMkvStrings.current
    var chTitle by remember { mutableStateOf(chapter.title) }
    var chStart by remember { mutableStateOf(MkvEngine.formatTimestamp(chapter.startMs)) }
    var chEnd by remember { mutableStateOf(MkvEngine.formatTimestamp(chapter.endMs)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.editChapterTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = chTitle,
                    onValueChange = { chTitle = it },
                    label = { Text(s.chapterTitleLabel) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = chStart,
                    onValueChange = { chStart = it },
                    label = { Text(s.startTimeLabel) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = chEnd,
                    onValueChange = { chEnd = it },
                    label = { Text(s.endTimeLabel) },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val sMs = MkvEngine.parseTimestampToMs(chStart) ?: chapter.startMs
                val eMs = MkvEngine.parseTimestampToMs(chEnd) ?: chapter.endMs
                onSave(chapter.copy(title = chTitle, startMs = sMs, endMs = eMs))
            }) { Text(s.save) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityLogModalBottomSheet(
    logs: List<StatusLogEntry>,
    onCopyAll: () -> Unit,
    onClearLog: () -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalMkvStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(s.activityLogTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (logs.isNotEmpty()) {
                        TextButton(onClick = onCopyAll) {
                            Icon(MkvIcons.Copy, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(s.copy)
                        }
                        TextButton(onClick = onClearLog) {
                            Text(s.clearLog)
                        }
                    }
                }
            }
            if (logs.isEmpty()) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = s.noLogsYet,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    itemsIndexed(logs, key = { _, e -> e.id }) { _, entry ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = entry.timeLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = entry.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ConfirmActionDialog(
    title: String,
    body: String,
    confirmLabel: String,
    cancelLabel: String,
    isDestructive: Boolean = true,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = { Text(body, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = if (isDestructive) {
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                } else {
                    ButtonDefaults.buttonColors()
                }
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(cancelLabel) }
        }
    )
}

