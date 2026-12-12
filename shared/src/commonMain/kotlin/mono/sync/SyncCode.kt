package mono.sync

import dev.whyoleg.cryptography.random.CryptographyRandom
import kotlin.random.Random

/** The sync code: 26 characters of lowercase Crockford Base32 (docs/sync-format.md, section 1). */
object SyncCode {
    const val ALPHABET = "0123456789abcdefghjkmnpqrstvwxyz"
    const val LENGTH = 26
    const val APP_URL = "https://moritz249.github.io/startpage/"
    private const val LINK_MARK = "#sync="

    /** A new random code (lower 5 bits of 26 random bytes, about 130 bits). */
    fun generate(random: Random = CryptographyRandom): String =
        random.nextBytes(LENGTH).joinToString("") { ALPHABET[it.toInt() and 31].toString() }

    /** Lowercase, `o`→`0`, `i`/`l`→`1`, `u`→`v`, then everything outside the alphabet is dropped. */
    fun normalize(input: String): String = input.lowercase()
        .replace('o', '0').replace('i', '1').replace('l', '1').replace('u', 'v')
        .filter { it in ALPHABET }

    /** Code from typed input, a pasted code or a whole link (`…#sync=<code>`); null if it isn't a valid code. */
    fun parse(input: String): String? {
        val raw = if (LINK_MARK in input) input.substringAfter(LINK_MARK) else input
        return normalize(raw).takeIf { it.length == LENGTH }
    }

    /** Display form in groups of four: `0123 4567 … rs`. */
    fun format(code: String): String = code.chunked(4).joinToString(" ")

    /** Link for the QR code; the part after `#` never reaches a server. */
    fun link(code: String): String = APP_URL + LINK_MARK + code
}
