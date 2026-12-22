package com.lumpyskate.mkvdroid

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.provider.Settings
import com.arthenica.ffmpegkit.FFmpegKit
import com.arthenica.ffmpegkit.FFmpegKitConfig
import com.arthenica.ffmpegkit.FFmpegSession
import com.arthenica.ffmpegkit.FFprobeKit
import com.arthenica.ffmpegkit.ReturnCode
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Locale
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.atomic.AtomicReference

data class SourceFile(
    val id: String = UUID.randomUUID().toString(),
    val uri: Uri,
    val name: String,
    val colorIndex: Int,
    val durationSec: Double = 0.0,
    val formatName: String = "",
    val sizeBytes: Long = 0L,
    val overallBitrateBps: Long = 0L
)

data class AttachmentItem(
    val id: String = UUID.randomUUID().toString(),
    val uri: Uri,
    val name: String,
    val mimeType: String,
    val sizeBytes: Long = 0L
)

data class ChapterItem(
    val id: String = UUID.randomUUID().toString(),
    val startMs: Long,
    val endMs: Long,
    val title: String
)

data class TagEntry(
    val id: String = UUID.randomUUID().toString(),
    val key: String,
    val value: String
)

data class MediaTrack(
    val id: String = UUID.randomUUID().toString(),
    val sourceId: String,
    val sourceName: String,
    val sourceColorIndex: Int,
    val streamIndex: Int,
    val type: String,
    val codec: String,
    val details: String = "",
    val title: String = "",
    val language: String = "und",
    val delayMs: Long = 0L,
    val stretchFactor: String = "",
    val aspectRatio: String = "",
    val rotation: String = "",
    val isDefault: Boolean = false,
    val isForced: Boolean = false,
    val isHearingImpaired: Boolean = false,
    val isVisualImpaired: Boolean = false,
    val isCommentary: Boolean = false,
    val isOriginal: Boolean = false,
    val selected: Boolean = true,
    val bitrateBps: Long = 0L
)

data class InspectResult(
    val sources: List<SourceFile>,
    val tracks: List<MediaTrack>,
    val chapters: List<ChapterItem>,
    val tags: List<TagEntry>,
    val segmentTitle: String,
    val rawSummary: String
)

enum class OutputContainer(val label: String, val ext: String, val mime: String) {
    MKV("MKV", "mkv", "video/x-matroska"),
    MKA("MKA Audio", "mka", "audio/x-matroska"),
    WEBM("WebM", "webm", "video/webm")
}

enum class SplitMode(val label: String) {
    NONE("No Split"),
    DURATION("Every N Sec"),
    TIMESTAMPS("At Timestamps")
}

enum class JobStatus(val label: String) {
    PENDING("Pending"),
    RUNNING("Running"),
    DONE("Completed"),
    CANCELLED("Cancelled"),
    FAILED("Failed")
}

data class MuxOutcome(
    val succeeded: Boolean,
    val cancelled: Boolean = false,
    val message: String,
    val outputUriString: String = "",
    val mimeType: String = "video/x-matroska"
)

data class TrackRuleTemplate(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val keepVideo: Boolean = true,
    val keepAudio: Boolean = true,
    val keepSubtitles: Boolean = true,
    val preferredLanguagesCsv: String = "eng,und",
    val autoDefaultFirstAudio: Boolean = true,
    val autoForcedMatch: Boolean = false,
    val defaultContainer: OutputContainer = OutputContainer.MKV,
    val filenameSuffix: String = "_muxed"
)

data class MuxJob(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val isAppendMode: Boolean,
    val sources: List<SourceFile>,
    val activeTracks: List<MediaTrack>,
    val attachments: List<AttachmentItem>,
    val chapters: List<ChapterItem>,
    val tags: List<TagEntry>,
    val globalTitle: String,
    val outputFileName: String,
    val outputContainer: OutputContainer = OutputContainer.MKV,
    val splitMode: SplitMode = SplitMode.NONE,
    val splitValue: String = "",
    val trimStart: String = "",
    val trimEnd: String = "",
    val keepChapters: Boolean = true,
    val keepAttachments: Boolean = true,
    val keepTags: Boolean = true,
    val status: JobStatus = JobStatus.PENDING,
    val resultMessage: String = "",
    val progress: Float = 0f,
    val etaText: String = "",
    val elapsedMs: Long = 0L,
    val totalDurationMs: Long = 0L
)

data class JobHistoryEntry(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val outputFileName: String,
    val containerLabel: String,
    val tracksSummary: String,
    val succeeded: Boolean,
    val cancelled: Boolean = false,
    val outputUriString: String = "",
    val mimeType: String = "video/x-matroska",
    val resultMessage: String,
    val timestampMs: Long = System.currentTimeMillis(),
    val elapsedMs: Long = 0L
)

object MkvHistoryStore {
    private const val PREF_NAME = "mkvdroid_history"
    private const val KEY_ENTRIES = "history_entries"
    private const val MAX_ENTRIES = 60

    fun load(context: Context): List<JobHistoryEntry> {
        val raw = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ENTRIES, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                JobHistoryEntry(
                    id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                    title = obj.optString("title", "Mux Job"),
                    outputFileName = obj.optString("outputFileName", "output.mkv"),
                    containerLabel = obj.optString("containerLabel", "MKV"),
                    tracksSummary = obj.optString("tracksSummary", ""),
                    succeeded = obj.optBoolean("succeeded", true),
                    cancelled = obj.optBoolean("cancelled", false),
                    outputUriString = obj.optString("outputUriString", ""),
                    mimeType = obj.optString("mimeType", "video/x-matroska"),
                    resultMessage = obj.optString("resultMessage", ""),
                    timestampMs = obj.optLong("timestampMs", System.currentTimeMillis()),
                    elapsedMs = obj.optLong("elapsedMs", 0L)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun save(context: Context, entries: List<JobHistoryEntry>) {
        val arr = JSONArray()
        entries.take(MAX_ENTRIES).forEach { e ->
            arr.put(
                JSONObject().apply {
                    put("id", e.id)
                    put("title", e.title)
                    put("outputFileName", e.outputFileName)
                    put("containerLabel", e.containerLabel)
                    put("tracksSummary", e.tracksSummary)
                    put("succeeded", e.succeeded)
                    put("cancelled", e.cancelled)
                    put("outputUriString", e.outputUriString)
                    put("mimeType", e.mimeType)
                    put("resultMessage", e.resultMessage)
                    put("timestampMs", e.timestampMs)
                    put("elapsedMs", e.elapsedMs)
                }
            )
        }
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_ENTRIES, arr.toString())
            .apply()
    }
}

object MkvTemplateStore {
    private const val PREF_NAME = "mkvdroid_templates"
    private const val KEY_TEMPLATES = "rule_templates"

    val defaultTemplates: List<TrackRuleTemplate> = listOf(
        TrackRuleTemplate(
            id = "builtin_eng_nosubs",
            name = "English Only, No Subs",
            keepVideo = true,
            keepAudio = true,
            keepSubtitles = false,
            preferredLanguagesCsv = "eng,und",
            autoDefaultFirstAudio = true,
            autoForcedMatch = false,
            defaultContainer = OutputContainer.MKV,
            filenameSuffix = "_eng"
        ),
        TrackRuleTemplate(
            id = "builtin_jpn_eng",
            name = "Japanese Audio + Eng Subs",
            keepVideo = true,
            keepAudio = true,
            keepSubtitles = true,
            preferredLanguagesCsv = "jpn,eng,und",
            autoDefaultFirstAudio = true,
            autoForcedMatch = true,
            defaultContainer = OutputContainer.MKV,
            filenameSuffix = "_dual"
        ),
        TrackRuleTemplate(
            id = "builtin_audio_mka",
            name = "Audio Only (MKA)",
            keepVideo = false,
            keepAudio = true,
            keepSubtitles = false,
            preferredLanguagesCsv = "",
            autoDefaultFirstAudio = true,
            autoForcedMatch = false,
            defaultContainer = OutputContainer.MKA,
            filenameSuffix = "_audio"
        )
    )

