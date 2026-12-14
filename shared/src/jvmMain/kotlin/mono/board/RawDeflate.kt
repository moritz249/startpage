package mono.board

import java.io.ByteArrayOutputStream
import java.util.zip.Deflater
import java.util.zip.Inflater

/**
 * Raw deflate (RFC 1951, no zlib header) on the JVM and Android, as `CompressionStream('deflate-raw')` in the web app.
 * Passed to [TaskLink.link] and [TaskLink.unpack].
 */
object RawDeflate {
    fun deflate(data: ByteArray): ByteArray {
        val d = Deflater(Deflater.BEST_COMPRESSION, true)
        try {
            d.setInput(data)
            d.finish()
            val out = ByteArrayOutputStream()
            val buf = ByteArray(4096)
            while (!d.finished()) out.write(buf, 0, d.deflate(buf))
            return out.toByteArray()
        } finally {
            d.end()
        }
    }

    /** Stops at [MAX] bytes, so a hostile link can't fill the memory. */
    fun inflate(data: ByteArray): ByteArray {
        val i = Inflater(true)
        try {
            i.setInput(data)
            val out = ByteArrayOutputStream()
            val buf = ByteArray(4096)
            while (!i.finished()) {
                val n = i.inflate(buf)
                if (n == 0 && (i.needsInput() || i.needsDictionary())) break
                out.write(buf, 0, n)
                require(out.size() <= MAX) { "task link too large" }
            }
            return out.toByteArray()
        } finally {
            i.end()
        }
    }

    const val MAX = 1 shl 20
}
