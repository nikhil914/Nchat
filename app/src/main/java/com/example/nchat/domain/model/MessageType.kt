package com.example.nchat.domain.model

/**
 * Types of messages supported by the chat system.
 */
enum class MessageType {
    TEXT,
    IMAGE,
    AUDIO,
    VIDEO,
    VOICE_NOTE,
    LOCATION,
    FILE,
    SYSTEM
}
