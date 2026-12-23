package com.masters.dogbreedsgallery.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.masters.dogbreedsgallery.data.local.BreedEntity
import com.masters.dogbreedsgallery.ui.theme.DogBreedsGalleryTheme
import com.masters.dogbreedsgallery.ui.viewmodel.BreedUiState
import com.masters.dogbreedsgallery.ui.viewmodel.ImageUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Preview(
    name = "Interactive Gallery",
    showBackground = true,
    widthDp = 360,
    heightDp = 720
)
@Composable
fun GalleryInteractivePreview() {

    var screen by remember { mutableStateOf("list") }
    var previousScreen by remember { mutableStateOf("list") }
    var selectedId by remember { mutableIntStateOf(1) }
    var query by remember { mutableStateOf("") }
    var refreshing by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    var breeds by remember {

        mutableStateOf(
            listOf(
                BreedEntity(
                    id = 1,
                    name = "Golden Retriever",
                    temperament = "Friendly, intelligent",
                    origin = "Scotland",
                    lifeSpan = "10–12 years",
                    description = "A friendly family dog.",
                    imageUrl = null
                ),
                BreedEntity(
                    id = 2,
                    name = "German Shepherd",
                    temperament = "Loyal, intelligent",
                    origin = "Germany",
                    lifeSpan = "9–13 years",
                    description = "An active and loyal dog.",
                    imageUrl = null
                ),
                BreedEntity(
                    id = 3,
                    name = "Labrador Retriever",
                    temperament = "Friendly, playful",
                    origin = "Canada",
                    lifeSpan = "10–12 years",
                    description = "A playful and friendly dog.",
                    imageUrl = null
                )
            )
        )
    }

    fun toggleFavorite(id: Int) {
        breeds = breeds.map { breed ->

            if (breed.id == id) {
                breed.copy(
                    isFavorite = !breed.isFavorite
                )
            } else {
                breed
            }
        }
    }

    fun refresh() {

        if (refreshing) return

        scope.launch {
            refreshing = true
            delay(1000)
            refreshing = false
        }
    }

    DogBreedsGalleryTheme {

        Surface(
            modifier = Modifier.fillMaxSize()
        ) {

            when (screen) {

                "list" -> {

                    BreedListScreen(
                        state = BreedUiState(
                            breeds = breeds.filter {
                                it.name.contains(
                                    query,
                                    ignoreCase = true
                                )
                            },
                            searchQuery = query,
                            isLoading = refreshing
                        ),
                        onSearchChange = {
                            query = it
                        },
                        onBreedClick = { id ->
                            selectedId = id
                            previousScreen = "list"
                            screen = "details"
                        },
                        onFavoritesClick = {
                            screen = "favorites"
                        },
                        onRefresh = {
                            refresh()
                        }
                    )
                }

                "details" -> {

                    BreedDetailsScreen(
                        breed = breeds.find {
                            it.id == selectedId
                        },
                        images = emptyList(),
                        imageState = ImageUiState(),
                        onBack = {
                            screen = previousScreen
                        },
                        onFavoriteClick = {
                            toggleFavorite(selectedId)
                        },
                        onRetry = {}
                    )
                }

                "favorites" -> {

                    FavoritesScreen(
                        favorites = breeds.filter {
                            it.isFavorite
                        },
                        onBack = {
                            screen = "list"
                        },
                        onBreedClick = { id ->
                            selectedId = id
                            previousScreen = "favorites"
                            screen = "details"
                        },
                        onRemoveFavorite = { id ->
                            toggleFavorite(id)
                        }
                    )
                }
            }
        }
    }
}