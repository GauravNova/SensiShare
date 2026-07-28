package com.example.data

import com.example.data.local.BgmiHubDao
import com.example.model.NotificationItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NotificationRepository(private val dao: BgmiHubDao) {

    val notifications: Flow<List<NotificationItem>> = dao.getNotifications().map { list ->
        list.map { DataMappers.run { it.toDomain() } }
    }

    suspend fun markAllRead() {
        dao.markAllNotificationsRead()
    }
}
