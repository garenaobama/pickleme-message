package com.oz.picklememessage.domain.repository

import com.oz.picklememessage.data.remote.dto.LoginResponseDto

interface AuthRepository {
    suspend fun login(username: String, password: String): Result<LoginResponseDto>
}