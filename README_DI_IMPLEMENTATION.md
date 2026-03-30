# Dependency Injection (DI) Implementation Guide using Koin

This guide provides step-by-step instructions to implement the Dependency Injection for the PickleMeMessage app using Koin, as outlined in the Login Screen Implementation Guide.

## Directory Structure Overview
All DI modules should be created inside the `app/src/main/java/com/oz/picklememessage/di/` directory.

### 1. `NetworkModule.kt`
This module configures the network layer components, including `OkHttpClient`, `Retrofit`, and the Retrofit API services like `AuthApi`.

```kotlin
package com.oz.picklememessage.di

import com.oz.picklememessage.core.utils.AppConstant
import com.oz.picklememessage.data.remote.api.AuthApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val networkModule = module {
    
    // Provide HttpLoggingInterceptor
    single {
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    // Provide OkHttpClient
    single {
        OkHttpClient.Builder()
            .addInterceptor(get<HttpLoggingInterceptor>())
            .build()
    }

    // Provide Retrofit
    single {
        Retrofit.Builder()
            .baseUrl(AppConstant.BASE_URL) // Uses BASE_URL defined in AppConstant
            .client(get<OkHttpClient>())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // Provide AuthApi
    single {
        get<Retrofit>().create(AuthApi::class.java)
    }
}
```

### 2. `RepositoryModule.kt`
This module binds the repository implementations (data layer) to their respective interfaces (domain layer). It tells Koin to provide `AuthRepositoryImpl` whenever an `AuthRepository` is requested.

```kotlin
package com.oz.picklememessage.di

import com.oz.picklememessage.data.repository.AuthRepositoryImpl
import com.oz.picklememessage.domain.repository.AuthRepository
import org.koin.dsl.module

val repositoryModule = module {
    // Provide AuthRepository
    single<AuthRepository> {
        AuthRepositoryImpl(authApi = get())
    }
}
```

### 3. `UseCaseModule.kt`
This module provides instances of the Use Cases from the domain layer. Since a use case is typically a stateless business logic class, we can configure it as a factory or single. 

```kotlin
package com.oz.picklememessage.di

import com.oz.picklememessage.domain.usecase.LoginUseCase
import org.koin.dsl.module

val useCaseModule = module {
    // Provide LoginUseCase
    factory { 
        LoginUseCase(repository = get()) 
    }
}
```

### 4. `ViewModelModule.kt`
This module provides instances of ViewModels for the presentation layer. Koin provides a specific `viewModel` block to properly handle the ViewModel lifecycle within an Android application.

```kotlin
package com.oz.picklememessage.di

import com.oz.picklememessage.presentation.login.LoginViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    // Provide LoginViewModel
    viewModel { 
        LoginViewModel(loginUseCase = get()) 
    }
}
```

### 5. `AppModule.kt`
While you can list all modules directly in the `Application` class, it is cleaner to create a master module list to encapsulate all the dependencies.

```kotlin
package com.oz.picklememessage.di

val appModules = listOf(
    networkModule,
    repositoryModule,
    useCaseModule,
    viewModelModule
)
```

## Step-by-Step Implementation

1. **Create the files:**
   Go to `app/src/main/java/com/oz/picklememessage/di/` and create the 5 Kotlin files mentioned above (`NetworkModule.kt`, `RepositoryModule.kt`, `UseCaseModule.kt`, `ViewModelModule.kt`, `AppModule.kt`).

2. **Copy the code:**
   Insert the code snippets provided for each file. Ensure the imports match your actual domain and data structures matching your project.

3. **Initialize Koin in your `Application` class:**
   Open your custom `Application` class (e.g., `PickleMeMessageApp.kt`). If you don't have one, create it and register it in `AndroidManifest.xml` using `android:name=".PickleMeMessageApp"`. Inside the `onCreate` method, initialize Koin and pass `appModules`:

```kotlin
package com.oz.picklememessage

import android.app.Application
import com.oz.picklememessage.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class PickleMeMessageApp : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            // Log Koin setup
            androidLogger()
            // Provide Android context
            androidContext(this@PickleMeMessageApp)
            // Load defined modules
            modules(appModules)
        }
    }
}
```

4. **Injecting in UI (Jetpack Compose):**
   When invoking your screen, use Koin's `koinViewModel()` to get the injected ViewModel instance.
   
```kotlin
import org.koin.androidx.compose.koinViewModel

@Composable
fun LoginScreen(
    viewModel: LoginViewModel = koinViewModel()
) {
    // UI logic here
}
```

Following this guide, your Dependency Injection architecture using Koin will be fully initialized and ready to supply dependencies throughout all layers of the `PickleMeMessage` app.
