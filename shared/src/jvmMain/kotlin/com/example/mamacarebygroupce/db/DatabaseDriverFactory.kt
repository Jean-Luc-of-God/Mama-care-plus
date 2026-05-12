package com.example.mamacarebygroupce.db

import app.cash.sqldelight.db.SqlDriver

actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver {
        throw UnsupportedOperationException("Database not supported on JVM target yet.")
    }
}
