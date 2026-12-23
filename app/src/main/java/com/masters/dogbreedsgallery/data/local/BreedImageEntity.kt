package com.masters.dogbreedsgallery.data.local

import androidx.room.Entity

@Entity(
    tableName = "breed_images",
    primaryKeys = ["breedId", "imageId"]
)
data class BreedImageEntity(
    val breedId: Int,
    val imageId: String,
    val url: String
)