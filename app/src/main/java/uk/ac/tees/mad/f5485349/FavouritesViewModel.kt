package uk.ac.tees.mad.f5485349

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavouritesViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).favouriteDao()

    val favourites: StateFlow<List<FavouriteSpot>> = dao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun isFavourite(id: Int): Flow<Boolean> = dao.isFavourite(id)

    fun toggle(spot: Spot, currentlyFavourite: Boolean) {
        viewModelScope.launch {
            if (currentlyFavourite) {
                dao.deleteById(spot.id)
            } else {
                dao.insert(FavouriteSpot(spot.id, spot.name, spot.location, spot.noiseLevel))
            }
        }
    }

    fun remove(id: Int) {
        viewModelScope.launch { dao.deleteById(id) }
    }
}
