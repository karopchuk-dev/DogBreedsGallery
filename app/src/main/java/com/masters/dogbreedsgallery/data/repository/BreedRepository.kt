package com.masters.dogbreedsgallery.data.repository

import com.masters.dogbreedsgallery.data.local.BreedEntity
import com.masters.dogbreedsgallery.data.local.BreedImageEntity
import com.masters.dogbreedsgallery.data.local.LocalDataSource
import com.masters.dogbreedsgallery.data.remote.RemoteDataSource

class BreedRepository(
    private val local: LocalDataSource,
    private val remote: RemoteDataSource
) {

    fun getBreeds() = local.getBreeds()

    fun getBreed(id: Int) = local.getBreed(id)

    fun getFavorites() = local.getFavorites()

    fun getImages(breedId: Int) =
        local.getImages(breedId)

    suspend fun refreshBreeds() {
        val breeds = remote.getBreeds().map { dto ->

            BreedEntity(
                id = dto.id,
                name = dto.name,
                temperament = dto.temperament,
                origin = dto.origin,
                lifeSpan = dto.lifeSpan,
                description = dto.description,
                imageUrl = dto.image?.url
                    ?: dto.referenceImageId?.let {
                        "https://cdn2.thedogapi.com/images/$it.jpg"
                    }
            )
        }

        local.saveBreeds(breeds)
    }

    suspend fun refreshImages(breedId: Int) {
        val images = remote.getBreedImages(breedId)
            .map { dto ->
                BreedImageEntity(
                    breedId = breedId,
                    imageId = dto.id,
                    url = dto.url
                )
            }

        if (images.isNotEmpty()) {
            local.saveImages(breedId, images)
        }
    }

    suspend fun toggleFavorite(id: Int) {
        local.toggleFavorite(id)
    }
}