    fun load(context: Context): List<TrackRuleTemplate> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_TEMPLATES, null) ?: return defaultTemplates
        return try {
            val arr = JSONArray(raw)
            val parsed = (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                val containerName = obj.optString("defaultContainer", OutputContainer.MKV.name)
                val container = OutputContainer.entries.firstOrNull { it.name == containerName }
                    ?: OutputContainer.MKV
                TrackRuleTemplate(
                    id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                    name = obj.optString("name", "Custom Rule"),
                    keepVideo = obj.optBoolean("keepVideo", true),
                    keepAudio = obj.optBoolean("keepAudio", true),
                    keepSubtitles = obj.optBoolean("keepSubtitles", true),
                    preferredLanguagesCsv = obj.optString("preferredLanguagesCsv", ""),
                    autoDefaultFirstAudio = obj.optBoolean("autoDefaultFirstAudio", true),
                    autoForcedMatch = obj.optBoolean("autoForcedMatch", false),
                    defaultContainer = container,
                    filenameSuffix = obj.optString("filenameSuffix", "_muxed")
                )
            }
            if (parsed.isEmpty()) defaultTemplates else parsed
        } catch (_: Exception) {
            defaultTemplates
        }
    }

    fun save(context: Context, templates: List<TrackRuleTemplate>) {
        val arr = JSONArray()
        templates.forEach { t ->
            arr.put(
                JSONObject().apply {
                    put("id", t.id)
                    put("name", t.name)
                    put("keepVideo", t.keepVideo)
                    put("keepAudio", t.keepAudio)
                    put("keepSubtitles", t.keepSubtitles)
                    put("preferredLanguagesCsv", t.preferredLanguagesCsv)
                    put("autoDefaultFirstAudio", t.autoDefaultFirstAudio)
                    put("autoForcedMatch", t.autoForcedMatch)
                    put("defaultContainer", t.defaultContainer.name)
                    put("filenameSuffix", t.filenameSuffix)
                }
            )
        }
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_TEMPLATES, arr.toString())
            .apply()
    }
}

object MkvJobNotifications {
    const val EXTRA_OPEN_JOBS = "mkvdroid_open_jobs"
    const val EXTRA_JOBS_SUBTAB = "mkvdroid_jobs_subtab"
    const val SUBTAB_CURRENT = "current"
    const val SUBTAB_HISTORY = "history"

    private const val PROGRESS_CHANNEL_ID = "mkvdroid_job_progress"
    private const val DONE_CHANNEL_ID = "mkvdroid_job_done"
    private const val PROGRESS_NOTIFICATION_ID = 4001

    fun isManifestPermissionDeclared(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return try {
            @Suppress("DEPRECATION")
            val info = context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS)
            info.requestedPermissions?.contains(Manifest.permission.POST_NOTIFICATIONS) == true
        } catch (_: Exception) {
            true
        }
    }

    fun canPost(context: Context): Boolean {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        if (nm != null && !nm.areNotificationsEnabled()) return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun ensureChannels(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        ensureChannels(context, nm)
    }

    fun openAppNotificationSettings(context: Context) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    fun sendTestNotification(context: Context): Boolean {
        ensureChannels(context)
        if (!canPost(context)) return false
        showCompleted(
            context = context,
            jobId = "test_${System.currentTimeMillis()}",
            jobTitle = "Sample.MKV.Mux",
            succeeded = true,
            resultMessage = "Test alert — tap to open Job History",
            elapsedMs = 4000L
        )
        return true
    }

    private fun ensureChannels(context: Context, nm: NotificationManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val progressChannel = NotificationChannel(
                PROGRESS_CHANNEL_ID,
                "Active Job Progress",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Live progress bar and ETA for running MKVDroid jobs"
                setShowBadge(false)
            }
            val doneChannel = NotificationChannel(
                DONE_CHANNEL_ID,
                "Completed & Failed Jobs",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Alerts when muxing, joining, or header edits finish"
            }
            nm.createNotificationChannel(progressChannel)
            nm.createNotificationChannel(doneChannel)
        }
    }

    private fun createLaunchIntent(context: Context, subtab: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_JOBS, true)
            putExtra(EXTRA_JOBS_SUBTAB, subtab)
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun showProgress(
        context: Context,
        jobTitle: String,
        progress: Float,
        etaText: String,
        elapsedMs: Long
    ) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        ensureChannels(context, nm)
        if (!canPost(context)) return

        val indeterminate = progress <= 0f
        val pct = (progress * 100f).toInt().coerceIn(0, 99)
        val detail = if (indeterminate) {
            "Preparing... ${MkvEngine.formatDurationShort(elapsedMs)}"
        } else {
            val etaPart = if (etaText.isNotBlank()) " • ETA $etaText" else ""
            "$pct%$etaPart"
        }

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(context, PROGRESS_CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(context)
        }

        builder
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle("Processing: $jobTitle")
            .setContentText(detail)
            .setProgress(100, pct, indeterminate)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(createLaunchIntent(context, SUBTAB_CURRENT, 4001))

        try {
            nm.notify(PROGRESS_NOTIFICATION_ID, builder.build())
        } catch (_: SecurityException) {
        }
    }

    fun dismissProgress(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        nm.cancel(PROGRESS_NOTIFICATION_ID)
    }

    fun showCompleted(
        context: Context,
        jobId: String,
        jobTitle: String,
        succeeded: Boolean,
        cancelled: Boolean = false,
        resultMessage: String,
        elapsedMs: Long
    ) {
        dismissProgress(context)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        ensureChannels(context, nm)
        if (!canPost(context)) return

        val notifId = 4100 + (jobId.hashCode() and 0x0FFF)
        val durationNote = if (elapsedMs > 0L) "Took ${MkvEngine.formatDurationShort(elapsedMs)} • " else ""
        val body = "$durationNote$resultMessage"

        val localized = MkvI18n.forLanguage(MkvPrefsStore.load(context).language)
        val heading = when {
            cancelled -> "${localized.notifJobCancelled}: $jobTitle"
            succeeded -> "${localized.notifJobComplete}: $jobTitle"
            else -> "${localized.notifJobFailed}: $jobTitle"
        }

        val iconRes = when {
            cancelled -> android.R.drawable.ic_menu_close_clear_cancel
            succeeded -> android.R.drawable.stat_sys_download_done
            else -> android.R.drawable.stat_notify_error
        }

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(context, DONE_CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(context)
        }

        builder
            .setSmallIcon(iconRes)
            .setContentTitle(heading)
            .setContentText(body)
            .setStyle(Notification.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setContentIntent(createLaunchIntent(context, SUBTAB_HISTORY, notifId))

        try {
            nm.notify(notifId, builder.build())
        } catch (_: SecurityException) {
        }
    }
}

object MkvEngine {

    @Volatile
    private var activeSessionId: Long? = null

    @Volatile
    private var cancelRequested: Boolean = false

    fun cancelActiveJob() {
        cancelRequested = true
        val id = activeSessionId
        if (id != null) {
            FFmpegKit.cancel(id)
        } else {
            FFmpegKit.cancel()
        }
    }

    fun resetCancelFlag() {
        cancelRequested = false
    }

    fun isCancelRequested(): Boolean = cancelRequested

