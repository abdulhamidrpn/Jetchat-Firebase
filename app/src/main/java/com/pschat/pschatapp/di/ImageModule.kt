package com.pschat.pschatapp.di

import coil.ImageLoader
import coil.disk.DiskCache
import com.pschat.pschatapp.data.repository.ImageRepositoryImpl
import com.pschat.pschatapp.domain.repository.ImageRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val imageModule = module {

    single {
        ImageLoader.Builder(androidContext())
            .diskCache {
                DiskCache.Builder()
                    .directory(androidContext().cacheDir.resolve("coil_cache"))
                    .maxSizeBytes(50L * 1024 * 1024) // 50MB
                    .build()
            }
            .crossfade(true)
            .allowHardware(false)
            .build()
    }

    single<ImageRepository> {
        ImageRepositoryImpl(
            context = androidContext(),
            imageLoader = get()
        )
    }
}