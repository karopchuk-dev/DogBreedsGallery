package com.masters.dogbreedsgallery.data.remote

class RemoteDataSource(
    private val api: DogApi
) {

    suspend fun getBreeds(): List<BreedDto> {
        return api.getBreeds()
    }

    suspend fun getBreedImages(
        breedId: Int
    ): List<DogImageDto> {
        return api.getImages(breedId)
    }
}