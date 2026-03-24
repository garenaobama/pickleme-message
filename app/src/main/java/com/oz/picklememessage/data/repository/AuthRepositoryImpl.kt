package com.oz.picklememessage.data.repository

import com.oz.picklememessage.data.remote.api.AuthApi
import com.oz.picklememessage.data.remote.dto.LoginRequestDto
import com.oz.picklememessage.data.remote.dto.LoginResponseDto
import com.oz.picklememessage.domain.repository.AuthRepository

class AuthRepositoryImpl(
    private val authApi: AuthApi
) : AuthRepository {
    override suspend fun login(username: String, password: String): Result<LoginResponseDto> {
        return try {
            val response = authApi.login(LoginRequestDto(username, password))
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it)
                } ?: Result.failure(Exception("Empty response body"))
            } else {
                Result.failure(Exception("Error: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}