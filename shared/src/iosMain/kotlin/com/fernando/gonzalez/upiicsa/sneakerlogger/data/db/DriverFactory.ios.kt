package com.fernando.gonzalez.upiicsa.sneakerlogger.data.db

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.fernando.gonzalez.upiicsa.sneakerlogger.db.SneakerDatabase

actual class DriverFactory {
    actual fun createDriver(): SqlDriver {
        return NativeSqliteDriver(SneakerDatabase.Schema, "sneakerlogger.db")
    }
}
