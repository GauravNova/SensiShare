package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AuthRepository
import com.example.data.LayoutRepository
import com.example.data.NotificationRepository
import com.example.data.SampleData
import com.example.data.local.BgmiHubDatabase
import com.example.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = BgmiHubDatabase.getDatabase(application)
    private val dao = db.bgmiHubDao()

    val authRepo = AuthRepository(dao)
    val layoutRepo = LayoutRepository(dao)
    val notifRepo = NotificationRepository(dao)

    val currentUser = authRepo.currentUser
    val isGuest = authRepo.isGuest

    private val _selectedLayout = MutableStateFlow<LayoutSetup?>(null)
    val selectedLayout: StateFlow<LayoutSetup?> = _selectedLayout.asStateFlow()

    private val _selectedCreator = MutableStateFlow<UserProfile?>(null)
    val selectedCreator: StateFlow<UserProfile?> = _selectedCreator.asStateFlow()

    init {
        viewModelScope.launch {
            layoutRepo.seedInitialDataIfNeeded()
        }
    }

    fun selectLayout(layout: LayoutSetup) {
        _selectedLayout.value = layout
    }

    fun selectCreator(creator: UserProfile) {
        _selectedCreator.value = creator
    }

    fun toggleLike(layoutId: String) {
        viewModelScope.launch {
            layoutRepo.toggleLike(layoutId)
            _selectedLayout.value?.let { current ->
                if (current.id == layoutId) {
                    val updated = layoutRepo.getLayoutById(layoutId)
                    _selectedLayout.value = updated
                }
            }
        }
    }

    fun toggleBookmark(layoutId: String) {
        viewModelScope.launch {
            layoutRepo.toggleBookmark(layoutId)
            _selectedLayout.value?.let { current ->
                if (current.id == layoutId) {
                    val updated = layoutRepo.getLayoutById(layoutId)
                    _selectedLayout.value = updated
                }
            }
        }
    }
}

class HomeViewModel(private val repository: LayoutRepository) {

    val featuredLayouts = repository.featuredLayouts
    val trendingLayouts = repository.trendingLayouts
    val allLayouts = repository.allLayouts

    val topCreators = flow {
        emit(SampleData.SAMPLE_USERS)
    }
}

class ExploreViewModel(private val repository: LayoutRepository) {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _selectedSort = MutableStateFlow("Trending") // Trending, Newest, Most Downloaded, Most Liked, Highest Rated
    val selectedSort: StateFlow<String> = _selectedSort.asStateFlow()

    private val _selectedFinger = MutableStateFlow<Int?>(null) // null = Any, 2, 3, 4, 5
    val selectedFinger: StateFlow<Int?> = _selectedFinger.asStateFlow()

    private val _selectedGyro = MutableStateFlow<Boolean?>(null)
    val selectedGyro: StateFlow<Boolean?> = _selectedGyro.asStateFlow()

    val filteredLayouts: Flow<List<LayoutSetup>> = combine(
        repository.allLayouts,
        searchQuery,
        selectedCategory,
        selectedSort,
        combine(selectedFinger, selectedGyro) { f, g -> Pair(f, g) }
    ) { layouts: List<LayoutSetup>, query: String, category: String, sort: String, fgPair: Pair<Int?, Boolean?> ->
        val finger = fgPair.first
        val gyro = fgPair.second

        var result = layouts.filter { layout ->
            val matchesQuery = query.isEmpty() ||
                    layout.title.contains(query, ignoreCase = true) ||
                    layout.authorName.contains(query, ignoreCase = true) ||
                    layout.device.contains(query, ignoreCase = true) ||
                    layout.tags.any { it.contains(query, ignoreCase = true) } ||
                    layout.weaponType.contains(query, ignoreCase = true)

            val matchesCategory = category == "All" || layout.weaponType.contains(category, ignoreCase = true) || layout.tags.any { it.equals(category, ignoreCase = true) }
            val matchesFinger = finger == null || layout.fingerSetup == finger
            val matchesGyro = gyro == null || layout.gyroscope == gyro

            matchesQuery && matchesCategory && matchesFinger && matchesGyro
        }

        result = when (sort) {
            "Newest" -> result.sortedByDescending { it.timestamp }
            "Most Downloaded" -> result.sortedByDescending { it.downloadsCount }
            "Most Liked" -> result.sortedByDescending { it.likesCount }
            "Highest Rated" -> result.sortedByDescending { it.rating }
            else -> result.sortedByDescending { it.likesCount + it.downloadsCount } // Trending
        }

        result
    }

