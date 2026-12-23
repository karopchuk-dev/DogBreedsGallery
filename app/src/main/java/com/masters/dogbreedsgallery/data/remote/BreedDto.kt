package com.masters.dogbreedsgallery.data.remote

import com.squareup.moshi.Json

data class BreedDto(
    val id: Int,
    val name: String,
    val temperament: String? = null,
    val origin: String? = null,

    @Json(name = "life_span")
    val lifeSpan: String? = null,

    val description: String? = null,

    @Json(name = "reference_image_id")
    val referenceImageId: String? = null,

    val image: DogImageDto? = null
)

data class DogImageDto(
    val id: String,
    val url: String
)