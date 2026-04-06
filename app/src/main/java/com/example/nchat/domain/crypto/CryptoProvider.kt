package com.example.nchat.domain.crypto

/**
 * Abstraction for message encryption/decryption.
 * Currently uses NoOpCryptoProvider (plaintext passthrough).
 *
 * // TODO:ENCRYPTION - Replace with SignalCryptoProvider when implementing
 * Signal Double Ratchet E2E encryption via libsignal-client.
 * Use OMEMO (XEP-0384) for XMPP key exchange.
 *
 * All message content MUST flow through this interface before being sent
 * to XMPP and after being received from XMPP. This ensures the encryption
 * swap is seamless — just change the Hilt binding.
 */
interface CryptoProvider {

    /**
     * Encrypt a plaintext message for a specific recipient.
     * @param plaintext The message content to encrypt
     * @param recipientId The JID or user ID of the recipient
     * @return EncryptedPayload containing the (encrypted) content
     */
    suspend fun encryptMessage(plaintext: String, recipientId: String): EncryptedPayload

    /**
     * Decrypt an incoming encrypted message.
     * @param payload The encrypted payload received
     * @param senderId The JID or user ID of the sender
     * @return Decrypted plaintext content
     */
    suspend fun decryptMessage(payload: EncryptedPayload, senderId: String): String

    /**
     * Initialize a new encryption session with a user.
     * // TODO:ENCRYPTION - Implement X3DH key agreement
     * @param userId The user to establish a session with
     * @param preKeyBundle The user's pre-key bundle for key exchange
     */
    suspend fun initSession(userId: String, preKeyBundle: PreKeyBundle)

    /**
     * Generate a pre-key bundle for this device.
     * // TODO:ENCRYPTION - Generate real Signal Protocol keys
     * @return Pre-key bundle to publish to the server
     */
    suspend fun generatePreKeyBundle(): PreKeyBundle
}
