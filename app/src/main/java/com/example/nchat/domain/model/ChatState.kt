package com.example.nchat.domain.model

/**
 * Chat state notifications (XEP-0085).
 */
enum class ChatState {
    /** User is actively composing a message */
    COMPOSING,
    /** User was typing but paused */
    PAUSED,
    /** User is actively participating in the chat (has focus) */
    ACTIVE,
    /** User has not interacted recently */
    INACTIVE,
    /** User has left the chat screen */
    GONE
}
