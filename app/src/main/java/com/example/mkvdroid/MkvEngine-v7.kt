package com.example.mkvdroid

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import com.arthenica.ffmpegkit.FFmpegKit
import com.arthenica.ffmpegkit.FFmpegKitConfig
import com.arthenica.ffmpegkit.FFprobeKit
import com.arthenica.ffmpegkit.ReturnCode
import java.io.File
import java.util.Locale
import java.util.UUID

data class SourceFile(
    val id: String = UUID.randomUUID().toString(),
    val uri: Uri,
    val name: String,
    val colorIndex: Int,
    val durationSec: Double = 0.0,
    val formatName: String = ""
)

data class AttachmentItem(
    val id: String = UUID.randomUUID().toString(),
    val uri: Uri,
    val name: String,
    val mimeType: String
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
    val aspectRatio: String = "",
    val rotation: String = "",
    val isDefault: Boolean = false,
    val isForced: Boolean = false,
    val isHearingImpaired: Boolean = false,
    val isCommentary: Boolean = false,
    val isOriginal: Boolean = false,
    val selected: Boolean = true
)

data class InspectResult(
    val sources: List<SourceFile>,
    val tracks: List<MediaTrack>,
    val chapters: List<ChapterItem>,
    val tags: List<TagEntry>,
    val rawSummary: String
)

object MkvEngine {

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

