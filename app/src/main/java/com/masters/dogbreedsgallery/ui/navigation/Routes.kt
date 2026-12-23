package com.masters.dogbreedsgallery.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object BreedsRoute : NavKey

@Serializable
data class DetailsRoute(
    val breedId: Int
) : NavKey

@Serializable
data object FavoritesRoute : NavKey