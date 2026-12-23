package com.masters.dogbreedsgallery

import com.masters.dogbreedsgallery.data.remote.RetrofitClient
import com.masters.dogbreedsgallery.di.ApiKeyStore
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test

class DogApiSmokeTest {

    @Test
    fun rejectsInvalidHeaderCharacters() {
        assertFalse(ApiKeyStore.isValid("твой_ключ"))
        assertFalse(ApiKeyStore.isValid("key with spaces"))
        assertTrue(ApiKeyStore.isValid("example-key-123"))
    }

    @Test
    fun loadsApiImages() = runBlocking {
        assumeTrue(System.getenv("DOG_API_TEST") == "1")
        val key = System.getenv("DOG_API_KEY").orEmpty()
        val images = RetrofitClient.create { key }.getImages(115, 2)
        assertTrue(images.isNotEmpty())
        println("Loaded images: ${images.size}")
    }

    @Test
    fun loadsApiCatalog() = runBlocking {
        val key = System.getenv("DOG_API_KEY").orEmpty()
        assumeTrue(System.getenv("DOG_API_TEST") == "1" && ApiKeyStore.isValid(key))
        val breeds = RetrofitClient.create { key }.getBreeds()
        assertTrue(breeds.isNotEmpty())
        println("Loaded breeds: ${breeds.size}")
    }
}
