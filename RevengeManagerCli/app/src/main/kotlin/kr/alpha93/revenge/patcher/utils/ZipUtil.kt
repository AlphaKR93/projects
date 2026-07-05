package kr.alpha93.revenge.patcher.utils

import org.apache.commons.compress.archivers.zip.ZipArchiveEntry
import org.apache.commons.compress.archivers.zip.ZipArchiveOutputStream
import org.apache.commons.compress.archivers.zip.ZipFile
import java.io.File
import java.io.InputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import kotlin.collections.iterator

object ZipUtil {
    /** Read a single entry's bytes from an apk, or null if it doesn't exist. */
    fun readEntry(apk: File, entryName: String): ByteArray? =
        ZipFile.builder().setFile(apk).get().use { zip ->
            zip.getEntry(entryName)?.let(zip::getInputStream)?.use(InputStream::readBytes)
        }

    fun entryNames(apk: File): Set<String> =
        ZipFile.builder().setFile(apk).get().use { zip ->
            zip.entries.asSequence().map { it.name }.toSet()
        }

    /**
     * Replace (or add) a single entry in an apk, rewriting the whole archive.
     * Untouched entries are raw-copied without recompression.
     * @param alignment if > 0, entry is stored uncompressed with this byte alignment (e.g. resources.arsc zipalign).
     */
    fun replaceEntry(
        apk: File,
        entryName: String,
        data: ByteArray,
        alignment: Int = 0,
    ) {
        val tempFile = File.createTempFile(apk.name, ".tmp", apk.parentFile)

        ZipFile.builder().setFile(apk).get().use { src ->
            ZipArchiveOutputStream(tempFile).use { out ->
                for (entry in src.entries) {
                    if (entry.name == entryName) continue
                    out.addRawArchiveEntry(entry, src.getRawInputStream(entry))
                }

                val newEntry = ZipArchiveEntry(entryName)
                if (alignment > 0) {
                    newEntry.method = ZipEntry.STORED
                    newEntry.size = data.size.toLong()
                    newEntry.crc = CRC32().apply { update(data) }.value
                    newEntry.setAlignment(alignment)
                } else {
                    newEntry.method = ZipEntry.DEFLATED
                }

                out.putArchiveEntry(newEntry)
                out.write(data)
                out.closeArchiveEntry()
            }
        }

        Files.move(tempFile.toPath(), apk.toPath(), StandardCopyOption.REPLACE_EXISTING)
    }
}
