package com.masters.dogbreedsgallery.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.masters.dogbreedsgallery.data.local.BreedEntity
import com.masters.dogbreedsgallery.data.local.BreedImageEntity
import com.masters.dogbreedsgallery.ui.theme.DogBreedsGalleryTheme
import com.masters.dogbreedsgallery.ui.viewmodel.ImageUiState

@Composable
fun BreedDetailsScreen(
    breed: BreedEntity?,
    images: List<BreedImageEntity>,
    imageState: ImageUiState,
    onBack: () -> Unit,
    onFavoriteClick: () -> Unit,
    onRetry: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        TextButton(onClick = onBack) {
            Text("← Back")
        }

        if (breed == null) {
            Text("Breed information is unavailable")
            return@Column
        }

        Text(
            text = breed.name,
            style = MaterialTheme.typography.headlineMedium
        )

        val urls = images
            .map { it.url }
            .filter { it.isNotBlank() }
            .distinct()
            .ifEmpty {
                listOfNotNull(breed.imageUrl)
            }

        if (urls.isNotEmpty()) {

            val pagerState = rememberPagerState(
                pageCount = { urls.size }
            )

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
            ) { page ->

                BreedPhoto(
                    url = urls.getOrNull(page),
                    description = breed.name,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Text(
                text = "${(pagerState.currentPage + 1).coerceAtMost(urls.size)} / ${urls.size}",
                modifier = Modifier.align(
                    Alignment.CenterHorizontally
                )
            )

        } else {

            BreedPhoto(
                url = null,
                description = breed.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
            )
        }

        if (imageState.isLoading) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (imageState.error != null) {
            Text(imageState.error, color = MaterialTheme.colorScheme.error)

            TextButton(onClick = onRetry) {
                Text("Retry")
            }
        }

        Button(
            onClick = onFavoriteClick,
            modifier = Modifier.fillMaxWidth()
        ) {

            Text(
                if (breed.isFavorite) {
                    "♥ Remove from favorites"
                } else {
                    "♡ Add to favorites"
                }
            )
        }

        HorizontalDivider()

        Text(
            text = "Origin",
            style = MaterialTheme.typography.titleMedium
        )

        Text(breed.origin ?: "Unknown")

        Text(
            text = "Life span",
            style = MaterialTheme.typography.titleMedium
        )

        Text(breed.lifeSpan ?: "Unknown")

        Text(
            text = "Temperament",
            style = MaterialTheme.typography.titleMedium
        )

        Text(breed.temperament ?: "Unknown")

        Text(
            text = "Description",
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            breed.description ?: "Description unavailable"
        )
    }
}

@Preview(
    showBackground = true,
    widthDp = 360,
    heightDp = 720
)
@Composable
fun BreedDetailsPreview() {

    DogBreedsGalleryTheme {

        BreedDetailsScreen(
            breed = BreedEntity(
                id = 1,
                name = "Golden Retriever",
                temperament = "Friendly, intelligent",
                origin = "Scotland",
                lifeSpan = "10–12 years",
                description = "A friendly family dog.",
                imageUrl = null
            ),
            images = emptyList(),
            imageState = ImageUiState(),
            onBack = {},
            onFavoriteClick = {},
            onRetry = {}
        )
    }
}