    fun inspectFiles(
        context: Context,
        uris: List<Uri>,
        startCount: Int
    ): InspectResult {
        val newSources = mutableListOf<SourceFile>()
        val newTracks = mutableListOf<MediaTrack>()
        val foundChapters = mutableListOf<ChapterItem>()
        val foundTags = mutableListOf<TagEntry>()
        val summaryBuilder = StringBuilder()

        for (uri in uris) {
            val currentIdx = startCount + newSources.size
            val fileName = resolveDisplayName(context, uri, "File_${currentIdx + 1}")
            val safPath = FFmpegKitConfig.getSafParameterForRead(context, uri)
            val info = FFprobeKit.getMediaInformation(safPath).mediaInformation

            val durSec = info?.duration?.toDoubleOrNull() ?: 0.0
            val fmt = info?.format ?: "unknown"
            val src = SourceFile(
                uri = uri,
                name = fileName,
                colorIndex = currentIdx,
                durationSec = durSec,
                formatName = fmt
            )

            summaryBuilder.appendLine("=== $fileName ===")
            summaryBuilder.appendLine("Container: $fmt | Duration: ${formatTimestamp((durSec * 1000).toLong())}")

            if (startCount == 0 && newSources.isEmpty()) {
                info?.tags?.let { tagObj ->
                    val keys = tagObj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val v = tagObj.optString(k, "")
                        if (k.isNotBlank() && v.isNotBlank() && !k.equals("encoder", true)) {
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

                val extraInfo = when (type) {
                    "video" -> {
                        val w = stream.width ?: 0
                        val h = stream.height ?: 0
                        if (w > 0 && h > 0) "${w}x${h}" else ""
                    }
                    "audio" -> {
                        val sr = stream.sampleRate ?: ""
                        val layout = stream.channelLayout ?: ""
                        listOf(layout, if (sr.isNotBlank()) "${sr}Hz" else "").filter { it.isNotBlank() }.joinToString(" ")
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
                    language = lang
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
            rawSummary = summaryBuilder.toString().trim()
        )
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
        outputFileName: String
    ): Result<String> {
        if (sources.size < 2) {
            return Result.failure(Exception("Add at least 2 files to use Append Mode."))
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

            // Use MPEG-4 Part 2 (mpeg4) + native AAC so FFmpegKit builds without GPL libx264 still succeed cleanly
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

            val session = FFmpegKit.executeWithArguments(cmd.toTypedArray())

            return if (ReturnCode.isSuccess(session.returnCode)) {
                saveToDownloads(context, outFile, finalName, "video/x-matroska")
                outFile.delete()
                Result.success("Joined ${sources.size} parts seamlessly -> Downloads/$finalName")
            } else {
                outFile.delete()
                val allLogs = session.allLogsAsString ?: ""
                val specificErr = allLogs.lines()
                    .lastOrNull {
                        it.contains("Error", true) ||
                        it.contains("Invalid", true) ||
                        it.contains("Unknown", true) ||
                        it.contains("No such", true) ||
                        it.contains("matches no streams", true)
                    } ?: allLogs.lines().lastOrNull { it.isNotBlank() } ?: "Unknown FFmpeg error"
                Result.failure(Exception(specificErr.trim()))
            }
        } catch (e: Exception) {
            outFile.delete()
            return Result.failure(e)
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
        useChapters: Boolean
    ): Result<String> {
        val cleanBase = outputFileName.trim().removeSuffix(".mkv").removeSuffix(".MKV").ifBlank { "output" }
        val splitSec = splitTimeSeconds.trim().toIntOrNull()
        val isSplitting = splitSec != null && splitSec > 0

        val outPattern = if (isSplitting) {
            File(context.cacheDir, "${cleanBase}_part%03d.mkv").absolutePath
        } else {
            File(context.cacheDir, "${cleanBase}_${System.currentTimeMillis()}.mkv").absolutePath
        }

        val cmd = mutableListOf("-y")

        data class MappedInput(val inputArgIndex: Int, val track: MediaTrack)
        val mappedInputs = mutableListOf<MappedInput>()

        activeTracks.forEach { track ->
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
            cmd.addAll(listOf("-i", FFmpegKitConfig.getSafParameterForRead(context, src.uri)))
            mappedInputs.add(MappedInput(argIdx, track))
        }

        var chapterTempFile: File? = null
        val chapterInputIdx = if (useChapters && chapters.isNotEmpty()) {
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
        } else if (useChapters && sources.isNotEmpty()) {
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

        attachments.forEachIndexed { attIdx, att ->
            val safAtt = FFmpegKitConfig.getSafParameterForRead(context, att.uri)
            cmd.addAll(listOf("-attach", safAtt))
            cmd.addAll(listOf("-metadata:s:t:$attIdx", "mimetype=${att.mimeType}"))
            cmd.addAll(listOf("-metadata:s:t:$attIdx", "filename=${att.name}"))
        }

        tags.forEach { tag ->
            if (tag.key.isNotBlank() && tag.value.isNotBlank()) {
                cmd.addAll(listOf("-metadata", "${tag.key.trim()}=${tag.value.trim()}"))
            }
        }

        if (globalTitle.isNotBlank()) {
            cmd.addAll(listOf("-metadata", "title=${globalTitle.trim()}"))
        }

        cmd.addAll(listOf("-c", "copy"))

        if (isSplitting) {
            cmd.addAll(listOf("-f", "segment", "-segment_time", "$splitSec", "-reset_timestamps", "1", outPattern))
        } else {
            cmd.add(outPattern)
        }

        val session = FFmpegKit.executeWithArguments(cmd.toTypedArray())
        chapterTempFile?.delete()

        return if (ReturnCode.isSuccess(session.returnCode)) {
            if (isSplitting) {
                val parts = context.cacheDir.listFiles { f ->
                    f.name.startsWith("${cleanBase}_part") && f.name.endsWith(".mkv")
                }?.sortedBy { it.name } ?: emptyList()

                parts.forEach { part ->
                    saveToDownloads(context, part, part.name, "video/x-matroska")
                    part.delete()
                }
                Result.success("Saved ${parts.size} split part(s) to Downloads")
            } else {
                val outFile = File(outPattern)
                val finalName = "$cleanBase.mkv"
                saveToDownloads(context, outFile, finalName, "video/x-matroska")
                outFile.delete()
                Result.success("Saved to Downloads: $finalName")
            }
        } else {
            File(outPattern).delete()
            Result.failure(Exception(session.failStackTrace?.lines()?.firstOrNull() ?: "Multiplexing failed"))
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
            Result.failure(Exception(session.failStackTrace?.lines()?.firstOrNull() ?: "Extraction failed"))
        }
    }
}
