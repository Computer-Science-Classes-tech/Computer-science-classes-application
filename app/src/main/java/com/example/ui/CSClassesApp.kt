package com.example.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.model.AppViewModel

@Composable
fun CSClassesApp(viewModel: AppViewModel = viewModel()) {
    val navController = rememberNavController()
    val setupComplete by viewModel.isAdminSetupComplete.collectAsState()

    if (setupComplete == null) {
        // Loading state
        return
    }

    val startDestination = remember {
        if (setupComplete == true) Routes.UserLogin else Routes.Intro
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.Intro) {
            IntroScreen(
                onAdminClick = { navController.navigate(Routes.AdminSetup) },
                onUserClick = { navController.navigate(Routes.UserLogin) }
            )
        }
        composable(Routes.AdminSetup) {
            AdminSetupScreen(
                viewModel = viewModel,
                onComplete = {
                    navController.navigate(Routes.UserLogin) {
                        popUpTo(Routes.Intro) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.UserLogin) {
            UserLoginScreen(
                viewModel = viewModel,
                onLoginSuccess = { navController.navigate(Routes.UserHome) },
                onAdminHiddenClick = { navController.navigate(Routes.AdminLogin) }
            )
        }
        composable(Routes.AdminLogin) {
            AdminLoginScreen(
                viewModel = viewModel,
                onLoginSuccess = {
                    navController.navigate(Routes.AdminDashboard) {
                        popUpTo(Routes.UserLogin) { inclusive = false }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.UserHome) {
            UserHomeScreen(
                viewModel = viewModel,
                onMaterialClick = { materialId ->
                    navController.navigate(Routes.createSecureViewerRoute(materialId))
                },
                onLogout = {
                    viewModel.logout()
                    navController.navigate(Routes.UserLogin) {
                        popUpTo(Routes.UserHome) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.AdminDashboard) {
            AdminDashboardScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.SecureViewer,
            arguments = listOf(navArgument("materialId") { type = NavType.StringType })
        ) { backStackEntry ->
            val materialId = backStackEntry.arguments?.getString("materialId") ?: ""
            SecureViewerScreen(
                viewModel = viewModel,
                materialId = materialId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
