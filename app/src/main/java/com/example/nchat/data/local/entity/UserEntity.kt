package com.example.nchat.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for the current user's profile.
 */
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val userId: String,
    val displayName: String,
    val avatarUrl: String?,
    val jid: String,
    val statusMessage: String?,
    val phoneNumber: String?
)
