package com.fernando.gonzalez.upiicsa.sneakerlogger.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.fernando.gonzalez.upiicsa.sneakerlogger.ui.addsneaker.AddSneakerScreen
import com.fernando.gonzalez.upiicsa.sneakerlogger.ui.addwear.AddWearScreen
import com.fernando.gonzalez.upiicsa.sneakerlogger.ui.detail.SneakerDetailScreen
import com.fernando.gonzalez.upiicsa.sneakerlogger.ui.list.SneakerListScreen

@Composable
fun SneakerNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Route.SneakerList) {
        composable<Route.SneakerList> {
            SneakerListScreen(
                onAddSneakerClick = { navController.navigate(Route.AddSneaker) },
                onSneakerClick = { sneakerId -> navController.navigate(Route.SneakerDetail(sneakerId)) },
            )
        }
        composable<Route.AddSneaker> {
            AddSneakerScreen(
                onSaved = { newSneakerId ->
                    navController.navigate(Route.SneakerDetail(newSneakerId)) {
                        popUpTo(Route.AddSneaker) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }
        composable<Route.SneakerDetail> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.SneakerDetail>()
            SneakerDetailScreen(
                sneakerId = route.sneakerId,
                onBack = { navController.popBackStack() },
                onAddWearClick = { sneakerId -> navController.navigate(Route.AddWear(sneakerId)) },
            )
        }
        composable<Route.AddWear> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.AddWear>()
            AddWearScreen(
                sneakerId = route.sneakerId,
                onSaved = { navController.popBackStack() },
                onBack = { navController.popBackStack() },
            )
        }
    }
}
