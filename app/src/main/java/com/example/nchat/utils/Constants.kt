package com.example.nchat.utils

/**
 * Application-wide constants.
 *
 * LOCAL TESTING SETUP:
 *  - Emulator  → SERVER_HOST = "10.0.2.2"   (maps to your PC's 127.0.0.1)
 *  - Real device → SERVER_HOST = "192.168.x.x" (your PC's LAN IP)
 *
 * Run the NChat server first:  docker compose up -d
 * (from C:\Work\AndroidP\NChat Server)
 */
object Constants {

    /** Production mode — server must be running. */
    const val DEMO_MODE = false

    /**
     * Trust self-signed TLS certificates for XMPP (Prosody local dev).
     * Set to false in production when using a real CA-signed cert.
     */
    const val TRUST_ALL_CERTS = true

    // ── Local development server ──────────────────────────────────────────────
    // Real device on the same WiFi → use your PC's LAN IP.
    // Find it by running: ipconfig   (look for IPv4 Address under your WiFi adapter)
    // Emulator → change this back to "10.0.2.2"
    private const val SERVER_HOST = "192.168.8.7"

    // REST API  (Node.js Express on port 8080, no TLS locally)
    const val API_BASE_URL = "http://$SERVER_HOST:8080/api/"

    // XMPP Server  (Prosody on port 5222, domain matches server's XMPP_DOMAIN in .env)
    const val XMPP_HOST   = SERVER_HOST
    const val XMPP_DOMAIN = "nchat.local"
    const val XMPP_PORT   = 5222

    // Deep Links
    const val DEEP_LINK_SCHEME = "chatapp"
    const val DEEP_LINK_CHAT_HOST = "chat"

    // Notification Channels
    const val NOTIFICATION_CHANNEL_MESSAGES = "messages"
    const val NOTIFICATION_CHANNEL_GROUP_MESSAGES = "group_messages"
    const val NOTIFICATION_CHANNEL_CALLS = "calls"
    const val NOTIFICATION_CHANNEL_SERVICE = "service"

    // Notification IDs
    const val NOTIFICATION_ID_SERVICE = 1001
    const val NOTIFICATION_ID_MESSAGE_BASE = 2000

    // Media
    const val MAX_IMAGE_SIZE_BYTES = 1024 * 1024  // 1MB
    const val IMAGE_COMPRESS_QUALITY = 80
    const val MAX_VIDEO_SIZE_BYTES = 16 * 1024 * 1024  // 16MB
    const val VOICE_NOTE_FORMAT = "aac"

    // Chat
    const val MESSAGES_PAGE_SIZE = 50
    const val TYPING_TIMEOUT_MS = 3000L
    const val EMOJI_ONLY_MAX_LENGTH = 6  // Max chars to show as large emoji

    // Preferences
    const val ENCRYPTED_PREFS_NAME = "nchat_secure_prefs"

    // XEP Namespaces
    const val XEP_0085_CHATSTATES = "http://jabber.org/protocol/chatstates"
    const val XEP_0184_RECEIPTS = "urn:xmpp:receipts"
    const val XEP_0333_MARKERS = "urn:xmpp:chat-markers:0"
    const val XEP_0363_HTTP_UPLOAD = "urn:xmpp:http:upload:0"
}
