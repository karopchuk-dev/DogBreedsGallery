package com.masters.dogbreedsgallery.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.masters.dogbreedsgallery.data.local.BreedEntity
import com.masters.dogbreedsgallery.ui.theme.DogBreedsGalleryTheme
import com.masters.dogbreedsgallery.ui.viewmodel.BreedUiState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BreedListScreen(
    state: BreedUiState,
    onSearchChange: (String) -> Unit,
    onBreedClick: (Int) -> Unit,
    onFavoritesClick: () -> Unit,
    onRefresh: () -> Unit,
    onApiKeyClick: (() -> Unit)? = null,
    hasApiKey: Boolean = false
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Dog Breeds",
                style = MaterialTheme.typography.headlineSmall
            )

            OutlinedButton(onClick = onFavoritesClick) {
                Text("Favorites")
            }
        }

        if (onApiKeyClick != null) {
            TextButton(onClick = onApiKeyClick) {
                Text(if (hasApiKey) "API settings" else "Set API key")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Search breeds") },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (state.error != null) {

            Text(
                text = if (state.breeds.isEmpty()) {
                    "Unable to load breeds"
                } else {
                    "Update failed. Showing saved breeds."
                },
                color = MaterialTheme.colorScheme.error
            )

            Text(
                text = state.error.orEmpty(),
                style = MaterialTheme.typography.bodySmall
            )

            TextButton(onClick = onRefresh) {
                Text("Retry")
            }
        }

        PullToRefreshBox(
            isRefreshing = state.isLoading,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                if (state.breeds.isEmpty() && !state.isLoading) {

                    item {
                        Box(
                            modifier = Modifier.fillParentMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                if (state.error != null) {
                                    "Could not load breeds"
                                } else {
                                    "No breeds found"
                                }
                            )
                        }
                    }

                } else {

                    items(
                        items = state.breeds,
                        key = { it.id }
                    ) { breed ->

                        Box(
                            modifier = Modifier.animateItem()
                        ) {
                            BreedCard(
                                breed = breed,
                                onClick = {
                                    onBreedClick(breed.id)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BreedCard(
    breed: BreedEntity,
    onClick: () -> Unit
) {

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            BreedPhoto(
                url = breed.imageUrl,
                description = breed.name,
                modifier = Modifier.size(100.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = breed.name,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = breed.lifeSpan ?: "",
                    style = MaterialTheme.typography.bodyMedium
                )

                if (breed.isFavorite) {
                    Text("♥ Favorite")
                }
            }
        }
    }
}

@Composable
fun BreedPhoto(
    url: String?,
    description: String,
    modifier: Modifier = Modifier
) {

    var loading by remember(url) {
        mutableStateOf(!url.isNullOrBlank())
    }

    var failed by remember(url) {
        mutableStateOf(url.isNullOrBlank())
    }

    val placeholder = ColorPainter(
        MaterialTheme.colorScheme.surfaceVariant
    )

    Box(
        modifier = modifier.background(
            MaterialTheme.colorScheme.surfaceVariant
        ),
        contentAlignment = Alignment.Center
    ) {

        if (!url.isNullOrBlank()) {

            AsyncImage(
                model = url,
                contentDescription = description,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                placeholder = placeholder,
                error = placeholder,
                onLoading = {
                    loading = true
                    failed = false
                },
                onSuccess = {
                    loading = false
                    failed = false
                },
                onError = {
                    loading = false
                    failed = true
                }
            )
        }

        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp)
            )
        }

        if (failed) {
            Text("No image")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BreedListPreview() {

    DogBreedsGalleryTheme {

        BreedListScreen(
            state = BreedUiState(
                breeds = listOf(
                    BreedEntity(
                        id = 1,
                        name = "Golden Retriever",
                        temperament = "Friendly",
                        origin = "Scotland",
                        lifeSpan = "10–12 years",
                        description = null,
                        imageUrl = null
                    ),
                    BreedEntity(
                        id = 2,
                        name = "German Shepherd",
                        temperament = "Intelligent",
                        origin = "Germany",
                        lifeSpan = "9–13 years",
                        description = null,
                        imageUrl = null
                    )
                ),
                isLoading = false
            ),
            onSearchChange = {},
            onBreedClick = {},
            onFavoritesClick = {},
            onRefresh = {}

        )
    }
}