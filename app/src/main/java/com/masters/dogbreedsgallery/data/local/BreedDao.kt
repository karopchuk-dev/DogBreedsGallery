package com.masters.dogbreedsgallery.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
abstract class BreedDao {

    @Query("SELECT * FROM breeds ORDER BY name")
    abstract fun getBreeds(): Flow<List<BreedEntity>>

    @Query("SELECT * FROM breeds WHERE id = :id")
    abstract fun getBreed(id: Int): Flow<BreedEntity?>

    @Query("SELECT * FROM breeds WHERE isFavorite = 1 ORDER BY name")
    abstract fun getFavorites(): Flow<List<BreedEntity>>

    @Query("SELECT id FROM breeds WHERE isFavorite = 1")
    abstract suspend fun getFavoriteIds(): List<Int>

    @Upsert
    abstract suspend fun upsertBreeds(
        breeds: List<BreedEntity>
    )

    @Transaction
    open suspend fun saveBreeds(breeds: List<BreedEntity>) {
        val favoriteIds = getFavoriteIds().toSet()

        upsertBreeds(
            breeds.map { breed ->
                breed.copy(
                    isFavorite = breed.id in favoriteIds
                )
            }
        )
    }

    @Query("UPDATE breeds SET isFavorite = NOT isFavorite WHERE id = :id")
    abstract suspend fun toggleFavorite(id: Int)

    @Query("SELECT * FROM breed_images WHERE breedId = :breedId")
    abstract fun getImages(
        breedId: Int
    ): Flow<List<BreedImageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertImages(
        images: List<BreedImageEntity>
    )

    @Query("DELETE FROM breed_images WHERE breedId = :breedId")
    abstract suspend fun deleteImages(breedId: Int)

    @Transaction
    open suspend fun saveImages(
        breedId: Int,
        images: List<BreedImageEntity>
    ) {
        deleteImages(breedId)
        insertImages(images)
    }
}