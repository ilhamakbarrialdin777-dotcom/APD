package com.example.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.data.dao.ApdDao
import com.example.data.model.ApdInventory
import com.example.data.model.ApdRequest
import com.example.data.model.AuditLog

@Database(
    entities = [ApdInventory::class, ApdRequest::class, AuditLog::class],
    version = 1,
    exportSchema = false
)
abstract class ApdDatabase : RoomDatabase() {
    abstract fun apdDao(): ApdDao
}
