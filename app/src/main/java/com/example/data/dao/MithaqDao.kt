package com.example.data.dao

import androidx.room.*
import com.example.data.model.Orphan
import com.example.data.model.SpecialNeedService
import com.example.data.model.UserSession
import com.example.data.model.Notification
import kotlinx.coroutines.flow.Flow

@Dao
interface MithaqDao {
    // User Session
    @Query("SELECT * FROM user_session WHERE id = 1 LIMIT 1")
    fun getUserSessionFlow(): Flow<UserSession?>

    @Query("SELECT * FROM user_session WHERE id = 1 LIMIT 1")
    suspend fun getUserSession(): UserSession?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUserSession(session: UserSession)

    @Query("DELETE FROM user_session")
    suspend fun clearUserSession()

    // Orphans
    @Query("SELECT * FROM orphans")
    fun getAllOrphansFlow(): Flow<List<Orphan>>

    @Query("SELECT * FROM orphans WHERE isSponsoredByMe = 1")
    fun getMySponsoredOrphansFlow(): Flow<List<Orphan>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrphans(orphans: List<Orphan>)

    @Update
    suspend fun updateOrphan(orphan: Orphan)

    @Query("UPDATE orphans SET isSponsoredByMe = :isSponsored, sponsorshipType = :type, sponsorshipDurationMonths = :months WHERE id = :orphanId")
    suspend fun updateOrphanSponsorship(orphanId: Int, isSponsored: Boolean, type: String, months: Int)

    // Special Need Services
    @Query("SELECT * FROM special_need_services WHERE category = :category")
    fun getServicesByCategoryFlow(category: String): Flow<List<SpecialNeedService>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServices(services: List<SpecialNeedService>)

    // Notifications
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getAllNotificationsFlow(): Flow<List<Notification>>

    @Query("SELECT COUNT(*) FROM notifications WHERE isRead = 0")
    fun getUnreadNotificationsCountFlow(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(notifications: List<Notification>)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationAsRead(id: Int)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllNotificationsAsRead()

    @Query("DELETE FROM notifications WHERE id = :id")
    suspend fun deleteNotificationById(id: Int)
}
