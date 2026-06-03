package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "special_need_services")
data class SpecialNeedService(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String, // "TRANSPORT" or "RESTAURANT" or "HOTEL"
    val name: String, // Driver Name or Restaurant/Hotel Name
    val details: String, // Vehicle specifications (e.g. "سيارة مجهزة برافعة هيدروليكية للكراسي المتحركة") or accessibility facilities (e.g. "مجهز بمنحدر وخدمة عملاء بلغة الإشارة")
    val rating: Double,
    val distanceKm: Double,
    val isAvailable: Boolean = true,
    val locationName: String = "المنطقة الوسطى"
)
