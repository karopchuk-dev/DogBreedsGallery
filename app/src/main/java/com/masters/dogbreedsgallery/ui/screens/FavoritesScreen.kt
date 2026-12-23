package com.masters.dogbreedsgallery.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.masters.dogbreedsgallery.data.local.BreedEntity
import com.masters.dogbreedsgallery.ui.theme.DogBreedsGalleryTheme

@Composable
fun FavoritesScreen(
    favorites: List<BreedEntity>,
    onBack: () -> Unit,
    onBreedClick: (Int) -> Unit,
    onRemoveFavorite: (Int) -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        TextButton(onClick = onBack) {
            Text("← Back")
        }

        Text(
            text = "Favorites",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (favorites.isEmpty()) {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("No favorite breeds yet")
            }

        } else {

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                items(
                    items = favorites,
                    key = { it.id }
                ) { breed ->

                    Column(
                        modifier = Modifier.animateItem()
                    ) {

                        BreedCard(
                            breed = breed,
                            onClick = {
                                onBreedClick(breed.id)
                            }
                        )

                        TextButton(
                            onClick = {
                                onRemoveFavorite(breed.id)
                            },
                            modifier = Modifier.align(
                                Alignment.End
                            )
                        ) {
                            Text("Remove")
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FavoritesPreview() {

    DogBreedsGalleryTheme {

        FavoritesScreen(
            favorites = listOf(
                BreedEntity(
                    id = 1,
                    name = "Golden Retriever",
                    temperament = "Friendly",
                    origin = "Scotland",
                    lifeSpan = "10–12 years",
                    description = null,
                    imageUrl = null,
                    isFavorite = true
                )
            ),
            onBack = {},
            onBreedClick = {},
            onRemoveFavorite = {}
        )
    }
}