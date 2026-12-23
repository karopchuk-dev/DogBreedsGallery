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

    @Synchronized
    fun getRepository(context: Context): BreedRepository {

        return repository ?: run {

            val database = Room.databaseBuilder(
                context.applicationContext,
                BreedDatabase::class.java,
                "dog_breeds_database"
            ).build()

            val localDataSource = LocalDataSource(
                database.breedDao()
            )

            val remoteDataSource = RemoteDataSource(
                RetrofitClient.api
            )

            BreedRepository(
                local = localDataSource,
                remote = remoteDataSource
            ).also {
                repository = it
            }
        }
    }
}