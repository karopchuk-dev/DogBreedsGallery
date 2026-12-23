package com.masters.dogbreedsgallery.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.masters.dogbreedsgallery.data.local.BreedEntity
import com.masters.dogbreedsgallery.data.repository.BreedRepository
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
    private val repository: BreedRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val isLoading = MutableStateFlow(true)
    private val error = MutableStateFlow<String?>(null)

    private val _events = MutableSharedFlow<String>()
    val events = _events.asSharedFlow()

    private val _imageState = MutableStateFlow(ImageUiState())
    val imageState = _imageState.asStateFlow()

    private var refreshJob: Job? = null
    private var imageJob: Job? = null

    val uiState: StateFlow<BreedUiState> = combine(
        repository.getBreeds(),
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
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        refreshBreeds()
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
                error.value =
                    e.message ?: "Failed to load breeds"

            } finally {
                isLoading.value = false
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
                    error = e.message ?: "Failed to load images"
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
            repository: BreedRepository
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

                    return BreedViewModel(repository) as T
                }
            }
        }
    }
}