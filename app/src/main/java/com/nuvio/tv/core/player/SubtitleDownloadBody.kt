package com.nuvio.tv.core.player

import okhttp3.ResponseBody
import okio.Buffer
import okio.ByteString.Companion.decodeHex
import java.io.IOException
import java.util.zip.ZipInputStream

/**
 * Reads a downloaded subtitle as text. Some addons serve a ZIP holding a single subtitle under a subtitle
 * URL and MIME type, so the body is recognised by its signature and the subtitle is extracted in memory.
 */
internal object SubtitleDownloadBody {
    private val zipHeader = "504b0304".decodeHex()
    private val emptyZipHeader = "504b0506".decodeHex()
    private val unsupportedArchiveHeaders = listOf("526172211a07".decodeHex(), "377abcaf271c".decodeHex())
    private val textExtensions = setOf("srt", "vtt", "webvtt", "ass", "ssa", "ttml", "dfxp")
    private const val MAX_ARCHIVE_BYTES = 8 * 1024 * 1024
    private const val MAX_ARCHIVE_ENTRIES = 256

    fun decode(body: ResponseBody, languageHint: String?, maxBytes: Int? = null): String {
        val source = body.source()
        if (unsupportedArchiveHeaders.any { source.rangeEquals(0, it) }) {
            throw IOException("Subtitle is in an unsupported archive format (RAR or 7z)")
        }
        val zipped = source.rangeEquals(0, zipHeader) || source.rangeEquals(0, emptyZipHeader)
        val archiveLimit = minOf(maxBytes ?: MAX_ARCHIVE_BYTES, MAX_ARCHIVE_BYTES)
        val limit = if (zipped) archiveLimit else maxBytes
        if (limit != null && source.request(limit.toLong() + 1)) {
            throw IOException("Subtitle response exceeded $limit bytes")
        }
        val bytes = body.bytes()
        val subtitle = if (zipped) extractSubtitle(bytes, archiveLimit) else bytes
        return SubtitleCharsetDetector.decode(subtitle, languageHint = languageHint)
    }

    private fun extractSubtitle(archive: ByteArray, limit: Int): ByteArray {
        var subtitle: ByteArray? = null
        var entries = 0
        var expandedBytes = 0
        val chunk = ByteArray(DEFAULT_BUFFER_SIZE)
        // Legacy ZIP names may use a local code page. Only the ASCII extension matters here.
        ZipInputStream(archive.inputStream(), Charsets.ISO_8859_1).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                if (++entries > MAX_ARCHIVE_ENTRIES) throw IOException("Too many entries in subtitle ZIP")
                val path = entry.name.replace('\\', '/')
                val isSubtitle = !entry.isDirectory && !path.substringAfterLast('/').startsWith("._") &&
                    "__MACOSX" !in path.split('/') && path.substringAfterLast('.', "").lowercase() in textExtensions
                if (isSubtitle && subtitle != null) throw IOException("Multiple subtitles in ZIP")
                val output = if (isSubtitle) Buffer() else null
                // Reading skipped entries explicitly also bounds work spent inflating attachments.
                while (true) {
                    val count = zip.read(chunk)
                    if (count < 0) break
                    expandedBytes += count
                    if (expandedBytes > MAX_ARCHIVE_BYTES) throw IOException("Subtitle ZIP exceeds expansion limit")
                    if (output != null) {
                        if (output.size + count > limit) throw IOException("Subtitle exceeds $limit bytes")
                        output.write(chunk, 0, count)
                    }
                }
                if (output != null) subtitle = output.readByteArray()
            }
        }
        return subtitle ?: throw IOException("No supported subtitle in ZIP")
    }
}
