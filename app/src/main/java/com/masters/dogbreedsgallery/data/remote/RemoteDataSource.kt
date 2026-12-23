package com.masters.dogbreedsgallery.data.remote

import android.util.Log

class RemoteDataSource(
    private val api: DogApi
) {

    suspend fun getBreeds(): List<BreedDto> {
        return api.getBreeds().also {
            Log.d("DogAPI", "Loaded breeds: ${it.size}")
        }
    }

    suspend fun getBreedImages(
        breedId: Int
    ): List<DogImageDto> {
        return api.getImages(breedId).also {
            Log.d("DogAPI", "Loaded images: ${it.size}")
        }
    }
}