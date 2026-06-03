package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_session")
data class UserSession(
    @PrimaryKey val id: Int = 1, // Singleton session
    val isLoggedIn: Boolean = false,
    val username: String = "",
    val userRole: String = "DONOR" // "DONOR" (كافل/متبرع) or "DETERMINATION" (ذوي الهمم)
)
