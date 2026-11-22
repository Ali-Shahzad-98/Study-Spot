package uk.ac.tees.mad.f5485349

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(1500)
        onFinished()
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("StudySpot", style = MaterialTheme.typography.displayMedium)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    spots: List<Spot>,
    loadState: LoadState,
    onRetry: () -> Unit,
    favouriteIds: Set<Int>,
    onSpotClick: (Int) -> Unit,
    onFavourites: () -> Unit
) {
    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Study Spots") },
            actions = { TextButton(onClick = onFavourites) { Text("Favourites (${favouriteIds.size})") } }
        )
    }) { padding ->
        Column(Modifier.padding(padding)) {
            when (loadState) {
                LoadState.LOADING -> Row(
                    Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(12.dp))
                    Text("Loading spots...")
                }
                LoadState.OFFLINE -> Row(
                    Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Offline - showing sample data", Modifier.weight(1f))
                    TextButton(onClick = onRetry) { Text("Retry") }
                }
                LoadState.ONLINE -> Text(
                    "Loaded from web service",
                    Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            LazyColumn(
                Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(spots) { spot ->
                    Card(Modifier.fillMaxWidth().clickable { onSpotClick(spot.id) }) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(spot.name, style = MaterialTheme.typography.titleMedium)
                                Text("${spot.location} • ${spot.noiseLevel}")
                            }
                            if (spot.id in favouriteIds) {
                                Text("♥", style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    spotId: Int,
    spots: List<Spot>,
    isFavourite: Boolean,
    onToggleFavourite: (Spot) -> Unit,
    onBack: () -> Unit
) {
    val spot = spots.find { it.id == spotId }
    Scaffold(topBar = {
        TopAppBar(
            title = { Text(spot?.name ?: "Not found") },
            navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }
        )
    }) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            if (spot == null) {
                Text("Sorry, that spot could not be found.")
            } else {
                Text("Location: ${spot.location}")
                Text("Noise level: ${spot.noiseLevel}")
                Spacer(Modifier.height(8.dp))
                Text(spot.description)
                Spacer(Modifier.height(16.dp))
                Button(onClick = { onToggleFavourite(spot) }) {
                    Text(if (isFavourite) "Remove from favourites" else "Save to favourites")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavouritesScreen(
    favourites: List<FavouriteSpot>,
    onSpotClick: (Int) -> Unit,
    onRemove: (Int) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Favourites") },
            navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }
        )
    }) { padding ->
        if (favourites.isEmpty()) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No favourites yet. Open a spot and tap Save.")
            }
        } else {
            LazyColumn(
                Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(favourites, key = { it.spotId }) { fav ->
                    Card(Modifier.fillMaxWidth().clickable { onSpotClick(fav.spotId) }) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(fav.name, style = MaterialTheme.typography.titleMedium)
                                Text("${fav.location} • ${fav.noiseLevel}")
                            }
                            TextButton(onClick = { onRemove(fav.spotId) }) { Text("Remove") }
                        }
                    }
                }
            }
        }
    }
}
