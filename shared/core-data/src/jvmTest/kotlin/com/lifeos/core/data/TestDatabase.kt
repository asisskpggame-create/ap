package com.lifeos.core.data

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver

fun newInMemoryDatabase(): AppDatabase =
    Room.inMemoryDatabaseBuilder<AppDatabase>()
        .setDriver(BundledSQLiteDriver())
        .build()
