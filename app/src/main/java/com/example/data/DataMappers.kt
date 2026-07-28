package com.example.data

import com.example.data.local.LayoutSetupEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.UserProfileEntity
import com.example.model.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

object DataMappers {
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val stringListAdapter = moshi.adapter<List<String>>(
        Types.newParameterizedType(List::class.java, String::class.java)
    )
    private val sensitivityAdapter = moshi.adapter(SensitivitySettings::class.java)
    private val controlButtonListAdapter = moshi.adapter<List<ControlButtonConfig>>(
        Types.newParameterizedType(List::class.java, ControlButtonConfig::class.java)
    )

    fun LayoutSetupEntity.toDomain(): LayoutSetup {
        val tags = try { tagsJson.let { stringListAdapter.fromJson(it) } ?: emptyList() } catch (e: Exception) { emptyList() }
        val sensitivities = try { sensitivitiesJson.let { sensitivityAdapter.fromJson(it) } ?: SensitivitySettings() } catch (e: Exception) { SensitivitySettings() }
        val controlButtons = try { controlButtonsJson.let { controlButtonListAdapter.fromJson(it) } ?: emptyList() } catch (e: Exception) { emptyList() }

        return LayoutSetup(
            id = id,
            title = title,
            description = description,
            tags = tags,
            authorId = authorId,
            authorName = authorName,
            authorPhoto = authorPhoto,
            authorVerified = authorVerified,
            device = device,
            bgmiVersion = bgmiVersion,
            fps = fps,
            gyroscope = gyroscope,
            fingerSetup = fingerSetup,
            shareCode = shareCode,
            visibility = visibility,
            sensitivities = sensitivities,
            controlButtons = controlButtons,
            likesCount = likesCount,
            downloadsCount = downloadsCount,
            commentsCount = commentsCount,
            rating = rating,
            timestamp = timestamp,
            isFeatured = isFeatured,
            isTrending = isTrending,
            weaponType = weaponType
        )
    }

    fun LayoutSetup.toEntity(isBookmarked: Boolean = false, isLiked: Boolean = false): LayoutSetupEntity {
        return LayoutSetupEntity(
            id = id,
            title = title,
            description = description,
            tagsJson = stringListAdapter.toJson(tags),
            authorId = authorId,
            authorName = authorName,
            authorPhoto = authorPhoto,
            authorVerified = authorVerified,
            device = device,
            bgmiVersion = bgmiVersion,
            fps = fps,
            gyroscope = gyroscope,
            fingerSetup = fingerSetup,
            shareCode = shareCode,
            visibility = visibility,
            sensitivitiesJson = sensitivityAdapter.toJson(sensitivities),
            controlButtonsJson = controlButtonListAdapter.toJson(controlButtons),
            likesCount = likesCount,
            downloadsCount = downloadsCount,
            commentsCount = commentsCount,
            rating = rating,
            timestamp = timestamp,
            isFeatured = isFeatured,
            isTrending = isTrending,
            weaponType = weaponType,
            isBookmarked = isBookmarked,
            isLiked = isLiked
        )
    }

    fun UserProfileEntity.toDomain(): UserProfile {
        return UserProfile(
            id = id,
            username = username,
            displayName = displayName,
            photoUrl = photoUrl,
            coverBannerUrl = coverBannerUrl,
            bio = bio,
            country = country,
            deviceName = deviceName,
            fps = fps,
            gyroscope = gyroscope,
            fingerSetup = fingerSetup,
            favouriteGun = favouriteGun,
            rank = rank,
            kd = kd,
            followersCount = followersCount,
            followingCount = followingCount,
            totalUploads = totalUploads,
            totalDownloads = totalDownloads,
            totalLikes = totalLikes,
            joinDate = joinDate,
            isVerified = isVerified,
            isAdmin = isAdmin
        )
    }

    fun UserProfile.toEntity(): UserProfileEntity {
        return UserProfileEntity(
            id = id,
            username = username,
            displayName = displayName,
            photoUrl = photoUrl,
            coverBannerUrl = coverBannerUrl,
            bio = bio,
            country = country,
            deviceName = deviceName,
            fps = fps,
            gyroscope = gyroscope,
            fingerSetup = fingerSetup,
            favouriteGun = favouriteGun,
            rank = rank,
            kd = kd,
            followersCount = followersCount,
            followingCount = followingCount,
            totalUploads = totalUploads,
            totalDownloads = totalDownloads,
            totalLikes = totalLikes,
            joinDate = joinDate,
            isVerified = isVerified,
            isAdmin = isAdmin
        )
    }

    fun NotificationEntity.toDomain(): NotificationItem {
        return NotificationItem(
            id = id,
            recipientUserId = recipientUserId,
            actorId = actorId,
            actorName = actorName,
            actorPhoto = actorPhoto,
            type = try { NotificationType.valueOf(typeName) } catch (e: Exception) { NotificationType.SYSTEM },
            layoutId = layoutId,
            message = message,
            timestamp = timestamp,
            isRead = isRead
        )
    }

    fun NotificationItem.toEntity(): NotificationEntity {
        return NotificationEntity(
            id = id,
            recipientUserId = recipientUserId,
            actorId = actorId,
            actorName = actorName,
            actorPhoto = actorPhoto,
            typeName = type.name,
            layoutId = layoutId,
            message = message,
            timestamp = timestamp,
            isRead = isRead
        )
    }
}
