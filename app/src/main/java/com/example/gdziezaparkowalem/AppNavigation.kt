
package com.example.gdziezaparkowalem

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.*

@Composable
fun AppNavigation() {

    val navController = rememberNavController()
    val appViewModel: AppViewModel = viewModel()

    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    val startScreen = remember {
        if (appViewModel.userId.value != null) {
            "home"
        } else {
            "login"
        }
    }

    // Czyści poprzednie ekrany i otwiera wybraną zakładkę.
    fun openMainScreen(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.id) {
                inclusive = false
            }
            launchSingleTop = true
        }
    }

    Scaffold(
        bottomBar = {
            if (currentRoute == "home" ||
                currentRoute == "history"
            ) {
                NavigationBar {

                    NavigationBarItem(
                        selected = currentRoute == "home",
                        onClick = {
                            if (currentRoute != "home") {
                                openMainScreen("home")
                            }
                        },
                        icon = { Text("⌂") },
                        label = { Text("Mapa") }
                    )

                    NavigationBarItem(
                        selected = currentRoute == "history",
                        onClick = {
                            if (currentRoute != "history") {
                                openMainScreen("history")
                            }
                        },
                        icon = { Text("≡") },
                        label = { Text("Historia") }
                    )
                }
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = startScreen,
            modifier = Modifier.padding(innerPadding)
        ) {

            // LOGOWANIE
            composable("login") {
                LoginScreen(
                    viewModel = appViewModel,
                    onLogin = {
                        openMainScreen("home")
                    },
                    onRegister = {
                        navController.navigate("register")
                    }
                )
            }

            // REJESTRACJA
            composable("register") {
                RegisterScreen(
                    viewModel = appViewModel,
                    onRegister = {
                        openMainScreen("home")
                    },
                    onBackToLogin = {
                        navController.popBackStack()
                    }
                )
            }

            // EKRAN GŁÓWNY
            composable("home") {
                ParkingScreen(
                    viewModel = appViewModel,
                    onAddParking = {
                        navController.navigate("form/add")
                    },
                    onDetails = { id ->
                        navController.navigate("details/$id")
                    },
                    onLogout = {
                        appViewModel.signOut()
                        openMainScreen("login")
                    }
                )
            }

            // DODAWANIE
            composable("form/add") {
                ParkingFormScreen(
                    viewModel = appViewModel,
                    isEditing = false,
                    parkingId = null,
                    onBack = {
                        navController.popBackStack()
                    },
                    onSaved = {
                        openMainScreen("history")
                    }
                )
            }

            // EDYCJA
            composable(
                route = "form/edit/{parkingId}",
                arguments = listOf(
                    navArgument("parkingId") {
                        type = NavType.IntType
                    }
                )
            ) { entry ->

                val id = entry.arguments
                    ?.getInt("parkingId") ?: -1

                ParkingFormScreen(
                    viewModel = appViewModel,
                    isEditing = true,
                    parkingId = id,
                    onBack = {
                        navController.popBackStack()
                    },
                    onSaved = {
                        navController.popBackStack()
                    }
                )
            }

            // HISTORIA
            composable("history") {
                HistoryScreen(
                    viewModel = appViewModel,
                    onParkingClick = { id ->
                        navController.navigate("details/$id")
                    }
                )
            }

            // SZCZEGÓŁY
            composable(
                route = "details/{parkingId}",
                arguments = listOf(
                    navArgument("parkingId") {
                        type = NavType.IntType
                    }
                )
            ) { entry ->

                val id = entry.arguments
                    ?.getInt("parkingId") ?: -1

                ParkingDetailsScreen(
                    viewModel = appViewModel,
                    parkingId = id,
                    onBack = {
                        navController.popBackStack()
                    },
                    onEdit = {
                        navController.navigate("form/edit/$id")
                    },
                    onDeleted = {
                        openMainScreen("history")
                    }
                )
            }
        }
    }
}
