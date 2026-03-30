package com.oz.picklememessage.di

import com.oz.picklememessage.core.utils.AppConstant
import com.oz.picklememessage.data.remote.api.AuthApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val NetworkModule = module {
    // Provide HttpLoggingInterceptor
    single {
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    //okHttp client
    single {
        OkHttpClient.Builder()
            .addInterceptor(get<HttpLoggingInterceptor>())
            .build()
    }

    //retrofit
    single {
        Retrofit.Builder()
            .baseUrl(AppConstant.BASE_URL)
            .client(get<OkHttpClient>())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // Provide AuthApi
    single {
        get<Retrofit>().create(AuthApi::class.java)
    }
}