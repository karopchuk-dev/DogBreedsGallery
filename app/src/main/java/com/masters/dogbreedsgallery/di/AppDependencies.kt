package com.masters.dogbreedsgallery.di

import android.content.Context
import androidx.room.Room
import com.masters.dogbreedsgallery.data.local.BreedDatabase
import com.masters.dogbreedsgallery.data.local.LocalDataSource
import com.masters.dogbreedsgallery.data.remote.RemoteDataSource
import com.masters.dogbreedsgallery.data.remote.RetrofitClient
import com.masters.dogbreedsgallery.data.repository.BreedRepository

object AppDependencies {
    private var repository: BreedRepository? = null
    private var apiKeyStore: ApiKeyStore? = null

    @Synchronized
    fun getApiKeyStore(context: Context): ApiKeyStore =
        apiKeyStore ?: ApiKeyStore(context.applicationContext).also {
            apiKeyStore = it
        }

    @Synchronized
    fun getRepository(context: Context): BreedRepository {
        return repository ?: run {
            val database = Room.databaseBuilder(
                context.applicationContext,
                BreedDatabase::class.java,
                "dog_breeds_database"
            ).build()

            val keys = getApiKeyStore(context)
            val localDataSource = LocalDataSource(database.breedDao())
            val remoteDataSource = RemoteDataSource(
                RetrofitClient.create { keys.read() }
            )
            BreedRepository(localDataSource, remoteDataSource).also {
                repository = it
            }
        }
    }
}
