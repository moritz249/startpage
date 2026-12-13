package mono.sync

import dev.whyoleg.cryptography.CryptographyProvider
import dev.whyoleg.cryptography.algorithms.AES
import dev.whyoleg.cryptography.algorithms.SHA256
import kotlin.io.encoding.Base64

/** Server ID and AES key derived from a code (docs/sync-format.md, section 2). */
class SyncKeys(
    /** SHA-256 of `mono-id:<code>`, 64 lowercase hex characters. */
    val id: String,
    /** SHA-256 of `mono-key:<code>`, 32 bytes, used as AES-256-GCM key. */
    val key: ByteArray,
) {
    companion object {
        fun derive(code: String): SyncKeys = SyncKeys(
            id = sha256("mono-id:$code").toHex(),
            key = sha256("mono-key:$code"),
        )

        private fun sha256(text: String): ByteArray =
            CryptographyProvider.Default.get(SHA256).hasher().hashBlocking(text.encodeToByteArray())

        private fun ByteArray.toHex(): String = joinToString("") { (it.toInt() and 0xff).toString(16).padStart(2, '0') }
    }
}

class SyncDecryptException(cause: Throwable) : Exception("Sync data could not be decrypted", cause)

/**
 * AES-256-GCM as the web app does it (docs/sync-format.md, section 3):
 * `base64(IV[12] ‖ ciphertext ‖ tag[16])`, a new random IV every time, no additional data.
 */
object SyncCrypto {
    private val aes get() = CryptographyProvider.Default.get(AES.GCM)

    private fun cipher(key: ByteArray) =
        aes.keyDecoder().decodeFromByteArrayBlocking(AES.Key.Format.RAW, key).cipher()

    fun encrypt(key: ByteArray, text: String): String =
        Base64.Default.encode(cipher(key).encryptBlocking(text.encodeToByteArray()))

    fun decrypt(key: ByteArray, data: String): String = try {
        cipher(key).decryptBlocking(Base64.Default.decode(data)).decodeToString(throwOnInvalidSequence = true)
    } catch (e: Exception) {
        throw SyncDecryptException(e)
    }
}
