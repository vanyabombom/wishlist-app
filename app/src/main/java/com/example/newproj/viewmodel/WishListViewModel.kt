package com.example.newproj.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.newproj.data.db.WishListDbHelper
import com.example.newproj.data.model.GiftArtwork
import com.example.newproj.data.model.Holiday
import com.example.newproj.data.model.HolidayIcon
import com.example.newproj.data.model.HolidayStats
import com.example.newproj.data.model.WishImageType
import com.example.newproj.data.model.WishItem
import com.example.newproj.data.model.WishPriority
import com.example.newproj.data.model.WishSortOption
import com.example.newproj.data.repository.WishListRepository
import com.example.newproj.data.storage.ImageStorageHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class WishListUiState(
    val holidays: List<Holiday> = emptyList(),
    val selectedHolidayId: Long? = null,
    val nearestHoliday: Holiday? = null,
    val wishes: List<WishItem> = emptyList(),
    val stats: HolidayStats = HolidayStats(),
    val totalWishesCount: Int = 0,
    val searchQuery: String = "",
    val sortOption: WishSortOption = WishSortOption.PRIORITY_DESC,
    val onlyPending: Boolean = false,
    val isLoading: Boolean = true,
    val snackbarMessage: String? = null
) {
    val activeHoliday: Holiday?
        get() = holidays.firstOrNull { it.id == selectedHolidayId }
}

class WishListViewModel(application: Application) : AndroidViewModel(application) {

    private val dbHelper = WishListDbHelper(application)
    private val repository = WishListRepository(dbHelper)
    private val imageStorage = ImageStorageHelper(application)

