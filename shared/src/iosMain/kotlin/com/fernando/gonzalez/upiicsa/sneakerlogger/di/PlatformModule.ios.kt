package com.fernando.gonzalez.upiicsa.sneakerlogger.di

import com.fernando.gonzalez.upiicsa.sneakerlogger.data.db.DriverFactory
import com.fernando.gonzalez.upiicsa.sneakerlogger.data.storage.IosImageStorage
import com.fernando.gonzalez.upiicsa.sneakerlogger.data.storage.IosPreferencesStorage
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.port.ImageStorage
import com.fernando.gonzalez.upiicsa.sneakerlogger.domain.port.PreferencesStorage
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single { DriverFactory() }
    single<ImageStorage> { IosImageStorage() }
    single<PreferencesStorage> { IosPreferencesStorage() }
}
