package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notifications")
data class Notification(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val orphanId: Int,
    val orphanName: String,
    val title: String,
    val message: String,
    val type: String, // "ACADEMIC" (تعليمي), "HEALTH" (صحي), "LIFE" (معيشي)
    val isRead: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
