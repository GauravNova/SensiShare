package com.example.data.local

import android.content.Context
import androidx.room.*
import com.example.model.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow

// Room Entities
@Entity(tableName = "cached_layouts")
data class LayoutSetupEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val tagsJson: String,
    val authorId: String,
    val authorName: String,
    val authorPhoto: String,
    val authorVerified: Boolean,
    val device: String,
    val bgmiVersion: String,
    val fps: Int,
    val gyroscope: Boolean,
    val fingerSetup: Int,
    val shareCode: String,
    val visibility: String,
    val sensitivitiesJson: String,
    val controlButtonsJson: String,
    val likesCount: Int,
    val downloadsCount: Int,
    val commentsCount: Int,
    val rating: Float,
    val timestamp: Long,
    val isFeatured: Boolean,
    val isTrending: Boolean,
    val weaponType: String,
    val isBookmarked: Boolean = false,
    val isLiked: Boolean = false
)

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val id: String,
    val username: String,
    val displayName: String,
    val photoUrl: String,
    val coverBannerUrl: String,
    val bio: String,
    val country: String,
    val deviceName: String,
    val fps: Int,
    val gyroscope: Boolean,
    val fingerSetup: Int,
    val favouriteGun: String,
    val rank: String,
    val kd: Float,
    val followersCount: Int,
    val followingCount: Int,
    val totalUploads: Int,
    val totalDownloads: Int,
    val totalLikes: Int,
    val joinDate: String,
    val isVerified: Boolean,
    val isAdmin: Boolean
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val layoutId: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val recipientUserId: String,
    val actorId: String,
    val actorName: String,
    val actorPhoto: String,
    val typeName: String,
    val layoutId: String,
    val message: String,
    val timestamp: Long,
    val isRead: Boolean
)

// DAO
@Dao
interface BgmiHubDao {
    @Query("SELECT * FROM cached_layouts ORDER BY timestamp DESC")
    fun getAllLayouts(): Flow<List<LayoutSetupEntity>>

    @Query("SELECT * FROM cached_layouts WHERE isFeatured = 1 ORDER BY timestamp DESC")
    fun getFeaturedLayouts(): Flow<List<LayoutSetupEntity>>

    @Query("SELECT * FROM cached_layouts WHERE isTrending = 1 ORDER BY likesCount DESC")
    fun getTrendingLayouts(): Flow<List<LayoutSetupEntity>>

    @Query("SELECT * FROM cached_layouts WHERE id = :id")
    suspend fun getLayoutById(id: String): LayoutSetupEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLayouts(layouts: List<LayoutSetupEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLayout(layout: LayoutSetupEntity)

    @Query("UPDATE cached_layouts SET isLiked = :isLiked, likesCount = :newLikes WHERE id = :id")
    suspend fun updateLikeStatus(id: String, isLiked: Boolean, newLikes: Int)

    @Query("UPDATE cached_layouts SET isBookmarked = :isBookmarked WHERE id = :id")
    suspend fun updateBookmarkStatus(id: String, isBookmarked: Boolean)

    @Query("DELETE FROM cached_layouts WHERE id = :id")
    suspend fun deleteLayout(id: String)

    // Bookmarks
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE layoutId = :layoutId")
    suspend fun removeBookmark(layoutId: String)

    @Query("SELECT * FROM cached_layouts WHERE isBookmarked = 1 OR id IN (SELECT layoutId FROM bookmarks)")
    fun getBookmarkedLayouts(): Flow<List<LayoutSetupEntity>>

    // User Profile
    @Query("SELECT * FROM user_profiles WHERE id = :userId")
    suspend fun getUserProfile(userId: String): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(user: UserProfileEntity)

    // Notifications
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(notifications: List<NotificationEntity>)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllNotificationsRead()
}

// Room Database
@Database(
    entities = [
        LayoutSetupEntity::class,
        UserProfileEntity::class,
        BookmarkEntity::class,
        NotificationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BgmiHubDatabase : RoomDatabase() {
    abstract fun bgmiHubDao(): BgmiHubDao

    companion object {
        @Volatile
        private var INSTANCE: BgmiHubDatabase? = null

        fun getDatabase(context: Context): BgmiHubDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BgmiHubDatabase::class.java,
                    "bgmi_hub_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
