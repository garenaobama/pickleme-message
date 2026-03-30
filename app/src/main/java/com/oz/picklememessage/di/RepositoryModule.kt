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