// COMMIT 19: feat(nav): wire AppNavigation routes and update MainActivity
package com.example.ternakku.ui.navigation

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.remote.RetrofitClient
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.ui.screen.DetailScreen
import com.example.ternakku.ui.screen.FormScreen
import com.example.ternakku.ui.screen.HomeScreen
import com.example.ternakku.ui.screen.LoginScreen
import com.example.ternakku.ui.viewmodel.AuthViewModel
import com.example.ternakku.ui.viewmodel.HewanViewModel

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val context = LocalContext.current.applicationContext
    val navController = rememberNavController()

    val tokenManager = remember { TokenManager(context) }
    val apiService = remember { RetrofitClient.createRetrofit(tokenManager).create(ApiService::class.java) }
    val authRepository = remember { AuthRepository(apiService, tokenManager) }
    val hewanRepository = remember { HewanRepository(apiService) }

    val authViewModel: AuthViewModel = viewModel(
        factory = viewModelFactory { initializer { AuthViewModel(authRepository) } }
    )
    val hewanViewModel: HewanViewModel = viewModel(
        factory = viewModelFactory { initializer { HewanViewModel(hewanRepository) } }
    )

    val isLoggedIn by authViewModel.isLoggedIn.collectAsState(initial = false)
    val startDestination = if (isLoggedIn) "home" else "login"

    LaunchedEffect(hewanViewModel.isUnauthorized) {
        if (hewanViewModel.isUnauthorized) {
            hewanViewModel.acknowledgeUnauthorized()
            authViewModel.logout {
                navController.navigate("login") {
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable("login") {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable("home") {
            HomeScreen(
                hewanViewModel = hewanViewModel,
                onNavigateToDetail = { id -> navController.navigate("detail/$id") },
                onNavigateToAdd = { navController.navigate("form") },
                onLogout = {
                    authViewModel.logout {
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(
            route = "detail/{hewanId}",
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: 0
            DetailScreen(
                hewanId = hewanId,
                hewanViewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { id -> navController.navigate("form?hewanId=$id") }
            )
        }

        composable(
            route = "form?hewanId={hewanId}",
            arguments = listOf(
                navArgument("hewanId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val rawId = backStackEntry.arguments?.getInt("hewanId") ?: -1
            val hewanId = if (rawId == -1) null else rawId
            FormScreen(
                hewanId = hewanId,
                hewanViewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}