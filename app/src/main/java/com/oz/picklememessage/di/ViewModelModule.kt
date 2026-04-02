package com.oz.picklememessage.di

import androidx.lifecycle.viewmodel.compose.viewModel
import org.koin.dsl.module

val ViewModelModule = module {
    viewModel {
        LoginViewModel
    }
}