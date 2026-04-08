package com.example.nchat.data.remote.api

import com.example.nchat.data.remote.dto.LoginRequest
import com.example.nchat.data.remote.dto.LoginResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("auth/refresh")
    suspend fun refreshToken(): Response<LoginResponse>

    @POST("auth/logout")
    suspend fun logout(): Response<Unit>
}
