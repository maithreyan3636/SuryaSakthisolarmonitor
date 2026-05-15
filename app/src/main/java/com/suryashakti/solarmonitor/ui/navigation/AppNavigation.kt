package com.suryashakti.solarmonitor.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Power
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.suryashakti.solarmonitor.ui.EnergyViewModel
import com.suryashakti.solarmonitor.ui.consumption.ConsumptionScreen
import com.suryashakti.solarmonitor.ui.dashboard.DashboardScreen
import com.suryashakti.solarmonitor.ui.generation.GenerationScreen
import com.suryashakti.solarmonitor.ui.report.SavingsReportScreen
import com.suryashakti.solarmonitor.ui.login.LoginScreen

sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Login : Screen("login", "Login", Icons.AutoMirrored.Filled.Login)
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Dashboard)
    object Generation : Screen("generation", "Log", Icons.Default.History)
    object Consumption : Screen("consumption", "Tracker", Icons.Default.Power)
    object Savings : Screen("savings", "Report", Icons.AutoMirrored.Filled.ShowChart)
}

@Composable
fun AppNavigation(viewModel: EnergyViewModel) {
    val navController = rememberNavController()
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    
    // Determine the start destination based on login state
    // We use a key to ensure NavHost recomposes if login state changes fundamentally
    val startDestination = if (isLoggedIn) Screen.Dashboard.route else Screen.Login.route

    Scaffold(
        bottomBar = {
            if (isLoggedIn) {
                BottomNavigationBar(navController)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    viewModel = viewModel,
                    onLoginSuccess = {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.Dashboard.route) {
                DashboardScreen(viewModel)
            }
            composable(Screen.Generation.route) {
                GenerationScreen(viewModel)
            }
            composable(Screen.Consumption.route) {
                ConsumptionScreen(viewModel)
            }
            composable(Screen.Savings.route) {
                SavingsReportScreen(viewModel)
            }
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavHostController) {
    val items = listOf(
        Screen.Dashboard,
        Screen.Generation,
        Screen.Consumption,
        Screen.Savings
    )
    NavigationBar {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route
        
        items.forEach { screen ->
            NavigationBarItem(
                icon = { Icon(screen.icon, contentDescription = screen.title) },
                label = { Text(screen.title) },
                selected = currentRoute == screen.route,
                onClick = {
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.startDestinationId)
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}
