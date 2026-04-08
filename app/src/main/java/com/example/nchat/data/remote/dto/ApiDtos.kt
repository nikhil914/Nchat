package com.example.nchat.data.remote.dto

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    @SerializedName("userId") val userId: String,
    @SerializedName("password") val password: String
)

data class LoginResponse(
    @SerializedName("token") val token: String,
    @SerializedName("userId") val userId: String,
    @SerializedName("displayName") val displayName: String,
    @SerializedName("avatarUrl") val avatarUrl: String?,
    @SerializedName("xmppJid") val xmppJid: String,
    @SerializedName("xmppPassword") val xmppPassword: String
)

data class ContactDto(
    @SerializedName("contactId") val contactId: String,
    @SerializedName("displayName") val displayName: String,
    @SerializedName("avatarUrl") val avatarUrl: String?,
    @SerializedName("jid") val jid: String,
    @SerializedName("phoneNumber") val phoneNumber: String?
)

data class ContactsResponse(
    @SerializedName("contacts") val contacts: List<ContactDto>
)

data class DeviceTokenRequest(
    @SerializedName("token") val token: String,
    @SerializedName("platform") val platform: String = "android"
)

data class ApiError(
    @SerializedName("error") val error: String,
    @SerializedName("message") val message: String?
)
