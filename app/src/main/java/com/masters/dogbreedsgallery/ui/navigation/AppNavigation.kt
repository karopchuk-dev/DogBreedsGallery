package com.masters.dogbreedsgallery.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.masters.dogbreedsgallery.ui.screens.BreedListScreen
import com.masters.dogbreedsgallery.ui.screens.ApiKeyDialog
import com.masters.dogbreedsgallery.ui.viewmodel.ImageUiState
import com.masters.dogbreedsgallery.ui.viewmodel.BreedViewModel
import com.masters.dogbreedsgallery.ui.screens.BreedDetailsScreen
import com.masters.dogbreedsgallery.ui.screens.FavoritesScreen

@Composable
fun AppNavigation(
    viewModel: BreedViewModel,
    modifier: Modifier = Modifier
) {

    val backStack = rememberNavBackStack(BreedsRoute)
    var showApiKeyDialog by rememberSaveable { mutableStateOf(false) }
    val hasApiKey by viewModel.hasApiKey.collectAsStateWithLifecycle()

    NavDisplay(
        modifier = modifier.fillMaxSize(),
        backStack = backStack,
        onBack = {
            if (backStack.size > 1) {
                backStack.removeLastOrNull()
            }
        },
        entryProvider = entryProvider {

            entry<BreedsRoute> {

                val state by viewModel.uiState
                    .collectAsStateWithLifecycle()

                BreedListScreen(
                    state = state,
                    onSearchChange = viewModel::onSearchQueryChange,
                    onBreedClick = { id ->
                        backStack.add(DetailsRoute(id))
                    },
                    onFavoritesClick = {
                        backStack.add(FavoritesRoute)
                    },
                    onRefresh = viewModel::refreshBreeds,
                    onApiKeyClick = { showApiKeyDialog = true },
                    hasApiKey = hasApiKey
                )
            }

            entry<DetailsRoute> { route ->

                val breed by remember(route.breedId) {
                    viewModel.getBreed(route.breedId)
                }.collectAsStateWithLifecycle(initialValue = null)

                val images by remember(route.breedId) {
                    viewModel.getImages(route.breedId)
                }.collectAsStateWithLifecycle(
                    initialValue = emptyList()
                )

                val imageState by viewModel.imageState
                    .collectAsStateWithLifecycle()

                LaunchedEffect(route.breedId) {
                    viewModel.refreshImages(route.breedId)
                }

                BreedDetailsScreen(
                    breed = breed,
                    images = images,
                    imageState = if (imageState.breedId == route.breedId) imageState else ImageUiState(),
                    onBack = {
                        backStack.removeLastOrNull()
                    },
                    onFavoriteClick = {
                        viewModel.toggleFavorite(route.breedId)
                    },
                    onRetry = {
                        viewModel.refreshImages(route.breedId)
                    }
                )
            }

            entry<FavoritesRoute> {

                val favorites by viewModel.favorites
                    .collectAsStateWithLifecycle()

                FavoritesScreen(
                    favorites = favorites,
                    onBack = {
                        backStack.removeLastOrNull()
                    },
                    onBreedClick = { id ->
                        backStack.add(DetailsRoute(id))
                    },
                    onRemoveFavorite = viewModel::toggleFavorite
                )
            }
        }
    )
    if (showApiKeyDialog) {
        ApiKeyDialog(
            hasApiKey = hasApiKey,
            onDismiss = { showApiKeyDialog = false },
            onSave = { key ->
                viewModel.saveApiKey(key)
                showApiKeyDialog = false
            }
        )
    }

}