package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey

data class UserProfile(
    val id: String = "",
    val username: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val coverBannerUrl: String = "",
    val bio: String = "",
    val country: String = "India",
    val deviceName: String = "",
    val fps: Int = 90,
    val gyroscope: Boolean = true,
    val fingerSetup: Int = 4, // 2, 3, 4, 5
    val favouriteGun: String = "M416",
    val rank: String = "Ace Dominator",
    val kd: Float = 4.2f,
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val totalUploads: Int = 0,
    val totalDownloads: Int = 0,
    val totalLikes: Int = 0,
    val joinDate: String = "Jul 2024",
    val isVerified: Boolean = false,
    val isAdmin: Boolean = false
)

data class SensitivityGroup(
    val tppNoScope: Int = 120,
    val fppNoScope: Int = 100,
    val redDot: Int = 60,
    val scope2x: Int = 36,
    val scope3x: Int = 27,
    val scope4x: Int = 17,
    val scope6x: Int = 14,
    val scope8x: Int = 12
)

data class SensitivitySettings(
    val camera: SensitivityGroup = SensitivityGroup(120, 100, 60, 36, 27, 17, 14, 12),
    val ads: SensitivityGroup = SensitivityGroup(125, 105, 62, 38, 28, 18, 15, 13),
    val gyro: SensitivityGroup = SensitivityGroup(300, 300, 300, 240, 220, 160, 120, 80),
    val adsGyro: SensitivityGroup = SensitivityGroup(300, 300, 300, 240, 220, 160, 120, 80)
)

enum class ControlButtonType(val label: String, val defaultWidth: Int, val defaultHeight: Int) {
    FIRE_LEFT("Fire (L)", 60, 60),
    FIRE_RIGHT("Fire (R)", 60, 60),
    JOYSTICK("Movement Joystick", 110, 110),
    SCOPE("Scope Aim", 55, 55),
    JUMP("Jump", 50, 50),
    CROUCH("Crouch", 50, 50),
    PRONE("Prone", 45, 45),
    PEEK_LEFT("Peek Left", 45, 45),
    PEEK_RIGHT("Peek Right", 45, 45),
    RELOAD("Reload", 52, 52),
    BAG("Inventory Bag", 48, 48),
    MAP("Mini Map", 90, 65),
    HEAL("Quick Heal", 45, 45),
    GRENADE("Grenade", 45, 45),
    QUICK_CHAT("Quick Chat", 45, 45),
    EYE_BUTTON("Free Look Eye", 42, 42),
    DRIVE("Drive Vehicle", 48, 48),
    EXIT_VEHICLE("Exit Vehicle", 48, 48),
    SEAT_SWITCH("Seat Switch", 45, 45),
    SPRINT("Fast Sprint", 38, 55),
    AUTO_RUN("Auto Run", 40, 40),
    REVIVE("Revive Teammate", 52, 52),
    SETTINGS("Settings Cog", 36, 36),
    MIC("Voice Mic", 36, 36),
    SPEAKER("Audio Speaker", 36, 36)
}

data class ControlButtonConfig(
    val id: String = "",
    val buttonType: ControlButtonType = ControlButtonType.FIRE_LEFT,
    val xPercent: Float = 10f, // 0 to 100% of container width
    val yPercent: Float = 10f, // 0 to 100% of container height
    val widthDp: Int = 50,
    val heightDp: Int = 50,
    val opacity: Float = 0.85f,
    val rotation: Float = 0f,
    val isVisible: Boolean = true,
    val isLocked: Boolean = false
)

data class LayoutSetup(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val tags: List<String> = emptyList(),
    val authorId: String = "",
    val authorName: String = "",
    val authorPhoto: String = "",
    val authorVerified: Boolean = false,
    val device: String = "",
    val bgmiVersion: String = "3.5",
    val fps: Int = 90,
    val gyroscope: Boolean = true,
    val fingerSetup: Int = 4,
    val shareCode: String = "",
    val visibility: String = "Public", // Public / Private
    val sensitivities: SensitivitySettings = SensitivitySettings(),
    val controlButtons: List<ControlButtonConfig> = emptyList(),
    val likesCount: Int = 0,
    val downloadsCount: Int = 0,
    val commentsCount: Int = 0,
    val rating: Float = 4.8f,
    val timestamp: Long = System.currentTimeMillis(),
    val isFeatured: Boolean = false,
    val isTrending: Boolean = false,
    val weaponType: String = "Assault Rifle"
)

data class Comment(
    val id: String = "",
    val layoutId: String = "",
    val userId: String = "",
    val userName: String = "",
    val userPhoto: String = "",
    val userVerified: Boolean = false,
    val content: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val likesCount: Int = 0,
    val parentId: String? = null
)

enum class NotificationType {
    LIKE, COMMENT, REPLY, FOLLOW, FEATURED, TRENDING, SYSTEM
}

data class NotificationItem(
    val id: String = "",
    val recipientUserId: String = "",
    val actorId: String = "",
    val actorName: String = "",
    val actorPhoto: String = "",
    val type: NotificationType = NotificationType.LIKE,
    val layoutId: String = "",
    val message: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)
