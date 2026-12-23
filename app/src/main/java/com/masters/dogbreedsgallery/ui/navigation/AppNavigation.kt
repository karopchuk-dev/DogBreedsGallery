package com.masters.dogbreedsgallery.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier
) {

    val backStack = rememberNavBackStack(BreedsRoute)

    NavDisplay(
        modifier = modifier.fillMaxSize(),
        backStack = backStack,
        onBack = {
            if (backStack.size > 1) {
                backStack.removeLastOrNull()
            }
        },
        entryProvider = entryProvider {

            entry<BreedsRoute> {

                NavigationPage("Dog Breeds") {

                    Button(
                        onClick = {
                            backStack.add(DetailsRoute(1))
                        }
                    ) {
                        Text("Open details")
                    }

                    Button(
                        onClick = {
                            backStack.add(FavoritesRoute)
                        }
                    ) {
                        Text("Favorites")
                    }
                }
            }

            entry<DetailsRoute> { route ->

                NavigationPage(
                    "Breed details: ${route.breedId}"
                ) {

                    Button(
                        onClick = {
                            backStack.removeLastOrNull()
                        }
                    ) {
                        Text("Back")
                    }
                }
            }

            entry<FavoritesRoute> {

                NavigationPage("Favorites") {

                    Button(
                        onClick = {
                            backStack.removeLastOrNull()
                        }
                    ) {
                        Text("Back")
                    }
                }
            }
        }
    )
}

@Composable
private fun NavigationPage(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        content()
    }
}