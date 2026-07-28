package com.example.data

import com.example.data.local.BgmiHubDao
import com.example.data.local.BookmarkEntity
import com.example.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class LayoutRepository(private val dao: BgmiHubDao) {

    private val _comments = MutableStateFlow<List<Comment>>(SampleData.SAMPLE_COMMENTS)
    private val _followedUserIds = MutableStateFlow<Set<String>>(setOf("u2")) // Following Mortal by default

    val allLayouts: Flow<List<LayoutSetup>> = dao.getAllLayouts().map { list ->
        list.map { DataMappers.run { it.toDomain() } }
    }

    val featuredLayouts: Flow<List<LayoutSetup>> = dao.getFeaturedLayouts().map { list ->
        list.map { DataMappers.run { it.toDomain() } }
    }

    val trendingLayouts: Flow<List<LayoutSetup>> = dao.getTrendingLayouts().map { list ->
        list.map { DataMappers.run { it.toDomain() } }
    }

    val bookmarkedLayouts: Flow<List<LayoutSetup>> = dao.getBookmarkedLayouts().map { list ->
        list.map { DataMappers.run { it.toDomain() } }
    }

    suspend fun seedInitialDataIfNeeded() {
        // Pre-populate if database empty
        val existing = dao.getLayoutById(SampleData.SAMPLE_LAYOUTS[0].id)
        if (existing == null) {
            val entities = SampleData.SAMPLE_LAYOUTS.map { DataMappers.run { it.toEntity(isBookmarked = it.id == "layout_jonathan_4claw") } }
            dao.insertLayouts(entities)

            val userEntities = SampleData.SAMPLE_USERS.map { DataMappers.run { it.toEntity() } }
            userEntities.forEach { dao.insertUserProfile(it) }

            val notifEntities = SampleData.SAMPLE_NOTIFICATIONS.map { DataMappers.run { it.toEntity() } }
            dao.insertNotifications(notifEntities)
        }
    }

    suspend fun getLayoutById(id: String): LayoutSetup? {
        val entity = dao.getLayoutById(id) ?: return SampleData.SAMPLE_LAYOUTS.find { it.id == id }
        return DataMappers.run { entity.toDomain() }
    }

    suspend fun toggleLike(layoutId: String) {
        val entity = dao.getLayoutById(layoutId)
        if (entity != null) {
            val newIsLiked = !entity.isLiked
            val newCount = if (newIsLiked) entity.likesCount + 1 else entity.likesCount - 1
            dao.updateLikeStatus(layoutId, newIsLiked, newCount.coerceAtLeast(0))
        }
    }

    suspend fun toggleBookmark(layoutId: String) {
        val entity = dao.getLayoutById(layoutId)
        if (entity != null) {
            val newBookmarkState = !entity.isBookmarked
            dao.updateBookmarkStatus(layoutId, newBookmarkState)
            if (newBookmarkState) {
                dao.addBookmark(BookmarkEntity(layoutId))
            } else {
                dao.removeBookmark(layoutId)
            }
        }
    }

    suspend fun saveNewLayout(layout: LayoutSetup) {
        val entity = DataMappers.run { layout.toEntity() }
        dao.insertLayout(entity)
    }

    suspend fun deleteLayout(layoutId: String) {
        dao.deleteLayout(layoutId)
    }

    fun getCommentsForLayout(layoutId: String): List<Comment> {
        return _comments.value.filter { it.layoutId == layoutId }
    }

    fun addComment(comment: Comment) {
        _comments.value = listOf(comment) + _comments.value
    }

    fun isUserFollowed(userId: String): Boolean {
        return _followedUserIds.value.contains(userId)
    }

    fun toggleFollowUser(userId: String) {
        val current = _followedUserIds.value.toMutableSet()
        if (current.contains(userId)) {
            current.remove(userId)
        } else {
            current.add(userId)
        }
        _followedUserIds.value = current
    }

    suspend fun getUserById(userId: String): UserProfile? {
        val cached = dao.getUserProfile(userId)
        if (cached != null) return DataMappers.run { cached.toDomain() }
        return SampleData.SAMPLE_USERS.find { it.id == userId }
    }
}
