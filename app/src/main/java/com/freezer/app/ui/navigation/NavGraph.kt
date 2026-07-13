package com.freezer.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.freezer.app.ui.screens.ActivationScreen
import com.freezer.app.ui.screens.AppListScreen
import com.freezer.app.ui.screens.HomeScreen
import com.freezer.app.ui.screens.TerminalScreen

sealed class Destination(val route: String) {
    data object Home : Destination("home")
    data object Activation : Destination("activation")
    data object Apps : Destination("apps")
    data object Terminal : Destination("terminal")
}

@Composable
fun AppFreezerNavGraph(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = Destination.Home.route) {
        composable(Destination.Home.route) {
            HomeScreen(
                onOpenActivation = { navController.navigate(Destination.Activation.route) },
                onOpenApps = { navController.navigate(Destination.Apps.route) },
                onOpenTerminal = { navController.navigate(Destination.Terminal.route) },
            )
        }
        composable(Destination.Activation.route) {
            ActivationScreen(onBack = { navController.popBackStack() })
        }
        composable(Destination.Apps.route) {
            AppListScreen(onBack = { navController.popBackStack() })
        }
        composable(Destination.Terminal.route) {
            TerminalScreen(onBack = { navController.popBackStack() })
        }
    }
}
