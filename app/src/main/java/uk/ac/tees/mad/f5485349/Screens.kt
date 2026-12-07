package uk.ac.tees.mad.f5485349

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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

@Composable
private fun LoadStatusRow(loadState: LoadState, onRetry: () -> Unit) {
    when (loadState) {
        LoadState.LOADING -> Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            Spacer(Modifier.width(12.dp))
            Text("Loading spots...")
        }
        LoadState.ONLINE -> Text(
            "Loaded from web service",
            style = MaterialTheme.typography.bodySmall
        )
        LoadState.CACHED -> Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Offline - showing saved spots", Modifier.weight(1f))
            TextButton(onClick = onRetry) { Text("Retry") }
        }
        LoadState.OFFLINE -> Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Offline - showing sample data", Modifier.weight(1f))
            TextButton(onClick = onRetry) { Text("Retry") }
        }
    }
}

@Composable
private fun LocationStatusRow(
    status: LocationStatus,
    onAllow: () -> Unit,
    onSkip: () -> Unit
) {
    when (status) {
        LocationStatus.NOT_ASKED -> Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Show spots near you?", style = MaterialTheme.typography.titleMedium)
                Text("StudySpot uses your approximate location only to sort the list by distance. It stays on your phone and is never stored or sent.")
                Row {
                    TextButton(onClick = onAllow) { Text("Allow") }
                    TextButton(onClick = onSkip) { Text("Not now") }
                }
            }
        }
        LocationStatus.FINDING -> Text("Finding your location...")
        LocationStatus.OK -> Text(
            "Sorted by distance from you",
            style = MaterialTheme.typography.bodySmall
        )
        LocationStatus.DENIED -> Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Location off - showing all spots", Modifier.weight(1f))
            TextButton(onClick = onAllow) { Text("Turn on") }
        }
        LocationStatus.UNAVAILABLE -> Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Could not get your location", Modifier.weight(1f))
            TextButton(onClick = onAllow) { Text("Try again") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    spots: List<Spot>,
    loadState: LoadState,
    onRetry: () -> Unit,
    userLocation: Pair<Double, Double>?,
    locationStatus: LocationStatus,
    onAllowLocation: () -> Unit,
    onSkipLocation: () -> Unit,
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
        // Pair each spot with its distance (if known) and sort by nearest.
        val rows = spots
            .map { spot -> spot to userLocation?.let { distanceToSpot(spot, it.first, it.second) } }
            .let { list -> if (userLocation == null) list else list.sortedBy { it.second ?: Double.MAX_VALUE } }

        // Everything is inside one LazyColumn, so the whole screen scrolls (works in landscape).
        LazyColumn(
            Modifier.padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { LoadStatusRow(loadState, onRetry) }
            item { LocationStatusRow(locationStatus, onAllowLocation, onSkipLocation) }
            items(rows) { (spot, distance) ->
                Card(Modifier.fillMaxWidth().clickable { onSpotClick(spot.id) }) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(spot.name, style = MaterialTheme.typography.titleMedium)
                            Text("${spot.location} • ${spot.noiseLevel}")
                            if (distance != null) {
                                Text(
                                    "${formatDistance(distance)} away",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        if (spot.id in favouriteIds) {
                            Text(
                                "♥",
                                modifier = Modifier.semantics { contentDescription = "Saved as favourite" },
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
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
    // Photo is kept in memory only (not saved), so no storage or camera permission is needed.
    var photo by remember { mutableStateOf<Bitmap?>(null) }
    var cameraError by remember { mutableStateOf(false) }
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap -> if (bitmap != null) photo = bitmap }
    Scaffold(topBar = {
        TopAppBar(
            title = { Text(spot?.name ?: "Not found") },
            navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }
        )
    }) { padding ->
        // verticalScroll lets the user reach the buttons and photo in landscape.
        Column(
            Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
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
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = {
                    try {
                        cameraError = false
                        cameraLauncher.launch(null)
                    } catch (e: Exception) {
                        cameraError = true // no camera app on this device
                    }
                }) { Text("Take a photo of this spot") }
                if (cameraError) Text("No camera app available on this device.")
                photo?.let { bmp ->
                    Spacer(Modifier.height(12.dp))
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Photo of ${spot.name}",
                        modifier = Modifier.fillMaxWidth().height(220.dp),
                        contentScale = ContentScale.Fit
                    )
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