package com.anime.live_wallpapershd.di

import com.anime.live_wallpapershd.data.repository.NetworkRepository
import org.koin.dsl.module


val provideRepositoryModule = module {
    single<NetworkRepository> { NetworkRepository(get()) }

}