package com.yonatan.rapsodogolf.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.yonatan.rapsodogolf.ui.playerdetail.PlayerDetailRoute
import com.yonatan.rapsodogolf.ui.playerlist.PlayerListRoute

private object Routes {
    const val Players = "players"
    const val PlayerDetail = "players/{playerId}"

    fun playerDetail(playerId: String): String = "players/$playerId"
}

@Composable
fun RapsodoGolfNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.Players
    ) {
        composable(Routes.Players) {
            PlayerListRoute(
                onPlayerClick = { playerId -> navController.navigate(Routes.playerDetail(playerId)) }
            )
        }

        composable(
            route = Routes.PlayerDetail,
            arguments = listOf(navArgument("playerId") { type = NavType.StringType })
        ) {
            PlayerDetailRoute(onBackClick = navController::navigateUp)
        }
    }
}