    private val _uiState = MutableStateFlow(WishListUiState())
    val uiState: StateFlow<WishListUiState> = _uiState.asStateFlow()

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            val data = withContext(Dispatchers.IO) {
                val holidays = repository.getAllHolidays()
                val now = System.currentTimeMillis()
                val nearest = holidays.firstOrNull { it.targetDateMillis >= now - DAY_MILLIS }
                    ?: holidays.firstOrNull()
                val defaultSelectedId = nearest?.id
                val wishes = repository.getWishes(
                    holidayId = defaultSelectedId,
                    searchQuery = "",
                    sortOption = WishSortOption.PRIORITY_DESC,
                    onlyPending = false
                )
                val stats = repository.getStats(defaultSelectedId)
                val allStats = repository.getStats(null)
                LoadedData(holidays, nearest, defaultSelectedId, wishes, stats, allStats.totalCount)
            }
            _uiState.update {
                it.copy(
                    holidays = data.holidays,
                    nearestHoliday = data.nearest,
                    selectedHolidayId = data.selectedId,
                    wishes = data.wishes,
                    stats = data.stats,
                    totalWishesCount = data.totalCount,
                    isLoading = false
                )
            }
        }
    }

    fun selectHoliday(holidayId: Long?) {
        _uiState.update { it.copy(selectedHolidayId = holidayId) }
        refreshWishesAndStats()
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        refreshWishesAndStats()
    }

    fun updateSortOption(option: WishSortOption) {
        _uiState.update { it.copy(sortOption = option) }
        refreshWishesAndStats()
    }

    fun toggleOnlyPending() {
        _uiState.update { it.copy(onlyPending = !it.onlyPending) }
        refreshWishesAndStats()
    }

    fun saveWish(
        editingWish: WishItem?,
        holidayId: Long,
        title: String,
        description: String,
        price: Double,
        priority: WishPriority,
        storeNote: String,
        selectedArtwork: GiftArtwork,
        pickedImageUri: Uri?,
        keepExistingFilePath: String?
    ) {
        viewModelScope.launch {
            val savedTitle = title.trim()
            withContext(Dispatchers.IO) {
                val (imageType, imageValue) = when {
                    pickedImageUri != null -> {
                        val savedPath = imageStorage.copyUriToInternalStorage(pickedImageUri)
                        if (savedPath != null) {
                            if (editingWish?.imageType == WishImageType.FILE) {
                                imageStorage.deleteFileIfOwned(editingWish.imageValue)
                            }
                            WishImageType.FILE to savedPath
                        } else {
                            WishImageType.PRESET to selectedArtwork.key
                        }
                    }
                    !keepExistingFilePath.isNullOrBlank() -> {
                        WishImageType.FILE to keepExistingFilePath
                    }
                    else -> {
                        if (editingWish?.imageType == WishImageType.FILE) {
                            imageStorage.deleteFileIfOwned(editingWish.imageValue)
                        }
                        WishImageType.PRESET to selectedArtwork.key
                    }
                }

                if (editingWish == null) {
                    repository.insertWish(
                        WishItem(
                            holidayId = holidayId,
                            title = savedTitle,
                            description = description.trim(),
                            price = price,
                            imageType = imageType,
                            imageValue = imageValue,
                            priority = priority,
                            storeNote = storeNote.trim()
                        )
                    )
                } else {
                    repository.updateWish(
                        editingWish.copy(
                            holidayId = holidayId,
                            title = savedTitle,
                            description = description.trim(),
                            price = price,
                            imageType = imageType,
                            imageValue = imageValue,
                            priority = priority,
                            storeNote = storeNote.trim()
                        )
                    )
                }
            }
            val msg = if (editingWish == null) {
                "Бажання «$savedTitle» додано до списку"
            } else {
                "Зміни для «$savedTitle» збережено"
            }
            _uiState.update { it.copy(selectedHolidayId = holidayId, snackbarMessage = msg) }
            refreshWishesAndStats()
        }
    }

    fun toggleWishFulfilled(wish: WishItem) {
        viewModelScope.launch {
            val nextState = !wish.isFulfilled
            withContext(Dispatchers.IO) {
                repository.setWishFulfilled(wish.id, nextState)
            }
            val msg = if (nextState) {
                "Бажання «${wish.title}» здійснено!"
            } else {
                "«${wish.title}» повернуто в очікування"
            }
            _uiState.update { it.copy(snackbarMessage = msg) }
            refreshWishesAndStats()
        }
    }

    fun deleteWish(wish: WishItem) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                if (wish.imageType == WishImageType.FILE) {
                    imageStorage.deleteFileIfOwned(wish.imageValue)
                }
                repository.deleteWish(wish.id)
            }
            _uiState.update { it.copy(snackbarMessage = "Видалено «${wish.title}»") }
            refreshWishesAndStats()
        }
    }

    fun addHoliday(
        name: String,
        targetDateMillis: Long,
        icon: HolidayIcon,
        accentColorHex: Long
    ) {
        viewModelScope.launch {
            val newId = withContext(Dispatchers.IO) {
                repository.insertHoliday(
                    Holiday(
                        name = name.trim(),
                        targetDateMillis = targetDateMillis,
                        icon = icon,
                        accentColorHex = accentColorHex
                    )
                )
            }
            val holidays = withContext(Dispatchers.IO) { repository.getAllHolidays() }
            val now = System.currentTimeMillis()
            val nearest = holidays.firstOrNull { it.targetDateMillis >= now - DAY_MILLIS }
                ?: holidays.firstOrNull()
            _uiState.update {
                it.copy(
                    holidays = holidays,
                    nearestHoliday = nearest,
                    selectedHolidayId = newId,
                    snackbarMessage = "Свято «${name.trim()}» створено"
                )
            }
            refreshWishesAndStats()
        }
    }

    fun deleteHoliday(holiday: Holiday) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val relatedWishes = repository.getWishes(holidayId = holiday.id)
                relatedWishes.filter { it.imageType == WishImageType.FILE }
                    .forEach { imageStorage.deleteFileIfOwned(it.imageValue) }
                repository.deleteHoliday(holiday.id)
            }
            val holidays = withContext(Dispatchers.IO) { repository.getAllHolidays() }
            val now = System.currentTimeMillis()
            val nearest = holidays.firstOrNull { it.targetDateMillis >= now - DAY_MILLIS }
                ?: holidays.firstOrNull()
            val nextSelected = if (_uiState.value.selectedHolidayId == holiday.id) {
                nearest?.id
            } else {
                _uiState.value.selectedHolidayId
            }
            _uiState.update {
                it.copy(
                    holidays = holidays,
                    nearestHoliday = nearest,
                    selectedHolidayId = nextSelected,
                    snackbarMessage = "Свято «${holiday.name}» видалено"
                )
            }
            refreshWishesAndStats()
        }
    }

    fun resetDemoData() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.resetToSampleData()
            }
            loadInitialData()
            _uiState.update { it.copy(snackbarMessage = "Демо-дані відновлено") }
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    private fun refreshWishesAndStats() {
        val current = _uiState.value
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                val holidays = repository.getAllHolidays()
                val wishes = repository.getWishes(
                    holidayId = current.selectedHolidayId,
                    searchQuery = current.searchQuery,
                    sortOption = current.sortOption,
                    onlyPending = current.onlyPending
                )
                val stats = repository.getStats(current.selectedHolidayId)
                val allStats = repository.getStats(null)
                val now = System.currentTimeMillis()
                val nearest = holidays.firstOrNull { it.targetDateMillis >= now - DAY_MILLIS }
                    ?: holidays.firstOrNull()
                LoadedData(holidays, nearest, current.selectedHolidayId, wishes, stats, allStats.totalCount)
            }
            _uiState.update {
                it.copy(
                    holidays = result.holidays,
                    nearestHoliday = result.nearest,
                    wishes = result.wishes,
                    stats = result.stats,
                    totalWishesCount = result.totalCount
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        dbHelper.close()
    }

    private data class LoadedData(
        val holidays: List<Holiday>,
        val nearest: Holiday?,
        val selectedId: Long?,
        val wishes: List<WishItem>,
        val stats: HolidayStats,
        val totalCount: Int
    )

    companion object {
        private const val DAY_MILLIS = 86_400_000L
    }
}
