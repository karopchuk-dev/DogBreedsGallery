package com.masters.dogbreedsgallery.data.local

class LocalDataSource(
    private val dao: BreedDao
) {

    fun getBreeds() = dao.getBreeds()

    fun getBreed(id: Int) = dao.getBreed(id)

    fun getFavorites() = dao.getFavorites()

    fun getImages(breedId: Int) =
        dao.getImages(breedId)

    suspend fun saveBreeds(
        breeds: List<BreedEntity>
    ) {
        dao.saveBreeds(breeds)
    }

    suspend fun toggleFavorite(id: Int) {
        dao.toggleFavorite(id)
    }

    suspend fun saveImages(
        breedId: Int,
        images: List<BreedImageEntity>
    ) {
        dao.saveImages(breedId, images)
    }
}