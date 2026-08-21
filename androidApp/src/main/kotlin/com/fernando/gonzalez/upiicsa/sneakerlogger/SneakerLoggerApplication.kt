package com.fernando.gonzalez.upiicsa.sneakerlogger

import android.app.Application
import com.fernando.gonzalez.upiicsa.sneakerlogger.di.initKoin
import com.fernando.gonzalez.upiicsa.sneakerlogger.di.platformModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger

class SneakerLoggerApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin(platformModule) {
            androidLogger()
            androidContext(this@SneakerLoggerApplication)
        }
    }
}
