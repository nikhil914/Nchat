package com.example.nchat.data.remote.api

import com.example.nchat.data.remote.dto.ContactsResponse
import com.example.nchat.data.remote.dto.DeviceTokenRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ContactApiService {

    @GET("contacts")
    suspend fun getContacts(): Response<ContactsResponse>

    @POST("device/token")
    suspend fun registerDeviceToken(@Body request: DeviceTokenRequest): Response<Unit>
}
