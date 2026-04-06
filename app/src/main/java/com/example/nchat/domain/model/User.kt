package com.example.nchat.domain.model

/**
 * Domain model for the current user's profile.
 */
data class User(
    val userId: String,
    val displayName: String,
    val avatarUrl: String? = null,
    val jid: String,
    val statusMessage: String? = "Hey there! I am using NChat",
    val phoneNumber: String? = null
)
