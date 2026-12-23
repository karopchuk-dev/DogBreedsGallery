package com.masters.dogbreedsgallery

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.masters.dogbreedsgallery.data.repository.BreedRepository
import com.masters.dogbreedsgallery.di.ApiKeyStore
import com.masters.dogbreedsgallery.di.AppDependencies
import com.masters.dogbreedsgallery.ui.navigation.AppNavigation
import com.masters.dogbreedsgallery.ui.theme.DogBreedsGalleryTheme
import com.masters.dogbreedsgallery.ui.viewmodel.BreedViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.i("DogStartup", "MainActivity.onCreate")
        enableEdgeToEdge()

        setContent {
            DogBreedsGalleryTheme {
                // Render a startup screen immediately. Prepare Room and Retrofit off the UI thread.
                val startup by produceState<Result<Pair<BreedRepository, ApiKeyStore>>?>(
                    initialValue = null
                ) {
                    value = withContext(Dispatchers.IO) {
                        runCatching {
                            AppDependencies.getRepository(applicationContext) to
                                AppDependencies.getApiKeyStore(applicationContext)
                        }
                    }
                    value?.exceptionOrNull()?.let {
                        Log.e("DogStartup", "Cannot initialize repository", it)
                    } ?: Log.i("DogStartup", "Repository initialized")
                }

                val outcome = startup
                val dependencies = outcome?.getOrNull()

                if (dependencies == null) {
                    Surface(Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (outcome == null) {
                                CircularProgressIndicator()
                                Spacer(Modifier.height(16.dp))
                                Text("Starting Dog Breeds…")
                            } else {
                                Text("Unable to initialize the application.")
                                Text("Open Logcat and filter by DogStartup.")
                                Button(onClick = { recreate() }) { Text("Retry") }
                            }
                        }
                    }
                } else {
                    val breedViewModel: BreedViewModel = viewModel(
                        factory = BreedViewModel.factory(dependencies.first, dependencies.second)
                    )
                    DogGalleryApp(breedViewModel)
                }
            }
        }
        Log.i("DogStartup", "Compose content scheduled")
    }
}

@Composable
fun DogGalleryApp(viewModel: BreedViewModel) {
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        AppNavigation(
            viewModel = viewModel,
            modifier = Modifier.padding(innerPadding)
        )
    }
}