    fun resolveDisplayName(context: Context, uri: Uri, fallback: String): String {
        try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        val name = cursor.getString(idx)
                        if (!name.isNullOrBlank()) return name
                    }
                }
            }
        } catch (_: Exception) {
        }
        val path = uri.path ?: return fallback
        val decoded = Uri.decode(path)
        return decoded.substringAfterLast('/').substringAfterLast(':').ifBlank { fallback }
    }

    fun resolveFileSize(context: Context, uri: Uri): Long {
        try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (idx >= 0 && !cursor.isNull(idx)) {
                        val size = cursor.getLong(idx)
                        if (size > 0L) return size
                    }
                }
            }
        } catch (_: Exception) {
        }
        return try {
            context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { it.length.coerceAtLeast(0L) } ?: 0L
        } catch (_: Exception) {
            0L
        }
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "Unknown"
        val kb = 1024.0
        val mb = kb * 1024.0
        val gb = mb * 1024.0
        return when {
            bytes >= gb -> String.format(Locale.US, "%.2f GB", bytes / gb)
            bytes >= mb -> String.format(Locale.US, "%.1f MB", bytes / mb)
            bytes >= kb -> String.format(Locale.US, "%.0f KB", bytes / kb)
            else -> "$bytes B"
        }
    }

    fun formatBitrate(bps: Long): String {
        if (bps <= 0L) return "Unknown"
        return when {
            bps >= 1_000_000L -> String.format(Locale.US, "%.2f Mbps", bps / 1_000_000.0)
            bps >= 1_000L -> String.format(Locale.US, "%.0f kbps", bps / 1_000.0)
            else -> "$bps bps"
        }
    }

    fun shareOutputUri(context: Context, uriString: String, mimeType: String, fileName: String): Boolean {
        if (uriString.isBlank()) return false
        return try {
            val uri = Uri.parse(uriString)
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType.ifBlank { "video/x-matroska" }
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TITLE, fileName)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(sendIntent, "Share $fileName").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun estimateOutputSizeBytes(
        sources: List<SourceFile>,
        activeTracks: List<MediaTrack>,
        attachments: List<AttachmentItem>,
        trimStart: String,
        trimEnd: String,
        outputContainer: OutputContainer,
        isAppendMode: Boolean,
        keepAttachments: Boolean
    ): Pair<Long, Boolean> {
        if (sources.isEmpty()) return 0L to false

        if (isAppendMode) {
            val totalSize = sources.sumOf { it.sizeBytes }
            return if (totalSize > 0L) {
                (totalSize * 1.04).toLong() to true
            } else {
                val totalDurSec = sources.sumOf { it.durationSec }
                if (totalDurSec > 0.0) (totalDurSec * 450_000.0).toLong() to true else 0L to true
            }
        }

        val effectiveTracks = if (outputContainer == OutputContainer.MKA) {
            activeTracks.filter { it.type != "video" }
        } else {
            activeTracks
        }
        if (effectiveTracks.isEmpty()) return 0L to false

        val expectedMs = estimateMuxDurationMs(sources, effectiveTracks, trimStart, trimEnd)
        val expectedSec = (expectedMs / 1000.0).coerceAtLeast(0.0)

        var totalBytes = 0.0
        var usedFallback = false

        val tracksBySource = effectiveTracks.groupBy { it.sourceId }
        for ((sourceId, selTracks) in tracksBySource) {
            val src = sources.find { it.id == sourceId } ?: continue
            val srcDurSec = src.durationSec
            val trimRatio = if (srcDurSec > 0.0 && expectedSec > 0.0) {
                (expectedSec / srcDurSec).coerceIn(0.02, 1.0)
            } else {
                1.0
            }

            val knownBitrateBps = selTracks.sumOf { it.bitrateBps }
            val allHaveBitrate = selTracks.all { it.bitrateBps > 0L || it.type == "subtitle" }

            if (allHaveBitrate && knownBitrateBps > 0L && expectedSec > 0.0) {
                totalBytes += (knownBitrateBps * expectedSec) / 8.0
                val subCount = selTracks.count { it.type == "subtitle" }
                totalBytes += subCount * (expectedSec * 120.0)
            } else if (src.sizeBytes > 0L) {
                usedFallback = true
                val hasVideo = selTracks.any { it.type == "video" }
                val audioCount = selTracks.count { it.type == "audio" }
                val subCount = selTracks.count { it.type == "subtitle" }
                val weight = when {
                    hasVideo -> (0.86 + audioCount * 0.07 + subCount * 0.008).coerceAtMost(1.0)
                    audioCount > 0 -> (audioCount * 0.09 + subCount * 0.008).coerceAtMost(0.45)
                    else -> (subCount * 0.006).coerceAtLeast(0.002)
                }
                totalBytes += src.sizeBytes * weight * trimRatio
            } else {
                usedFallback = true
                val estBps = selTracks.sumOf { t ->
                    when (t.type) {
                        "video" -> if (t.bitrateBps > 0L) t.bitrateBps else 2_500_000L
                        "audio" -> if (t.bitrateBps > 0L) t.bitrateBps else 192_000L
                        else -> 2_000L
                    }
                }
                if (expectedSec > 0.0) {
                    totalBytes += (estBps * expectedSec) / 8.0
                }
            }
        }

        if (keepAttachments && outputContainer != OutputContainer.WEBM) {
            totalBytes += attachments.sumOf { it.sizeBytes }
        }

        // Small container overhead (~1.5%)
        val finalBytes = (totalBytes * 1.015).toLong().coerceAtLeast(0L)
        return finalBytes to usedFallback
    }

    fun detectAttachmentMime(fileName: String): String {
        return when (fileName.substringAfterLast('.', "").lowercase()) {
            "ttf" -> "application/x-truetype-font"
            "otf" -> "application/vnd.ms-opentype"
            "woff" -> "font/woff"
            "woff2" -> "font/woff2"
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "webp" -> "image/webp"
            "xml" -> "application/xml"
            else -> "application/octet-stream"
        }
    }

    fun formatTimestamp(ms: Long): String {
        val totalMs = ms.coerceAtLeast(0L)
        val hours = totalMs / 3600000
        val minutes = (totalMs % 3600000) / 60000
        val seconds = (totalMs % 60000) / 1000
        val millis = totalMs % 1000
        return String.format(Locale.US, "%02d:%02d:%02d.%03d", hours, minutes, seconds, millis)
    }

    fun formatDurationShort(ms: Long): String {
        val totalSec = (ms / 1000L).coerceAtLeast(0L)
        val hours = totalSec / 3600L
        val minutes = (totalSec % 3600L) / 60L
        val seconds = totalSec % 60L
        return when {
            hours > 0L -> String.format(Locale.US, "%dh %02dm", hours, minutes)
            minutes > 0L -> String.format(Locale.US, "%dm %02ds", minutes, seconds)
            else -> "${seconds}s"
        }
    }

    private fun estimateMuxDurationMs(
        sources: List<SourceFile>,
        activeTracks: List<MediaTrack>,
        trimStart: String,
        trimEnd: String
    ): Long {
        val maxSourceMs = activeTracks
            .mapNotNull { t -> sources.find { it.id == t.sourceId }?.durationSec }
            .maxOrNull()
            ?.times(1000.0)
            ?.toLong()
            ?: (sources.maxOfOrNull { it.durationSec }?.times(1000.0)?.toLong() ?: 0L)

        val startMs = if (trimStart.isNotBlank()) parseTimestampToMs(trimStart) ?: 0L else 0L
        val endMs = if (trimEnd.isNotBlank()) parseTimestampToMs(trimEnd) ?: maxSourceMs else maxSourceMs

        return when {
            endMs > startMs -> endMs - startMs
            maxSourceMs > startMs -> maxSourceMs - startMs
            else -> maxSourceMs
        }.coerceAtLeast(0L)
    }

    private fun executeWithProgress(
        cmd: Array<String>,
        expectedDurationMs: Long,
        onProgress: ((progress: Float, etaText: String, elapsedMs: Long) -> Unit)?
    ): FFmpegSession {
        if (onProgress == null) {
            return FFmpegKit.executeWithArguments(cmd)
        }
        val startWallMs = System.currentTimeMillis()
        val lock = Any()
        var lastEmitMs = 0L

        onProgress(0f, if (expectedDurationMs > 0L) "Calculating..." else "Processing...", 0L)

        FFmpegKitConfig.enableStatisticsCallback { stats ->
            val now = System.currentTimeMillis()
            val shouldEmit: Boolean
            synchronized(lock) {
                shouldEmit = (now - lastEmitMs) >= 350L
                if (shouldEmit) lastEmitMs = now
            }
            if (!shouldEmit) return@enableStatisticsCallback

            val elapsed = (now - startWallMs).coerceAtLeast(0L)
            val processedMs = stats.time.toDouble().toLong().coerceAtLeast(0L)
            val progress = if (expectedDurationMs > 0L) {
                (processedMs.toFloat() / expectedDurationMs.toFloat()).coerceIn(0.01f, 0.99f)
            } else {
                0f
            }
            val etaText = when {
                expectedDurationMs <= 0L -> "Processing..."
                progress < 0.02f || elapsed < 400L -> "Calculating..."
                else -> {
                    val remainingMs = ((elapsed / progress) - elapsed).toLong().coerceAtLeast(0L)
                    "~${formatDurationShort(remainingMs)} left"
                }
            }
            onProgress(progress, etaText, elapsed)
        }

        val latch = CountDownLatch(1)
        val resultRef = AtomicReference<FFmpegSession?>()
        cancelRequested = false

        val startedSession = FFmpegKit.executeWithArgumentsAsync(cmd) { completed ->
            resultRef.set(completed)
            latch.countDown()
        }
        activeSessionId = startedSession.sessionId
        if (cancelRequested) {
            FFmpegKit.cancel(startedSession.sessionId)
        }

        return try {
            latch.await()
            resultRef.get() ?: startedSession
        } catch (_: InterruptedException) {
            FFmpegKit.cancel(startedSession.sessionId)
            startedSession
        } finally {
            activeSessionId = null
            FFmpegKitConfig.enableStatisticsCallback(null)
        }
    }

    fun parseTimestampToMs(text: String): Long? {
        val clean = text.trim()
        val parts = clean.split(":")
        return try {
            when (parts.size) {
                3 -> {
                    val h = parts[0].toLong()
                    val m = parts[1].toLong()
                    val secParts = parts[2].split(".")
                    val s = secParts[0].toLong()
                    val ms = if (secParts.size > 1) secParts[1].padEnd(3, '0').take(3).toLong() else 0L
                    (h * 3600000L) + (m * 60000L) + (s * 1000L) + ms
                }
                2 -> {
                    val m = parts[0].toLong()
                    val secParts = parts[1].split(".")
                    val s = secParts[0].toLong()
                    val ms = if (secParts.size > 1) secParts[1].padEnd(3, '0').take(3).toLong() else 0L
                    (m * 60000L) + (s * 1000L) + ms
                }
                1 -> (clean.toDouble() * 1000.0).toLong()
                else -> null
            }
        } catch (_: Exception) {
            null
        }
    }

    fun generateEqualChapters(totalDurationMs: Long, count: Int): List<ChapterItem> {
        if (count <= 0) return emptyList()
        val dur = if (totalDurationMs > 0L) totalDurationMs else count * 300000L
        val step = dur / count
        return (0 until count).map { i ->
            val start = i * step
            val end = if (i == count - 1) dur else (i + 1) * step
            ChapterItem(startMs = start, endMs = end, title = "Chapter ${i + 1}")
        }
    }

    fun parseChaptersFromText(raw: String, fallbackDurationMs: Long = 0L): List<ChapterItem> {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return emptyList()

        // 1. Matroska XML Chapters (<ChapterAtom>)
        if (trimmed.contains("<ChapterAtom", ignoreCase = true)) {
            val atomRegex = Regex("<ChapterAtom>(.*?)</ChapterAtom>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
            val startRegex = Regex("<ChapterTimeStart>(.*?)</ChapterTimeStart>", RegexOption.IGNORE_CASE)
            val endRegex = Regex("<ChapterTimeEnd>(.*?)</ChapterTimeEnd>", RegexOption.IGNORE_CASE)
            val titleRegex = Regex("<ChapterString>(.*?)</ChapterString>", RegexOption.IGNORE_CASE)

            val items = mutableListOf<ChapterItem>()
            atomRegex.findAll(trimmed).forEachIndexed { idx, match ->
                val block = match.groupValues[1]
                val sText = startRegex.find(block)?.groupValues?.get(1)?.trim() ?: return@forEachIndexed
                val sMs = parseTimestampToMs(sText.take(12)) ?: return@forEachIndexed
                val eText = endRegex.find(block)?.groupValues?.get(1)?.trim()
                val eMs = eText?.let { parseTimestampToMs(it.take(12)) } ?: (sMs + 60000L)
                val title = titleRegex.find(block)?.groupValues?.get(1)?.trim()?.ifBlank { "Chapter ${idx + 1}" }
                    ?: "Chapter ${idx + 1}"
                items.add(ChapterItem(startMs = sMs, endMs = eMs.coerceAtLeast(sMs + 1), title = title))
            }
            if (items.isNotEmpty()) {
                return finalizeChapterEnds(items, fallbackDurationMs)
            }
        }

        // 2. FFMETADATA1 (;FFMETADATA1)
        if (trimmed.contains("[CHAPTER]", ignoreCase = true)) {
            val blocks = trimmed.split(Regex("\\[CHAPTER]", RegexOption.IGNORE_CASE)).drop(1)
            val items = mutableListOf<ChapterItem>()
            blocks.forEachIndexed { idx, block ->
                var num = 1L
                var den = 1000L
                var startVal: Long? = null
                var endVal: Long? = null
                var title = "Chapter ${idx + 1}"
                block.lines().forEach { line ->
                    val parts = line.split("=", limit = 2)
                    if (parts.size == 2) {
                        val k = parts[0].trim().lowercase()
                        val v = parts[1].trim()
                        when (k) {
                            "timebase" -> {
                                val tb = v.split("/")
                                if (tb.size == 2) {
                                    num = tb[0].toLongOrNull() ?: 1L
                                    den = tb[1].toLongOrNull() ?: 1000L
                                }
                            }
                            "start" -> startVal = v.toLongOrNull()
                            "end" -> endVal = v.toLongOrNull()
                            "title" -> if (v.isNotBlank()) title = v
                        }
                    }
                }
                if (startVal != null) {
                    val sMs = (startVal!! * num * 1000L) / den.coerceAtLeast(1L)
                    val eMs = if (endVal != null) (endVal!! * num * 1000L) / den.coerceAtLeast(1L) else sMs + 60000L
                    items.add(ChapterItem(startMs = sMs, endMs = eMs.coerceAtLeast(sMs + 1), title = title))
                }
            }
            if (items.isNotEmpty()) return items
        }

        // 3. OGM Simple Chapter format (CHAPTER01=00:00:00.000 / CHAPTER01NAME=Intro)
        val timeMap = linkedMapOf<String, Long>()
        val nameMap = mutableMapOf<String, String>()
        val ogmTimeRegex = Regex("^CHAPTER(\\d+)=(.+)$", RegexOption.IGNORE_CASE)
        val ogmNameRegex = Regex("^CHAPTER(\\d+)NAME=(.*)$", RegexOption.IGNORE_CASE)

        trimmed.lines().forEach { line ->
            val clean = line.trim()
            ogmNameRegex.matchEntire(clean)?.let { m ->
                nameMap[m.groupValues[1]] = m.groupValues[2].trim()
            } ?: ogmTimeRegex.matchEntire(clean)?.let { m ->
                val ms = parseTimestampToMs(m.groupValues[2])
                if (ms != null) timeMap[m.groupValues[1]] = ms
            }
        }

        if (timeMap.isNotEmpty()) {
            val rawItems = timeMap.entries.mapIndexed { idx, (key, startMs) ->
                val title = nameMap[key]?.ifBlank { null } ?: "Chapter ${idx + 1}"
                ChapterItem(startMs = startMs, endMs = startMs + 60000L, title = title)
            }
            return finalizeChapterEnds(rawItems, fallbackDurationMs)
        }

        return emptyList()
    }

    private fun finalizeChapterEnds(items: List<ChapterItem>, fallbackDurationMs: Long): List<ChapterItem> {
        val sorted = items.sortedBy { it.startMs }
        return sorted.mapIndexed { idx, ch ->
            val computedEnd = when {
                idx < sorted.lastIndex -> sorted[idx + 1].startMs.coerceAtLeast(ch.startMs + 1)
                fallbackDurationMs > ch.startMs -> fallbackDurationMs
                else -> ch.endMs.coerceAtLeast(ch.startMs + 60000L)
            }
            ch.copy(endMs = computedEnd)
        }
    }

    fun exportChaptersToDownloads(
        context: Context,
        chapters: List<ChapterItem>,
        baseName: String,
        asXml: Boolean
    ): Result<String> {
        if (chapters.isEmpty()) return Result.failure(Exception("No chapters to export."))
        val cleanBase = baseName.trim().substringBeforeLast('.').ifBlank { "chapters" }
        val ext = if (asXml) "xml" else "txt"
        val finalName = "${cleanBase}_chapters.$ext"
        val tempFile = File(context.cacheDir, finalName)

        return try {
            val sorted = chapters.sortedBy { it.startMs }
            val text = if (asXml) {
                buildString {
                    appendLine("""<?xml version="1.0" encoding="UTF-8"?>""")
                    appendLine("<Chapters>")
                    appendLine("  <EditionEntry>")
                    sorted.forEach { ch ->
                        appendLine("    <ChapterAtom>")
                        appendLine("      <ChapterTimeStart>${formatTimestamp(ch.startMs)}000000</ChapterTimeStart>")
                        appendLine("      <ChapterTimeEnd>${formatTimestamp(ch.endMs)}000000</ChapterTimeEnd>")
                        appendLine("      <ChapterDisplay>")
                        val escaped = ch.title
                            .replace("&", "&amp;")
                            .replace("<", "&lt;")
                            .replace(">", "&gt;")
                        appendLine("        <ChapterString>$escaped</ChapterString>")
                        appendLine("        <ChapterLanguage>eng</ChapterLanguage>")
                        appendLine("      </ChapterDisplay>")
                        appendLine("    </ChapterAtom>")
                    }
                    appendLine("  </EditionEntry>")
                    appendLine("</Chapters>")
                }
            } else {
                buildString {
                    sorted.forEachIndexed { idx, ch ->
                        val num = String.format(Locale.US, "%02d", idx + 1)
                        appendLine("CHAPTER$num=${formatTimestamp(ch.startMs)}")
                        appendLine("CHAPTER${num}NAME=${ch.title}")
                    }
                }
            }
            tempFile.writeText(text)
            saveToDownloads(context, tempFile, finalName, if (asXml) "application/xml" else "text/plain")
            tempFile.delete()
            Result.success("Exported chapters -> Downloads/$finalName")
        } catch (e: Exception) {
            tempFile.delete()
            Result.failure(e)
        }
    }

    fun inspectFiles(
        context: Context,
        uris: List<Uri>,
        startCount: Int
    ): InspectResult {
        val newSources = mutableListOf<SourceFile>()
        val newTracks = mutableListOf<MediaTrack>()
        val foundChapters = mutableListOf<ChapterItem>()
        val foundTags = mutableListOf<TagEntry>()
        var segmentTitle = ""
        val summaryBuilder = StringBuilder()

        for (uri in uris) {
            val currentIdx = startCount + newSources.size
            val fileName = resolveDisplayName(context, uri, "File_${currentIdx + 1}")
            val safPath = FFmpegKitConfig.getSafParameterForRead(context, uri)
            val info = FFprobeKit.getMediaInformation(safPath).mediaInformation

            val durSec = info?.duration?.toDoubleOrNull() ?: 0.0
            val fmt = info?.format ?: "unknown"
            val fileSizeBytes = resolveFileSize(context, uri)
            val probedBitrate = info?.bitrate?.toLongOrNull() ?: 0L
            val overallBitrate = when {
                probedBitrate > 0L -> probedBitrate
                durSec > 0.0 && fileSizeBytes > 0L -> ((fileSizeBytes * 8.0) / durSec).toLong()
                else -> 0L
            }
            val src = SourceFile(
                uri = uri,
                name = fileName,
                colorIndex = currentIdx,
                durationSec = durSec,
                formatName = fmt,
                sizeBytes = fileSizeBytes,
                overallBitrateBps = overallBitrate
            )

            summaryBuilder.appendLine("=== $fileName ===")
            val brLabel = if (overallBitrate > 0L) " | Bitrate: ${formatBitrate(overallBitrate)}" else ""
            summaryBuilder.appendLine(
                "Container: $fmt | Duration: ${formatTimestamp((durSec * 1000).toLong())} | Size: ${formatBytes(fileSizeBytes)}$brLabel"
            )

            if (startCount == 0 && newSources.isEmpty()) {
                info?.tags?.let { tagObj ->
                    val keys = tagObj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val v = tagObj.optString(k, "")
                        if (k.equals("title", true) && v.isNotBlank()) {
                            segmentTitle = v
                        } else if (k.isNotBlank() && v.isNotBlank() && !k.equals("encoder", true)) {
                            foundTags.add(TagEntry(key = k, value = v))
                        }
                    }
                }
            }

            val parsed = info?.streams?.mapNotNull { stream ->
                val idx = stream.index?.toInt() ?: return@mapNotNull null
                val type = stream.type ?: "unknown"
                if (type !in listOf("video", "audio", "subtitle")) return@mapNotNull null
                val codec = stream.codec ?: "unknown"
                val lang = stream.getStringProperty("TAG:language") ?: "und"
                val title = stream.getStringProperty("TAG:title") ?: ""

                val disp = stream.allProperties?.optJSONObject("disposition")
                val isDef = disp?.optInt("default", 0) == 1
                val isFrc = disp?.optInt("forced", 0) == 1
                val isHI = disp?.optInt("hearing_impaired", 0) == 1
                val isVI = disp?.optInt("visual_impaired", 0) == 1
                val isComm = disp?.optInt("comment", 0) == 1
                val isOrig = disp?.optInt("original", 0) == 1

                val rawBitrateBps = stream.getStringProperty("bit_rate")?.toLongOrNull()
                    ?: stream.getStringProperty("TAG:BPS")?.toLongOrNull()
                    ?: stream.getStringProperty("TAG:BPS-eng")?.toLongOrNull()
                    ?: 0L

                val extraInfo = when (type) {
                    "video" -> {
                        val w = stream.width ?: 0
                        val h = stream.height ?: 0
                        val fpsRaw = stream.getStringProperty("r_frame_rate") ?: ""
                        val fpsText = parseFrameRateLabel(fpsRaw)
                        val pix = stream.getStringProperty("pix_fmt") ?: ""
                        listOfNotNull(
                            if (w > 0 && h > 0) "${w}x${h}" else null,
                            fpsText.ifBlank { null },
                            pix.ifBlank { null }
                        ).joinToString(" ")
                    }
                    "audio" -> {
                        val sr = stream.sampleRate ?: ""
                        val layout = stream.channelLayout ?: ""
                        val br = if (rawBitrateBps > 0L) "${rawBitrateBps / 1000}kbps" else ""
                        listOf(layout, if (sr.isNotBlank()) "${sr}Hz" else "", br)
                            .filter { it.isNotBlank() }
                            .joinToString(" ")
                    }
                    else -> ""
                }

                summaryBuilder.appendLine("  #$idx [$type] $codec ($lang) $extraInfo ${if (title.isNotBlank()) "- $title" else ""}")

                MediaTrack(
                    sourceId = src.id,
                    sourceName = fileName,
                    sourceColorIndex = currentIdx,
                    streamIndex = idx,
                    type = type,
                    codec = codec,
                    details = extraInfo,
                    title = title,
                    language = lang,
                    isDefault = isDef,
                    isForced = isFrc,
                    isHearingImpaired = isHI,
                    isVisualImpaired = isVI,
                    isCommentary = isComm,
                    isOriginal = isOrig,
                    bitrateBps = rawBitrateBps
                )
            } ?: emptyList()

            if (startCount == 0 && newSources.isEmpty()) {
                info?.chapters?.forEachIndexed { cIdx, ch ->
                    val startMs = ch.startTime?.toDoubleOrNull()?.times(1000)?.toLong() ?: (cIdx * 60000L)
                    val endMs = ch.endTime?.toDoubleOrNull()?.times(1000)?.toLong() ?: (startMs + 60000L)
                    val cTitle = ch.getStringProperty("TAG:title") ?: "Chapter ${cIdx + 1}"
                    foundChapters.add(ChapterItem(startMs = startMs, endMs = endMs, title = cTitle))
                }
            }

            if (parsed.isNotEmpty()) {
                newSources.add(src)
                newTracks.addAll(parsed)
            }
        }

        return InspectResult(
            sources = newSources,
            tracks = newTracks,
            chapters = foundChapters,
            tags = foundTags,
            segmentTitle = segmentTitle,
            rawSummary = summaryBuilder.toString().trim()
        )
    }

    private fun parseFrameRateLabel(raw: String): String {
        val parts = raw.split("/")
        if (parts.size == 2) {
            val num = parts[0].toDoubleOrNull() ?: return ""
            val den = parts[1].toDoubleOrNull() ?: return ""
            if (den > 0.0 && num > 0.0) {
                val fps = num / den
                return if (fps in 1.0..240.0) String.format(Locale.US, "%.2ffps", fps) else ""
            }
        }
        return ""
    }

    private fun saveToDownloads(context: Context, tempFile: File, fileName: String, mimeType: String): Uri? {
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
        }
        val savedUri = context.contentResolver.insert(MediaStore.Files.getContentUri("external"), values)
        savedUri?.let { dest ->
            context.contentResolver.openOutputStream(dest)?.use { out ->
                tempFile.inputStream().use { it.copyTo(out) }
            }
        }
        return savedUri
    }

    fun appendFilesToDownloads(
        context: Context,
        sources: List<SourceFile>,
        globalTitle: String,
        outputFileName: String,
        onProgress: ((progress: Float, etaText: String, elapsedMs: Long) -> Unit)? = null
    ): MuxOutcome {
        if (sources.size < 2) {
            return MuxOutcome(succeeded = false, message = "Add at least 2 files to use Join Parts Mode.")
        }
        val cleanBase = outputFileName.trim().removeSuffix(".mkv").removeSuffix(".MKV").ifBlank { "appended" }
        val finalName = "$cleanBase.mkv"
        val outFile = File(context.cacheDir, "${cleanBase}_${System.currentTimeMillis()}.mkv")

        val stagedFiles = mutableListOf<File>()
        try {
            var hasVideo = true
            var hasAudio = true
            var targetWidth = 0
            var targetHeight = 0

            sources.forEachIndexed { index, src ->
                val ext = src.name.substringAfterLast('.', "mkv").ifBlank { "mkv" }
                val staged = File(context.cacheDir, "append_part_${System.currentTimeMillis()}_$index.$ext")
                context.contentResolver.openInputStream(src.uri)?.use { input ->
                    staged.outputStream().use { output ->
                        input.copyTo(output)
                    }
                } ?: throw Exception("Could not read ${src.name}")
                stagedFiles.add(staged)

                val probe = FFprobeKit.getMediaInformation(staged.absolutePath).mediaInformation
                val vStream = probe?.streams?.firstOrNull { it.type == "video" }
                val aStream = probe?.streams?.firstOrNull { it.type == "audio" }
                if (vStream == null) hasVideo = false
                if (aStream == null) hasAudio = false
                if (index == 0 && vStream != null) {
                    val rawW = vStream.width?.toInt() ?: 1280
                    val rawH = vStream.height?.toInt() ?: 720
                    targetWidth = if (rawW % 2 == 0) rawW else rawW - 1
                    targetHeight = if (rawH % 2 == 0) rawH else rawH - 1
                }
            }

            if (!hasVideo && !hasAudio) {
                throw Exception("Selected files do not share common video or audio tracks.")
            }

            val cmd = mutableListOf("-y")
            stagedFiles.forEach { file ->
                cmd.addAll(listOf("-i", file.absolutePath))
            }

            val n = stagedFiles.size
            val filterBuilder = StringBuilder()

            if (hasVideo) {
                for (i in 0 until n) {
                    filterBuilder.append("[$i:v:0]scale=${targetWidth}:${targetHeight}:force_original_aspect_ratio=decrease,pad=${targetWidth}:${targetHeight}:(ow-iw)/2:(oh-ih)/2,setsar=1,fps=30,format=yuv420p[v$i];")
                }
            }
            if (hasAudio) {
                for (i in 0 until n) {
                    filterBuilder.append("[$i:a:0]aformat=sample_fmts=fltp:sample_rates=48000:channel_layouts=stereo,aresample=async=1:first_pts=0[a$i];")
                }
            }

            for (i in 0 until n) {
                if (hasVideo) filterBuilder.append("[v$i]")
                if (hasAudio) filterBuilder.append("[a$i]")
            }

            val vOutCount = if (hasVideo) 1 else 0
            val aOutCount = if (hasAudio) 1 else 0
            filterBuilder.append("concat=n=$n:v=$vOutCount:a=$aOutCount")
            if (hasVideo) filterBuilder.append("[outv]")
            if (hasAudio) filterBuilder.append("[outa]")

            cmd.addAll(listOf("-filter_complex", filterBuilder.toString()))

            if (hasVideo) {
                cmd.addAll(listOf("-map", "[outv]", "-c:v", "mpeg4", "-q:v", "3"))
            }
            if (hasAudio) {
                cmd.addAll(listOf("-map", "[outa]", "-c:a", "aac", "-b:a", "192k"))
            }

            if (globalTitle.isNotBlank()) {
                cmd.addAll(listOf("-metadata", "title=${globalTitle.trim()}"))
            }
            cmd.add(outFile.absolutePath)

            val totalDurMs = (sources.sumOf { it.durationSec } * 1000.0).toLong().coerceAtLeast(0L)
            val session = executeWithProgress(cmd.toTypedArray(), totalDurMs, onProgress)

            return when {
                ReturnCode.isSuccess(session.returnCode) -> {
                    val savedUri = saveToDownloads(context, outFile, finalName, "video/x-matroska")
                    outFile.delete()
                    MuxOutcome(
                        succeeded = true,
                        message = "Joined ${sources.size} parts seamlessly -> Downloads/$finalName",
                        outputUriString = savedUri?.toString().orEmpty(),
                        mimeType = "video/x-matroska"
                    )
                }
                ReturnCode.isCancel(session.returnCode) || cancelRequested -> {
                    outFile.delete()
                    MuxOutcome(succeeded = false, cancelled = true, message = "Join job cancelled")
                }
                else -> {
                    outFile.delete()
                    MuxOutcome(succeeded = false, message = extractFFmpegError(session.allLogsAsString))
                }
            }
        } catch (e: Exception) {
            outFile.delete()
            return if (cancelRequested) {
                MuxOutcome(succeeded = false, cancelled = true, message = "Join job cancelled")
            } else {
                MuxOutcome(succeeded = false, message = e.message ?: "Join failed")
            }
        } finally {
            stagedFiles.forEach { it.delete() }
        }
    }

    fun muxToDownloads(
        context: Context,
        sources: List<SourceFile>,
        activeTracks: List<MediaTrack>,
        attachments: List<AttachmentItem>,
        chapters: List<ChapterItem>,
        tags: List<TagEntry>,
        globalTitle: String,
        outputFileName: String,
        splitTimeSeconds: String,
        trimStart: String,
        trimEnd: String,
        useChapters: Boolean,
        outputContainer: OutputContainer = OutputContainer.MKV,
        splitMode: SplitMode = if (splitTimeSeconds.trim().toIntOrNull()?.let { it > 0 } == true) SplitMode.DURATION else SplitMode.NONE,
        keepAttachments: Boolean = true,
        keepTags: Boolean = true,
        onProgress: ((progress: Float, etaText: String, elapsedMs: Long) -> Unit)? = null
    ): MuxOutcome {
        val ext = outputContainer.ext
        val cleanBase = outputFileName.trim()
            .removeSuffix(".mkv").removeSuffix(".MKV")
            .removeSuffix(".mka").removeSuffix(".MKA")
            .removeSuffix(".webm").removeSuffix(".WEBM")
            .ifBlank { "output" }

        val effectiveTracks = if (outputContainer == OutputContainer.MKA) {
            activeTracks.filter { it.type != "video" }
        } else {
            activeTracks
        }
        if (effectiveTracks.isEmpty()) {
            return MuxOutcome(
                succeeded = false,
                message = "No compatible tracks selected for ${outputContainer.label}."
            )
        }

        val splitSec = splitTimeSeconds.trim().toIntOrNull()
        val splitTimesClean = splitTimeSeconds.split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .joinToString(",")

        val isSplitting = when (splitMode) {
            SplitMode.NONE -> false
            SplitMode.DURATION -> splitSec != null && splitSec > 0
            SplitMode.TIMESTAMPS -> splitTimesClean.isNotBlank()
        }

        val outPattern = if (isSplitting) {
            File(context.cacheDir, "${cleanBase}_part%03d.$ext").absolutePath
        } else {
            File(context.cacheDir, "${cleanBase}_${System.currentTimeMillis()}.$ext").absolutePath
        }

        val cmd = mutableListOf("-y")

        data class MappedInput(val inputArgIndex: Int, val track: MediaTrack)
        val mappedInputs = mutableListOf<MappedInput>()

        effectiveTracks.forEach { track ->
            val src = sources.find { it.id == track.sourceId } ?: return@forEach
            val argIdx = mappedInputs.size
            if (trimStart.isNotBlank()) {
                cmd.addAll(listOf("-ss", trimStart.trim()))
            }
            if (trimEnd.isNotBlank()) {
                cmd.addAll(listOf("-to", trimEnd.trim()))
            }
            if (track.delayMs != 0L) {
                val offsetSec = String.format(Locale.US, "%.3f", track.delayMs / 1000.0)
                cmd.addAll(listOf("-itsoffset", offsetSec))
            }
            if (track.stretchFactor.isNotBlank()) {
                cmd.addAll(listOf("-itsscale", track.stretchFactor.trim()))
            }
            cmd.addAll(listOf("-i", FFmpegKitConfig.getSafParameterForRead(context, src.uri)))
            mappedInputs.add(MappedInput(argIdx, track))
        }

        var chapterTempFile: File? = null
        val chapterInputIdx = if (useChapters && chapters.isNotEmpty() && outputContainer != OutputContainer.WEBM) {
            val metaFile = File(context.cacheDir, "chapters_${System.currentTimeMillis()}.txt")
            val metaText = buildString {
                appendLine(";FFMETADATA1")
                chapters.sortedBy { it.startMs }.forEach { ch ->
                    appendLine("[CHAPTER]")
                    appendLine("TIMEBASE=1/1000")
                    appendLine("START=${ch.startMs}")
                    appendLine("END=${ch.endMs.coerceAtLeast(ch.startMs + 1)}")
                    appendLine("title=${ch.title}")
                }
            }
            metaFile.writeText(metaText)
            chapterTempFile = metaFile
            val idx = mappedInputs.size
            cmd.addAll(listOf("-f", "ffmetadata", "-i", metaFile.absolutePath))
            idx
        } else if (useChapters && sources.isNotEmpty() && outputContainer != OutputContainer.WEBM) {
            val idx = mappedInputs.size
            cmd.addAll(listOf("-i", FFmpegKitConfig.getSafParameterForRead(context, sources.first().uri)))
            idx
        } else -1

        mappedInputs.forEachIndexed { outIdx, mapped ->
            val track = mapped.track
            cmd.addAll(listOf("-map", "${mapped.inputArgIndex}:${track.streamIndex}"))

            if (track.language.isNotBlank()) {
                cmd.addAll(listOf("-metadata:s:$outIdx", "language=${track.language.trim()}"))
            }
            if (track.title.isNotBlank()) {
                cmd.addAll(listOf("-metadata:s:$outIdx", "title=${track.title.trim()}"))
            }
            if (track.type == "video" && track.aspectRatio.isNotBlank()) {
                cmd.addAll(listOf("-aspect:$outIdx", track.aspectRatio.trim()))
            }
            if (track.type == "video" && track.rotation.isNotBlank()) {
                cmd.addAll(listOf("-metadata:s:$outIdx", "rotate=${track.rotation.trim()}"))
            }

            val flags = listOfNotNull(
                if (track.isDefault) "default" else null,
                if (track.isForced) "forced" else null,
                if (track.isHearingImpaired) "hearing_impaired" else null,
                if (track.isVisualImpaired) "visual_impaired" else null,
                if (track.isCommentary) "comment" else null,
                if (track.isOriginal) "original" else null
            )
            cmd.addAll(listOf("-disposition:$outIdx", if (flags.isEmpty()) "0" else flags.joinToString("+")))
        }

        if (chapterInputIdx >= 0) {
            cmd.addAll(listOf("-map_chapters", "$chapterInputIdx"))
        } else {
            cmd.addAll(listOf("-map_chapters", "-1"))
        }

        if (keepAttachments && outputContainer != OutputContainer.WEBM) {
            attachments.forEachIndexed { attIdx, att ->
                val safAtt = FFmpegKitConfig.getSafParameterForRead(context, att.uri)
                cmd.addAll(listOf("-attach", safAtt))
                cmd.addAll(listOf("-metadata:s:t:$attIdx", "mimetype=${att.mimeType}"))
                cmd.addAll(listOf("-metadata:s:t:$attIdx", "filename=${att.name}"))
            }
        }

        if (!keepTags) {
            cmd.addAll(listOf("-map_metadata", "-1"))
        } else {
            tags.forEach { tag ->
                if (tag.key.isNotBlank() && tag.value.isNotBlank()) {
                    cmd.addAll(listOf("-metadata", "${tag.key.trim()}=${tag.value.trim()}"))
                }
            }
        }

        if (globalTitle.isNotBlank()) {
            cmd.addAll(listOf("-metadata", "title=${globalTitle.trim()}"))
        }

        cmd.addAll(listOf("-c", "copy"))

        if (isSplitting) {
            cmd.addAll(listOf("-f", "segment"))
            if (splitMode == SplitMode.TIMESTAMPS) {
                cmd.addAll(listOf("-segment_times", splitTimesClean))
            } else {
                cmd.addAll(listOf("-segment_time", "$splitSec"))
            }
            cmd.addAll(listOf("-reset_timestamps", "1", outPattern))
        } else {
            cmd.add(outPattern)
        }

        val expectedMs = estimateMuxDurationMs(sources, effectiveTracks, trimStart, trimEnd)
        val session = executeWithProgress(cmd.toTypedArray(), expectedMs, onProgress)
        chapterTempFile?.delete()

        return when {
            ReturnCode.isSuccess(session.returnCode) -> {
                if (isSplitting) {
                    val parts = context.cacheDir.listFiles { f ->
                        f.name.startsWith("${cleanBase}_part") && f.name.endsWith(".$ext")
                    }?.sortedBy { it.name } ?: emptyList()

                    var firstUri = ""
                    parts.forEachIndexed { idx, part ->
                        val saved = saveToDownloads(context, part, part.name, outputContainer.mime)
                        if (idx == 0 && saved != null) firstUri = saved.toString()
                        part.delete()
                    }
                    MuxOutcome(
                        succeeded = true,
                        message = "Saved ${parts.size} split part(s) to Downloads",
                        outputUriString = firstUri,
                        mimeType = outputContainer.mime
                    )
                } else {
                    val outFile = File(outPattern)
                    val finalName = "$cleanBase.$ext"
                    val saved = saveToDownloads(context, outFile, finalName, outputContainer.mime)
                    outFile.delete()
                    MuxOutcome(
                        succeeded = true,
                        message = "Saved to Downloads: $finalName",
                        outputUriString = saved?.toString().orEmpty(),
                        mimeType = outputContainer.mime
                    )
                }
            }
            ReturnCode.isCancel(session.returnCode) || cancelRequested -> {
                if (isSplitting) {
                    context.cacheDir.listFiles { f ->
                        f.name.startsWith("${cleanBase}_part") && f.name.endsWith(".$ext")
                    }?.forEach { it.delete() }
                } else {
                    File(outPattern).delete()
                }
                MuxOutcome(succeeded = false, cancelled = true, message = "Job cancelled")
            }
            else -> {
                File(outPattern).delete()
                MuxOutcome(succeeded = false, message = extractFFmpegError(session.allLogsAsString))
            }
        }
    }

    fun applyHeaderEditsToDownloads(
        context: Context,
        source: SourceFile,
        editedTracks: List<MediaTrack>,
        segmentTitle: String,
        outputFileName: String,
        onProgress: ((progress: Float, etaText: String, elapsedMs: Long) -> Unit)? = null
    ): MuxOutcome {
        val cleanBase = outputFileName.trim().removeSuffix(".mkv").removeSuffix(".MKV").ifBlank {
            "${source.name.substringBeforeLast('.')}_headers"
        }
        val finalName = "$cleanBase.mkv"
        val outFile = File(context.cacheDir, "${cleanBase}_${System.currentTimeMillis()}.mkv")
        val safIn = FFmpegKitConfig.getSafParameterForRead(context, source.uri)

        val cmd = mutableListOf("-y", "-i", safIn)

        editedTracks.forEachIndexed { outIdx, track ->
            cmd.addAll(listOf("-map", "0:${track.streamIndex}"))
            if (track.language.isNotBlank()) {
                cmd.addAll(listOf("-metadata:s:$outIdx", "language=${track.language.trim()}"))
            }
            cmd.addAll(listOf("-metadata:s:$outIdx", "title=${track.title.trim()}"))
            if (track.type == "video" && track.aspectRatio.isNotBlank()) {
                cmd.addAll(listOf("-aspect:$outIdx", track.aspectRatio.trim()))
            }
            if (track.type == "video" && track.rotation.isNotBlank()) {
                cmd.addAll(listOf("-metadata:s:$outIdx", "rotate=${track.rotation.trim()}"))
            }
            val flags = listOfNotNull(
                if (track.isDefault) "default" else null,
                if (track.isForced) "forced" else null,
                if (track.isHearingImpaired) "hearing_impaired" else null,
                if (track.isVisualImpaired) "visual_impaired" else null,
                if (track.isCommentary) "comment" else null,
                if (track.isOriginal) "original" else null
            )
            cmd.addAll(listOf("-disposition:$outIdx", if (flags.isEmpty()) "0" else flags.joinToString("+")))
        }

        // Preserve any embedded attachments and chapters untouched
        cmd.addAll(listOf("-map", "0:t?", "-map_chapters", "0"))
        cmd.addAll(listOf("-metadata", "title=${segmentTitle.trim()}"))
        cmd.addAll(listOf("-c", "copy", outFile.absolutePath))

        val expectedMs = (source.durationSec * 1000.0).toLong().coerceAtLeast(0L)
        val session = executeWithProgress(cmd.toTypedArray(), expectedMs, onProgress)
        return when {
            ReturnCode.isSuccess(session.returnCode) -> {
                val saved = saveToDownloads(context, outFile, finalName, "video/x-matroska")
                outFile.delete()
                MuxOutcome(
                    succeeded = true,
                    message = "Header edits saved -> Downloads/$finalName",
                    outputUriString = saved?.toString().orEmpty(),
                    mimeType = "video/x-matroska"
                )
            }
            ReturnCode.isCancel(session.returnCode) || cancelRequested -> {
                outFile.delete()
                MuxOutcome(succeeded = false, cancelled = true, message = "Header edit cancelled")
            }
            else -> {
                outFile.delete()
                MuxOutcome(succeeded = false, message = extractFFmpegError(session.allLogsAsString))
            }
        }
    }

    fun runMuxJob(
        context: Context,
        job: MuxJob,
        onProgress: ((progress: Float, etaText: String, elapsedMs: Long) -> Unit)? = null
    ): MuxOutcome {
        return if (job.isAppendMode) {
            appendFilesToDownloads(
                context = context,
                sources = job.sources,
                globalTitle = job.globalTitle,
                outputFileName = job.outputFileName,
                onProgress = onProgress
            )
        } else {
            muxToDownloads(
                context = context,
                sources = job.sources,
                activeTracks = job.activeTracks,
                attachments = job.attachments,
                chapters = job.chapters,
                tags = job.tags,
                globalTitle = job.globalTitle,
                outputFileName = job.outputFileName,
                splitTimeSeconds = job.splitValue,
                trimStart = job.trimStart,
                trimEnd = job.trimEnd,
                useChapters = job.keepChapters,
                outputContainer = job.outputContainer,
                splitMode = job.splitMode,
                keepAttachments = job.keepAttachments,
                keepTags = job.keepTags,
                onProgress = onProgress
            )
        }
    }

    fun extractTrackToDownloads(
        context: Context,
        source: SourceFile,
        track: MediaTrack
    ): Result<String> {
        val ext = when (track.codec.lowercase()) {
            "subrip", "srt" -> "srt"
            "ass", "ssa" -> "ass"
            "hdmv_pgs_subtitle" -> "sup"
            "webvtt" -> "vtt"
            "aac" -> "aac"
            "ac3" -> "ac3"
            "eac3" -> "eac3"
            "dts" -> "dts"
            "flac" -> "flac"
            "opus" -> "opus"
            "vorbis" -> "ogg"
            "mp3" -> "mp3"
            else -> "mka"
        }

        val base = source.name.substringBeforeLast('.')
        val outName = "${base}_track${track.streamIndex}_${track.language}.$ext"
        val tempOut = File(context.cacheDir, outName)
        val safIn = FFmpegKitConfig.getSafParameterForRead(context, source.uri)

        val cmd = arrayOf("-y", "-i", safIn, "-map", "0:${track.streamIndex}", "-c", "copy", tempOut.absolutePath)
        val session = FFmpegKit.executeWithArguments(cmd)

        return if (ReturnCode.isSuccess(session.returnCode)) {
            saveToDownloads(context, tempOut, outName, "application/octet-stream")
            tempOut.delete()
            Result.success("Extracted to Downloads: $outName")
        } else {
            tempOut.delete()
            Result.failure(Exception(extractFFmpegError(session.allLogsAsString)))
        }
    }

    private fun extractFFmpegError(allLogs: String?): String {
        val logs = allLogs ?: return "Unknown FFmpeg error"
        return logs.lines().lastOrNull {
            it.contains("Error", true) ||
                it.contains("Invalid", true) ||
                it.contains("Unknown", true) ||
                it.contains("No such", true) ||
                it.contains("matches no streams", true)
        }?.trim() ?: logs.lines().lastOrNull { it.isNotBlank() }?.trim() ?: "FFmpeg processing failed"
    }
}
