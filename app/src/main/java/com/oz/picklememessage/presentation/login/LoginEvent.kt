package com.oz.picklememessage.presentation.login

sealed class LoginEvent {
    data class UsernameChanged(val username: String): LoginEvent()
    data class PasswordChanged(val password: String): LoginEvent()
    object Submit: LoginEvent()
}