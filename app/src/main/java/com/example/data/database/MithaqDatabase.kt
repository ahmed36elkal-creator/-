package com.example.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.data.dao.MithaqDao
import com.example.data.model.Orphan
import com.example.data.model.SpecialNeedService
import com.example.data.model.UserSession
import com.example.data.model.Notification

@Database(
    entities = [Orphan::class, UserSession::class, SpecialNeedService::class, Notification::class],
    version = 4,
    exportSchema = false
)
abstract class MithaqDatabase : RoomDatabase() {
    abstract fun mithaqDao(): MithaqDao
}
