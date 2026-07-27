package com.example.stickerwallpaperapp.di

import com.example.stickerwallpaperapp.data.repository.NetworkRepository
import org.koin.dsl.module


val provideRepositoryModule = module {
    single<NetworkRepository> { NetworkRepository(get()) }
}