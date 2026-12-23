package com.masters.dogbreedsgallery.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.masters.dogbreedsgallery.data.local.BreedEntity
import com.masters.dogbreedsgallery.data.repository.BreedRepository
import com.masters.dogbreedsgallery.di.ApiKeyStore
import retrofit2.HttpException
import kotlinx.coroutines.isActive
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class BreedUiState(
    val breeds: List<BreedEntity> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val error: String? = null
)

data class ImageUiState(
    val breedId: Int? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class BreedViewModel(
    private val repository: BreedRepository,
    private val keyStore: ApiKeyStore
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val isLoading = MutableStateFlow(true)
    private val error = MutableStateFlow<String?>(null)

    private val _hasApiKey = MutableStateFlow(keyStore.read().isNotEmpty())
    val hasApiKey = _hasApiKey.asStateFlow()

    private val _events = MutableSharedFlow<String>()
    val events = _events.asSharedFlow()

    private val _imageState = MutableStateFlow(ImageUiState())
    val imageState = _imageState.asStateFlow()

    private var refreshJob: Job? = null
    private var imageJob: Job? = null

    val uiState: StateFlow<BreedUiState> = combine(
        repository.getBreeds().catch { e ->
            Log.e("DogStartup", "Room catalog read failed", e)
            error.value = "Local database could not be opened."
            emit(emptyList())
        },
        searchQuery,
        isLoading,
        error
    ) { breeds, query, loading, errorMessage ->

        BreedUiState(
            breeds = breeds.filter {
                it.name.contains(
                    query.trim(),
                    ignoreCase = true
                )
            },
            searchQuery = query,
            isLoading = loading,
            error = errorMessage
        )

    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BreedUiState()
    )

    val favorites = repository.getFavorites()
        .catch { e ->
            Log.e("DogStartup", "Room favorites read failed", e)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        refreshBreeds()
    }

    fun saveApiKey(key: String) {
        keyStore.save(key)
        _hasApiKey.value = keyStore.read().isNotEmpty()
        refreshJob?.cancel()
        refreshJob = null
        refreshBreeds()
    }

    private fun friendlyError(e: Exception): String = when {
        e is HttpException && e.code() in listOf(401, 403) ->
            "TheDogAPI requires a valid API key (HTTP ${e.code()}). Tap Set API key."
        e is HttpException && e.code() == 429 ->
            "API request limit reached (HTTP 429). Try again later."
        e is HttpException -> "Server error (HTTP ${e.code()})."
        e is java.io.IOException -> "Network unavailable. Check your internet connection."
        else -> "Could not load data. See Logcat (DogStartup / DogAPI)."
    }

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun getBreed(id: Int) = repository.getBreed(id)

    fun getImages(breedId: Int) =
        repository.getImages(breedId)

    fun refreshBreeds() {

        if (refreshJob?.isActive == true) return

        refreshJob = viewModelScope.launch {

            isLoading.value = true
            error.value = null

            try {
                repository.refreshBreeds()

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                Log.w("DogAPI", "Catalog request failed: ${e.javaClass.simpleName}" +
                    if (e is HttpException) " HTTP ${e.code()}" else "")
                error.value = friendlyError(e)

            } finally {
                if (isActive) isLoading.value = false
            }
        }
    }

    fun refreshImages(breedId: Int) {

        imageJob?.cancel()

        imageJob = viewModelScope.launch {

            _imageState.value = ImageUiState(
                breedId = breedId,
                isLoading = true
            )

            try {
                repository.refreshImages(breedId)

                _imageState.value = ImageUiState(
                    breedId = breedId
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                _imageState.value = ImageUiState(
                    breedId = breedId,
                    error = friendlyError(e)
                )
            }
        }
    }

    fun toggleFavorite(id: Int) {

        viewModelScope.launch {

            try {
                repository.toggleFavorite(id)
                _events.emit("Favorites updated")

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _events.emit("Failed to update favorites")
            }
        }
    }

    companion object {

        fun factory(
            repository: BreedRepository,
            keyStore: ApiKeyStore
        ): ViewModelProvider.Factory {

            return object : ViewModelProvider.Factory {

                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(
                    modelClass: Class<T>
                ): T {

                    require(
                        modelClass.isAssignableFrom(
                            BreedViewModel::class.java
                        )
                    )

                    return BreedViewModel(repository, keyStore) as T
                }
            }
        }
    }
}