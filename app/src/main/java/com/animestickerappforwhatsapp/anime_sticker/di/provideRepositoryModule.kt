package com.animestickerappforwhatsapp.anime_sticker.di

import com.animestickerappforwhatsapp.anime_sticker.data.repository.NetworkRepository
import org.koin.dsl.module


val provideRepositoryModule = module {
    single<NetworkRepository> { NetworkRepository(get()) }

}