package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface ForecastState {
    object Idle : ForecastState
    object Loading : ForecastState
    data class Success(val data: ForecastData) : ForecastState
    data class Error(val message: String) : ForecastState
}

enum class SectionTab {
    FORECAST,
    SEARCH,
    SOURCES
}

class SurfViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = SurfRepository(application, db.surfSpotDao())

    // Bottom Navigation Tab State
    private val _activeTab = MutableStateFlow(SectionTab.FORECAST)
    val activeTab: StateFlow<SectionTab> = _activeTab.asStateFlow()

    // Database flow read
    val allSpots: StateFlow<List<SurfSpot>> = repository.allSpotsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentSpots: StateFlow<List<SurfSpot>> = repository.recentSpotsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selected Spot & Forecast State
    private val _selectedSpot = MutableStateFlow<SurfSpot?>(null)
    val selectedSpot: StateFlow<SurfSpot?> = _selectedSpot.asStateFlow()

    private val _selectedDate = MutableStateFlow("TUE 13") // Represents "TUE 13" as selected in mockup
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _forecastState = MutableStateFlow<ForecastState>(ForecastState.Idle)
    val forecastState: StateFlow<ForecastState> = _forecastState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        viewModelScope.launch {
            // First time initializer
            repository.allSpotsFlow.first().let { currentList ->
                if (currentList.isEmpty()) {
                    repository.populateInitialSpots()
                }
            }
        }
    }

    fun selectTab(tab: SectionTab) {
        _activeTab.value = tab
        if (tab == SectionTab.FORECAST) {
            // Return to master list when clicking forecast tab
            _selectedSpot.value = null
            _forecastState.value = ForecastState.Idle
        }
    }

    fun deselectSpot() {
        _selectedSpot.value = null
        _forecastState.value = ForecastState.Idle
    }

    fun searchLocation(query: String) {
        _searchQuery.value = query
        if (query.isBlank()) return
        
        viewModelScope.launch {
            _forecastState.value = ForecastState.Loading
            // Create a temporary SurfSpot entity for searched locations
            val spotName = query.trim().replaceFirstChar { it.uppercase() }
            val spot = SurfSpot(
                id = spotName.lowercase().replace(" ", "_"),
                name = spotName,
                locationName = "$spotName, CA",
                latitude = 34.0,
                longitude = -118.0,
                condition = "Fair",
                waveHeight = "1.5-2.0m",
                wavePeriod = "12s",
                distanceKm = 12.5,
                isRecent = true,
                isFavorite = false
            )
            repository.saveSpot(spot)
            _selectedSpot.value = spot
            fetchForecast(spot.name, _selectedDate.value)
        }
    }

    fun selectSpot(spot: SurfSpot) {
        _selectedSpot.value = spot
        viewModelScope.launch {
            repository.markSpotAsRecent(spot.id)
            fetchForecast(spot.name, _selectedDate.value)
        }
    }

    fun changeDate(dateLabel: String) {
        _selectedDate.value = dateLabel
        val spot = _selectedSpot.value
        if (spot != null) {
            viewModelScope.launch {
                fetchForecast(spot.name, dateLabel)
            }
        }
    }

    private suspend fun fetchForecast(spotName: String, date: String) {
        _forecastState.value = ForecastState.Loading
        try {
            val data = repository.getForecast(spotName, date)
            _forecastState.value = ForecastState.Success(data)
        } catch (e: Exception) {
            _forecastState.value = ForecastState.Error(e.message ?: "Unknown Error occurred")
        }
    }

    fun toggleFavorite(spot: SurfSpot) {
        viewModelScope.launch {
            val updated = spot.copy(isFavorite = !spot.isFavorite)
            db.surfSpotDao().updateSpot(updated)
            if (_selectedSpot.value?.id == spot.id) {
                _selectedSpot.value = updated
            }
        }
    }
}
