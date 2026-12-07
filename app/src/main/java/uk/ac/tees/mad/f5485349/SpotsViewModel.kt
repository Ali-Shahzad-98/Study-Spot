package uk.ac.tees.mad.f5485349

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

enum class LoadState { LOADING, ONLINE, CACHED, OFFLINE }

class SpotsViewModel(app: Application) : AndroidViewModel(app) {
    // Sprint 5: last downloaded spots are kept in a private file for offline use.
    private val cache = SpotCache(File(app.filesDir, "spots_cache.json"))

    // Start with cached spots if there are any, otherwise the sample data.
    private val _spots = MutableStateFlow(cache.load() ?: SpotRepository.getAll())
    val spots: StateFlow<List<Spot>> = _spots

    private val _state = MutableStateFlow(LoadState.LOADING)
    val state: StateFlow<LoadState> = _state

    // The user's location. Kept in memory only, never stored or sent.
    private val _userLocation = MutableStateFlow<Pair<Double, Double>?>(null)
    val userLocation: StateFlow<Pair<Double, Double>?> = _userLocation

    private val _locationStatus = MutableStateFlow(LocationStatus.NOT_ASKED)
    val locationStatus: StateFlow<LocationStatus> = _locationStatus

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.value = LoadState.LOADING
            try {
                val json = fetchSpotsJson()
                val web = parseSpots(json)
                if (web.isEmpty()) throw IllegalStateException("No spots received")
                cache.save(json)
                _spots.value = web
                _state.value = LoadState.ONLINE
            } catch (e: Exception) {
                // No internet, bad JSON or server problem: cache first, then sample data.
                val cached = cache.load()
                if (cached != null) {
                    _spots.value = cached
                    _state.value = LoadState.CACHED
                } else {
                    _spots.value = SpotRepository.getAll()
                    _state.value = LoadState.OFFLINE
                }
            }
        }
    }

    fun setLocationStatus(status: LocationStatus) { _locationStatus.value = status }

    fun setLocation(lat: Double, lon: Double) {
        _userLocation.value = lat to lon
        _locationStatus.value = LocationStatus.OK
    }
}