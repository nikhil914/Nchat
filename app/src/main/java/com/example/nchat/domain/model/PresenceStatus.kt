package com.example.nchat.domain.model

/**
 * XMPP presence status mapped to WhatsApp-style display.
 */
enum class PresenceStatus {
    /** User is actively using the app */
    ONLINE,
    /** User has the app open but is idle */
    AWAY,
    /** User has Do Not Disturb enabled */
    DO_NOT_DISTURB,
    /** User is not connected */
    OFFLINE
}
