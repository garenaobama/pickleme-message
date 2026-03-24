package com.oz.picklememessage.data.remote.api

import com.oz.picklememessage.data.remote.dto.LoginRequestDto
import com.oz.picklememessage.data.remote.dto.LoginResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("your/login/endpoint")
    suspend fun login(@Body request: LoginRequestDto): Response<LoginResponseDto>
}