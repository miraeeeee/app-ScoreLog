package org.delcom.scorelog.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import org.delcom.scorelog.ui.screen.auth.LoginScreen
import org.delcom.scorelog.ui.screen.auth.RegisterScreen
import org.delcom.scorelog.ui.screen.match.MatchDetailScreen
import org.delcom.scorelog.ui.screen.match.MatchFormScreen
import org.delcom.scorelog.ui.screen.match.MatchListScreen
import org.delcom.scorelog.ui.screen.match.MatchViewModel

@Composable
fun AppNavigation(
    navController: NavHostController,
    startDestination: String
) {
    NavHost(navController = navController, startDestination = startDestination) {

        // ── Auth ──────────────────────────────────────────────────
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.MatchList.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Screen.MatchList.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = { navController.popBackStack() }
            )
        }

        // ── Match List ────────────────────────────────────────────
        composable(Screen.MatchList.route) {
            // ViewModel dibuat di sini, akan di-share ke MatchCreate via backstack entry
            MatchListScreen(
                onMatchClick = { matchId ->
                    navController.navigate(Screen.MatchDetail.createRoute(matchId))
                },
                onCreateClick = { navController.navigate(Screen.MatchCreate.route) },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.MatchList.route) { inclusive = true }
                    }
                }
            )
        }

        // ── Match Create ──────────────────────────────────────────
        composable(Screen.MatchCreate.route) {
            // FIX: ambil ViewModel dari backstack entry milik MatchList
            // sehingga MatchListScreen dan MatchFormScreen share instance yang sama
            val matchListEntry = remember(it) {
                navController.getBackStackEntry(Screen.MatchList.route)
            }
            val sharedViewModel: MatchViewModel = hiltViewModel(matchListEntry)

            MatchFormScreen(
                matchId = null,
                onSuccess = { navController.popBackStack() },
                onBack = { navController.popBackStack() },
                viewModel = sharedViewModel  // FIX: teruskan shared ViewModel
            )
        }

        // ── Match Detail ──────────────────────────────────────────
        composable(
            route = Screen.MatchDetail.route,
            arguments = listOf(navArgument("matchId") { type = NavType.StringType })
        ) { backStackEntry ->
            val matchId = backStackEntry.arguments?.getString("matchId") ?: return@composable
            MatchDetailScreen(
                matchId = matchId,
                onEdit = { id -> navController.navigate(Screen.MatchEdit.createRoute(id)) },
                onBack = { navController.popBackStack() }
            )
        }

        // ── Match Edit ────────────────────────────────────────────
        composable(
            route = Screen.MatchEdit.route,
            arguments = listOf(navArgument("matchId") { type = NavType.StringType })
        ) { backStackEntry ->
            val matchId = backStackEntry.arguments?.getString("matchId") ?: return@composable
            MatchFormScreen(
                matchId = matchId,
                onSuccess = {
                    navController.navigate(Screen.MatchDetail.createRoute(matchId)) {
                        popUpTo(Screen.MatchEdit.createRoute(matchId)) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
                // Edit mode tidak perlu shared ViewModel karena tidak perlu
                // update MatchListScreen secara langsung — user akan balik ke MatchDetail dulu
            )
        }
    }
}