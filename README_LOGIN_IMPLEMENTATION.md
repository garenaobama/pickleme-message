# Login Screen Implementation Guide (MVVM, Koin, Retrofit, Jetpack Compose)

This guide provides step-by-step instructions to implement the Login Screen using best practices in MVVM architecture, ensuring separation of concerns and maintainability.

## Directory Structure Overview
We have created the following package structure inside `com.oz.picklememessage`:
- `core/`: Application-wide utilities, network configurations, and constants.
- `di/`: Dependency injection modules for Koin.
- `data/`: Data layer, handling API services, DTOs, and repository implementation.
- `domain/`: Business logic layer, containing repository interfaces, models, and use cases.
- `presentation/`: UI layer containing the Composables, ViewModel, States, and Events.

---

## Step 1: Core & Network Setup (`core/network`)
1. Create `Constants.kt` in `core/utils/` to store the Base URL and other constants.
2. In `core/network/`, create configuration helpers for `OkHttpClient` and `Retrofit` builders.
   - Attach an `HttpLoggingInterceptor` to monitor requests/responses.

## Step 2: Data Layer (`data/`)
1. **DTOs (`data/remote/dto`)**:
   Create the request and response models matching your API:
   ```kotlin
   data class LoginRequestDto(
       val username: String,
       val password: String
   )

   data class LoginResponseDto(
       val accessToken: String,
       val refreshToken: String
   )
   ```
2. **API Interface (`data/remote/api`)**:
   Create a Retrofit interface `AuthApi`:
   ```kotlin
   interface AuthApi {
       @POST("your/login/endpoint")
       suspend fun login(@Body request: LoginRequestDto): Response<LoginResponseDto>
   }
   ```
3. **Repository Implementation (`data/repository`)**:
   Create `AuthRepositoryImpl` that calls `AuthApi` and handles success/error responses from Retrofit, mapping them to Domain-layer `Result` or `Resource` states.

## Step 3: Domain Layer (`domain/`)
1. **Repository Interface (`domain/repository`)**:
   Define `AuthRepository` interface:
   ```kotlin
   interface AuthRepository {
       suspend fun login(username: String, password: String): Result<LoginResponseDto> // Or a Domain mapped model
   }
   ```
2. **Use Case (`domain/usecase`)**:
   Create `LoginUseCase` injecting `AuthRepository`, responsible for invoking login.

## Step 4: Dependency Injection (`di/`)
Configure Koin modules:
1. `NetworkModule.kt`: Provides `OkHttpClient`, `Retrofit`, and `AuthApi`.
2. `RepositoryModule.kt`: Binds `AuthRepositoryImpl` to `AuthRepository`.
3. `UseCaseModule.kt`: Provides `LoginUseCase`.
4. `AppModule.kt` / `ViewModelModule.kt`: Provides `LoginViewModel`.

*Don't forget to initialize Koin in your `Application` class via `startKoin { ... }`.*

## Step 5: Presentation Layer (`presentation/login/`)
1. **State & Events**:
   Create standard UI state management. Add standard UI state variables:
   ```kotlin
   data class LoginState(
       val isLoading: Boolean = false,
       val error: String? = null,
       val isSuccess: Boolean = false
   )
   ```
2. **ViewModel (`LoginViewModel.kt`)**:
   - Expose the `LoginState` via `StateFlow` and handle input states (username, password).
   - Inject `LoginUseCase`.
   - In your `login()` function, trigger the use case on `viewModelScope` and update states (loading -> result).
3. **Screen Components (`presentation/login/components/`)**:
   - Create customized `OutlinedTextField` and `Button` specific for your app design to keep the main screen clean.
4. **UI Screen (`LoginScreen.kt`)**:
   - Observe `LoginViewModel` state.
   - Display a loading indicator if `state.isLoading` is true.
   - Show a `Snackbar` or error text if `state.error` is present.
   - Navigate to the Home Screen if `state.isSuccess` is true.

## Step 6: Test and Run
Wire up the `LoginScreen` in your `MainActivity` or your main navigation graph. Run the app, inspect the API call with logcat using `OkHttp`, and verify.
