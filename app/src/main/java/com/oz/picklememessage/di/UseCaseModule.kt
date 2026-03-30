package com.oz.picklememessage.di

import com.oz.picklememessage.domain.usecase.LoginUseCase
import org.koin.dsl.module

val UseCaseModule = module {
    // Provide LoginUseCase
    factory{
        LoginUseCase(authRepository = get())
    }
}