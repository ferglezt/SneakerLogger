package com.fernando.gonzalez.upiicsa.sneakerlogger.di

import com.fernando.gonzalez.upiicsa.sneakerlogger.data.db.DriverFactory
import com.fernando.gonzalez.upiicsa.sneakerlogger.data.storage.AndroidImageStorage
import com.fernando.gonzalez.upiicsa.sneakerlogger.data.storage.AndroidPreferencesStorage
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.port.ImageStorage
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.port.PreferencesStorage
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single { DriverFactory(androidContext()) }
    single<ImageStorage> { AndroidImageStorage(androidContext()) }
    single<PreferencesStorage> { AndroidPreferencesStorage(androidContext()) }
}
