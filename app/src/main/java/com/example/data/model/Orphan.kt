package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orphans")
data class Orphan(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val age: Int,
    val gender: String, // "MALE" or "FEMALE"
    val academicStatus: String, // e.g. "متفوق دراسياً", "ممتاز في الرياضيات"
    val healthStatus: String, // e.g. "يحتاج رعاية صحية", "مستقر وبحالة جيدة"
    val orphanBio: String, // Biography
    val initialAssessment: String,
    val isSponsoredByMe: Boolean = false,
    val sponsorshipType: String = "دراسي", // "دراسي" or "صحي" or "شامل"
    val sponsorshipDurationMonths: Int = 12, // default 12 months
    val academicProgressHistory: String = "65,70,75,82,88,94", // Comma-separated progress percentages
    val healthProgressHistory: String = "55,60,68,75,80,90", // Comma-separated recovery percentages
    val avatarResName: String // Avatar image placeholder/color selector
)
