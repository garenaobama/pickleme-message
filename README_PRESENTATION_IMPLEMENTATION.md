# Presentation Layer Implementation Guide (Jetpack Compose, MVVM)

This guide provides step-by-step instructions to implement the UI and Presentation layer components for the PickleMeMessage app, complementing the Login Screen Implementation Guide.

## Directory Structure Overview
All presentation modules should be created inside the `app/src/main/java/com/oz/picklememessage/presentation/login/` directory.

### 1. `LoginState.kt`
This class represents the complete state of the Login screen at any given moment.

```kotlin
package com.oz.picklememessage.presentation.login

data class LoginState(
    val username: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)
```

### 2. `LoginEvent.kt`
This sealed class represents all possible actions a user can take on the login screen, ensuring we have a single entry point for UI interactions.

```kotlin
package com.oz.picklememessage.presentation.login

sealed class LoginEvent {
    data class UsernameChanged(val username: String): LoginEvent()
    data class PasswordChanged(val password: String): LoginEvent()
    object Submit: LoginEvent()
}
```

### 3. `LoginViewModel.kt`
The ViewModel acts as the bridge between the UI and the underlying use cases. We expose a StateFlow to observe changes securely.

```kotlin
package com.oz.picklememessage.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oz.picklememessage.domain.usecase.LoginUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel(
    private val loginUseCase: LoginUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(LoginState())
    val state = _state.asStateFlow()

    fun onEvent(event: LoginEvent) {
        when (event) {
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

    private fun login() {
        val username = _state.value.username
        val password = _state.value.password

        if (username.isBlank() || password.isBlank()) {
            _state.value = _state.value.copy(error = "Username and password cannot be empty")
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            
            // Assuming LoginUseCase returns a Result<LoginResponseDto>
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
```

### 4. Shared UI Components (`components/`)
Create custom reusable UI blocks to keep the main screen clean and adhere to centralized styling.
Go to `app/src/main/java/com/oz/picklememessage/presentation/login/components/`.

**A. `CustomTextField.kt`**
```kotlin
package com.oz.picklememessage.presentation.login.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation

@Composable
fun CustomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    isPassword: Boolean = false,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        singleLine = true,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium
    )
}
```

**B. `CustomButton.kt`**
```kotlin
package com.oz.picklememessage.presentation.login.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun CustomButton(
    text: String,
    onClick: () -> Unit,
    isLoading: Boolean = false,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp),
        enabled = !isLoading
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.dp
            )
        } else {
            Text(text)
        }
    }
}
```

### 5. `LoginScreen.kt`
Assemble the states, events, buttons, and text fields into the final visual layout.

```kotlin
package com.oz.picklememessage.presentation.login

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oz.picklememessage.presentation.login.components.CustomButton
import com.oz.picklememessage.presentation.login.components.CustomTextField
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onNavigateToHome: () -> Unit,
    viewModel: LoginViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Trigger navigation when login succeeds
    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            onNavigateToHome()
        }
    }

    // Show a snackbar when an error arrives
    LaunchedEffect(state.error) {
        state.error?.let {
            snackbarHostState.showSnackbar(it)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Welcome to PickleMeMessage",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            CustomTextField(
                value = state.username,
                onValueChange = { viewModel.onEvent(LoginEvent.UsernameChanged(it)) },
                label = "Username"
            )

            Spacer(modifier = Modifier.height(16.dp))

            CustomTextField(
                value = state.password,
                onValueChange = { viewModel.onEvent(LoginEvent.PasswordChanged(it)) },
                label = "Password",
                isPassword = true
            )

            Spacer(modifier = Modifier.height(32.dp))

            CustomButton(
                text = "Log In",
                onClick = { viewModel.onEvent(LoginEvent.Submit) },
                isLoading = state.isLoading
            )
        }
    }
}
```
