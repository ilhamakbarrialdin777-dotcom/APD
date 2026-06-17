package com.example

import android.app.Application
import androidx.room.Room
import com.example.data.database.ApdDatabase
import com.example.data.database.DatabaseSeeder
import com.example.data.repository.ApdRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class HseApplication : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob())

    val database: ApdDatabase by lazy {
        Room.databaseBuilder(
            this,
            ApdDatabase::class.java,
            "wpa_apd_database"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    val repository: ApdRepository by lazy {
        ApdRepository(database.apdDao())
    }

    override fun onCreate() {
        super.onCreate()
        // Execute background database seeding on startup
        applicationScope.launch {
            DatabaseSeeder.seedDatabase(repository)
        }
    }
}
