package uk.ac.tees.mad.f5485349

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

object Routes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val DETAIL = "detail/{spotId}"
    const val FAVOURITES = "favourites"
    fun detail(id: Int) = "detail/$id"
}

@Composable
fun AppNavHost() {
    val nav = rememberNavController()
    val vm: FavouritesViewModel = viewModel()
    val favourites by vm.favourites.collectAsState()
    val spotsVm: SpotsViewModel = viewModel()
    val spots by spotsVm.spots.collectAsState()
    val loadState by spotsVm.state.collectAsState()

    NavHost(navController = nav, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) {
            SplashScreen(onFinished = {
                nav.navigate(Routes.HOME) { popUpTo(Routes.SPLASH) { inclusive = true } }
            })
        }
        composable(Routes.HOME) {
            HomeScreen(
                spots = spots,
                loadState = loadState,
                onRetry = { spotsVm.load() },
                favouriteIds = favourites.map { it.spotId }.toSet(),
                onSpotClick = { nav.navigate(Routes.detail(it)) },
                onFavourites = { nav.navigate(Routes.FAVOURITES) }
            )
        }
        composable(
            Routes.DETAIL,
            arguments = listOf(navArgument("spotId") { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt("spotId") ?: -1
            val isFav by remember(id) { vm.isFavourite(id) }.collectAsState(initial = false)
            DetailScreen(
                spotId = id,
                spots = spots,
                isFavourite = isFav,
                onToggleFavourite = { vm.toggle(it, isFav) },
                onBack = { nav.popBackStack() }
            )
        }
        composable(Routes.FAVOURITES) {
            FavouritesScreen(
                favourites = favourites,
                onSpotClick = { nav.navigate(Routes.detail(it)) },
                onRemove = { vm.remove(it) },
                onBack = { nav.popBackStack() }
            )
        }
    }
}
