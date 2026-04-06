package com.example.nchat.domain.crypto

/**
 * Payload wrapper for encrypted message content.
 * When encryption is not active, content is plaintext and isEncrypted = false.
 */
data class EncryptedPayload(
    val content: String,
    val isEncrypted: Boolean = false,
    val keyId: String? = null,
    val iv: String? = null
)

/**
 * Pre-key bundle for Signal Protocol key exchange.
 * // TODO:ENCRYPTION - Implement with actual Signal Protocol fields
 */
data class PreKeyBundle(
    val registrationId: Int = 0,
    val deviceId: Int = 0,
    val preKeyId: Int = 0,
    val preKeyPublic: ByteArray? = null,
    val signedPreKeyId: Int = 0,
    val signedPreKeyPublic: ByteArray? = null,
    val signedPreKeySignature: ByteArray? = null,
    val identityKey: ByteArray? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as PreKeyBundle
        return registrationId == other.registrationId && deviceId == other.deviceId
    }

    override fun hashCode(): Int {
        var result = registrationId
        result = 31 * result + deviceId
        return result
    }
}
