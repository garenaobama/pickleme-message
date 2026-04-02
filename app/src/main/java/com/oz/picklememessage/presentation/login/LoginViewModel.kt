package com.oz.picklememessage.presentation.login

import android.media.metrics.Event
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oz.picklememessage.domain.usecase.LoginUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel(
    private val loginUseCase: LoginUseCase
): ViewModel(){
    private val _state = MutableStateFlow(LoginState())
    val state = _state.asStateFlow()

    fun onEvent(event: LoginEvent) {
        when(event){
            is LoginEvent.UsernameChanged -> {
                _state.value = _state.value.copy(username = event.username, error = null)
            }
            is LoginEvent.PasswordChanged -> {
                _state.value = _state.value.copy(password = event.password, error = null)
            }
            is LoginEvent.Submit -> {
                login()
            }
        }
    }

    private fun login(){
        val username = _state.value.username
        val password = _state.value.password

        if(username.isBlank() || password.isBlank()){
            _state.value = _state.value.copy(error = "username or password cannot be empty")
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)

            val result = loginUseCase.invoke(username, password)

            if (result.isSuccess) {
                _state.value = _state.value.copy(isLoading = false, isSuccess = true)
            } else {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = result.exceptionOrNull()?.message ?: "An unknown error occurred"
                )
            }
        }
    }
}