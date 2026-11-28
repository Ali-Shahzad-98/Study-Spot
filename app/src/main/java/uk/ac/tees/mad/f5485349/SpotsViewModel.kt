package uk.ac.tees.mad.f5485349

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

enum class LoadState { LOADING, ONLINE, OFFLINE }

class SpotsViewModel : ViewModel() {
    // Starts with the sample data so the list is never empty.
    private val _spots = MutableStateFlow(SpotRepository.getAll())
    val spots: StateFlow<List<Spot>> = _spots

    private val _state = MutableStateFlow(LoadState.LOADING)
    val state: StateFlow<LoadState> = _state

    // Sprint 4: the user's location. Kept in memory only, never stored or sent.
    private val _userLocation = MutableStateFlow<Pair<Double, Double>?>(null)
    val userLocation: StateFlow<Pair<Double, Double>?> = _userLocation

    private val _locationStatus = MutableStateFlow(LocationStatus.NOT_ASKED)
    val locationStatus: StateFlow<LocationStatus> = _locationStatus

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.value = LoadState.LOADING
            try {
                val web = fetchSpotsFromWeb()
                if (web.isEmpty()) throw IllegalStateException("No spots received")
                _spots.value = web
                _state.value = LoadState.ONLINE
            } catch (e: Exception) {
                // No internet, bad JSON or server problem: use the sample data.
                _spots.value = SpotRepository.getAll()
                _state.value = LoadState.OFFLINE
            }
        }
    }

    fun setLocationStatus(status: LocationStatus) { _locationStatus.value = status }

    fun setLocation(lat: Double, lon: Double) {
        _userLocation.value = lat to lon
        _locationStatus.value = LocationStatus.OK
    }
}