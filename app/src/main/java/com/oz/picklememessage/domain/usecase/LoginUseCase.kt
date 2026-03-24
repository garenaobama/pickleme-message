package com.oz.picklememessage.domain.usecase

import com.oz.picklememessage.data.remote.dto.LoginResponseDto
import com.oz.picklememessage.domain.repository.AuthRepository

class LoginUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(username: String, password: String): Result<LoginResponseDto> {
        return authRepository.login(username = username, password = password)
    }
}
