package com.example.mamacarebygroupce.db

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.example.mamacarebygroupce.db.MamaDatabase

actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver {
        return NativeSqliteDriver(MamaDatabase.Schema, "mama.db")
    }
}
