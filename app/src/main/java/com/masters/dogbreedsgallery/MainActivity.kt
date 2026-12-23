package com.masters.dogbreedsgallery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.masters.dogbreedsgallery.di.AppDependencies
import com.masters.dogbreedsgallery.ui.navigation.AppNavigation
import com.masters.dogbreedsgallery.ui.theme.DogBreedsGalleryTheme
import com.masters.dogbreedsgallery.ui.viewmodel.BreedViewModel
import kotlinx.coroutines.flow.collect

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = AppDependencies.getRepository(this)

        setContent {

            DogBreedsGalleryTheme {

                val breedViewModel: BreedViewModel = viewModel(
                    factory = BreedViewModel.factory(repository)
                )

                DogGalleryApp(breedViewModel)
            }
        }
    }
}

@Composable
fun DogGalleryApp(viewModel: BreedViewModel) {

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        }
    ) { innerPadding ->

        AppNavigation(
            viewModel = viewModel,
            modifier = Modifier.padding(innerPadding)
        )
    }
}