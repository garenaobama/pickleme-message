package com.oz.picklememessage.data.remote.dto

data class LoginResponseDto(
    val accessToken: String,
    val refreshToken: String
)