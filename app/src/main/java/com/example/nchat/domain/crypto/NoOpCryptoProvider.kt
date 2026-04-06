package com.example.nchat.domain.crypto

import javax.inject.Inject

/**
 * No-operation crypto provider that passes messages through as plaintext.
 * Used until Signal Double Ratchet E2E encryption phase is implemented.
 *
 * // TODO:ENCRYPTION - Replace this with SignalCryptoProvider:
 * // 1. Implement using libsignal-client (official Signal library)
 * // 2. Use OMEMO (XEP-0384) on XMPP for key exchange
 * // 3. Swap the Hilt binding in AppModule from NoOpCryptoProvider to SignalCryptoProvider
 * // 4. All message encryption/decryption happens BEFORE sending to XMPP and AFTER receiving
 */
class NoOpCryptoProvider @Inject constructor() : CryptoProvider {

    override suspend fun encryptMessage(plaintext: String, recipientId: String): EncryptedPayload {
        return EncryptedPayload(content = plaintext, isEncrypted = false)
    }

    override suspend fun decryptMessage(payload: EncryptedPayload, senderId: String): String {
        return payload.content
    }

    override suspend fun initSession(userId: String, preKeyBundle: PreKeyBundle) {
        // TODO:ENCRYPTION - Implement X3DH key agreement with the user's pre-key bundle
    }

    override suspend fun generatePreKeyBundle(): PreKeyBundle {
        // TODO:ENCRYPTION - Generate real Signal Protocol pre-keys
        return PreKeyBundle()
    }
}