    fun updateSearchQuery(query: String) { _searchQuery.value = query }
    fun updateCategory(cat: String) { _selectedCategory.value = cat }
    fun updateSort(sort: String) { _selectedSort.value = sort }
    fun updateFingerFilter(finger: Int?) { _selectedFinger.value = finger }
    fun updateGyroFilter(gyro: Boolean?) { _selectedGyro.value = gyro }
}

class BuilderViewModel {
    private val _buttons = MutableStateFlow(SampleData.getDefaultButtons())
    val buttons: StateFlow<List<ControlButtonConfig>> = _buttons.asStateFlow()

    private val _selectedButtonId = MutableStateFlow<String?>(null)
    val selectedButtonId: StateFlow<String?> = _selectedButtonId.asStateFlow()

    private val _sensitivities = MutableStateFlow(SensitivitySettings())
    val sensitivities: StateFlow<SensitivitySettings> = _sensitivities.asStateFlow()

    fun selectButton(id: String) {
        _selectedButtonId.value = id
    }

    fun moveButton(id: String, xPercent: Float, yPercent: Float) {
        _buttons.value = _buttons.value.map { btn ->
            if (btn.id == id && !btn.isLocked) {
                btn.copy(xPercent = xPercent.coerceIn(0f, 90f), yPercent = yPercent.coerceIn(0f, 90f))
            } else btn
        }
    }

    fun updateButtonOpacity(opacity: Float) {
        val selectedId = _selectedButtonId.value ?: return
        _buttons.value = _buttons.value.map { btn ->
            if (btn.id == selectedId) btn.copy(opacity = opacity) else btn
        }
    }

    fun updateButtonSize(widthDp: Int, heightDp: Int) {
        val selectedId = _selectedButtonId.value ?: return
        _buttons.value = _buttons.value.map { btn ->
            if (btn.id == selectedId) btn.copy(widthDp = widthDp, heightDp = heightDp) else btn
        }
    }

    fun updateButtonRotation(rotation: Float) {
        val selectedId = _selectedButtonId.value ?: return
        _buttons.value = _buttons.value.map { btn ->
            if (btn.id == selectedId) btn.copy(rotation = rotation) else btn
        }
    }

    fun toggleButtonLock() {
        val selectedId = _selectedButtonId.value ?: return
        _buttons.value = _buttons.value.map { btn ->
            if (btn.id == selectedId) btn.copy(isLocked = !btn.isLocked) else btn
        }
    }

    fun toggleButtonVisibility() {
        val selectedId = _selectedButtonId.value ?: return
        _buttons.value = _buttons.value.map { btn ->
            if (btn.id == selectedId) btn.copy(isVisible = !btn.isVisible) else btn
        }
    }

    fun updateCameraSensitivity(group: SensitivityGroup) {
        _sensitivities.value = _sensitivities.value.copy(camera = group)
    }

    fun updateAdsSensitivity(group: SensitivityGroup) {
        _sensitivities.value = _sensitivities.value.copy(ads = group)
    }

    fun updateGyroSensitivity(group: SensitivityGroup) {
        _sensitivities.value = _sensitivities.value.copy(gyro = group)
    }

    fun updateAdsGyroSensitivity(group: SensitivityGroup) {
        _sensitivities.value = _sensitivities.value.copy(adsGyro = group)
    }

    fun resetToDefaultPreset(finger: Int) {
        _buttons.value = SampleData.getDefaultButtons()
    }
}
