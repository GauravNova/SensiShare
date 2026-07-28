package com.example.data

import android.content.Context
import com.example.data.local.BgmiHubDao
import com.example.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthRepository(private val dao: BgmiHubDao) {

    private val _currentUser = MutableStateFlow<UserProfile?>(SampleData.SAMPLE_USERS[0]) // Default logged in as Jonathan
    val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()

    private val _isGuest = MutableStateFlow(false)
    val isGuest: StateFlow<Boolean> = _isGuest.asStateFlow()

    suspend fun loginAsGuest() {
        _isGuest.value = true
        _currentUser.value = UserProfile(
            id = "guest_" + System.currentTimeMillis(),
            username = "guest_player",
            displayName = "Guest BGMI Player",
            photoUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150",
            bio = "Guest user exploring BGMI setups.",
            deviceName = "Android Device",
            fps = 90,
            gyroscope = true,
            fingerSetup = 4
        )
    }

    suspend fun loginWithEmail(email: String, pass: String): Result<UserProfile> {
        val user = SampleData.SAMPLE_USERS[0]
        _currentUser.value = user
        _isGuest.value = false
        dao.insertUserProfile(DataMappers.run { user.toEntity() })
        return Result.success(user)
    }

    suspend fun registerWithEmail(username: String, email: String, pass: String): Result<UserProfile> {
        val newUser = UserProfile(
            id = "u_" + System.currentTimeMillis(),
            username = username.lowercase().replace(" ", "_"),
            displayName = username,
            photoUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
            bio = "New BGMI Hub Challenger!",
            joinDate = "Jul 2024"
        )
        _currentUser.value = newUser
        _isGuest.value = false
        dao.insertUserProfile(DataMappers.run { newUser.toEntity() })
        return Result.success(newUser)
    }

    suspend fun updateProfile(updated: UserProfile) {
        _currentUser.value = updated
        dao.insertUserProfile(DataMappers.run { updated.toEntity() })
    }

    fun logout() {
        _currentUser.value = null
        _isGuest.value = true
    }
}
