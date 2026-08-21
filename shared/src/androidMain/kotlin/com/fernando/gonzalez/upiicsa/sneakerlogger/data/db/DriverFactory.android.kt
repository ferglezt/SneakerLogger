package com.fernando.gonzalez.upiicsa.sneakerlogger.data.db

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.fernando.gonzalez.upiicsa.sneakerlogger.db.SneakerDatabase

actual class DriverFactory(private val context: Context) {
    actual fun createDriver(): SqlDriver {
        return AndroidSqliteDriver(SneakerDatabase.Schema, context, "sneakerlogger.db")
    }
}
