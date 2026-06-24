package com.simpleq.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import com.simpleq.ui.screens.auth.SignInScreen
import com.simpleq.ui.screens.auth.SignUpScreen
import com.simpleq.ui.screens.community.CommunityScreen
import com.simpleq.ui.screens.home.HomeScreen
import com.simpleq.ui.screens.journal.JournalScreen
import com.simpleq.ui.screens.settings.SettingsScreen

private const val ROUTE_SIGN_IN = "sign_in"
private const val ROUTE_SIGN_UP = "sign_up"
private const val ROUTE_HOME = "home"
private const val ROUTE_JOURNAL = "journal"
private const val ROUTE_SETTINGS = "settings"
private const val ROUTE_COMMUNITY = "community/{questionId}"

private val bottomNavRoutes = listOf(ROUTE_HOME, ROUTE_JOURNAL, ROUTE_SETTINGS)

@Composable
fun SimpleQNavGraph() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val startDest = if (Firebase.auth.currentUser != null) ROUTE_HOME else ROUTE_SIGN_IN

    val showBottomBar = currentRoute in bottomNavRoutes

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Home") },
                        selected = currentRoute == ROUTE_HOME,
                        onClick = {
                            navController.navigate(ROUTE_HOME) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Book, contentDescription = "Journal") },
                        label = { Text("Journal") },
                        selected = currentRoute == ROUTE_JOURNAL,
                        onClick = {
                            navController.navigate(ROUTE_JOURNAL) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                        label = { Text("Settings") },
                        selected = currentRoute == ROUTE_SETTINGS,
                        onClick = {
                            navController.navigate(ROUTE_SETTINGS) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDest,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(ROUTE_SIGN_IN) {
                SignInScreen(
                    onSignedIn = {
                        navController.navigate(ROUTE_HOME) {
                            popUpTo(ROUTE_SIGN_IN) { inclusive = true }
                        }
                    },
                    onNavigateToSignUp = { navController.navigate(ROUTE_SIGN_UP) }
                )
            }
            composable(ROUTE_SIGN_UP) {
                SignUpScreen(
                    onSignedUp = {
                        navController.navigate(ROUTE_HOME) {
                            popUpTo(ROUTE_SIGN_IN) { inclusive = true }
                        }
                    },
                    onNavigateToSignIn = { navController.popBackStack() }
                )
            }
            composable(ROUTE_HOME) {
                HomeScreen(
                    onAnswerSubmitted = { questionId ->
                        navController.navigate("community/$questionId")
                    }
                )
            }
            composable(
                route = ROUTE_COMMUNITY,
                arguments = listOf(navArgument("questionId") { type = NavType.StringType })
            ) { backStackEntry ->
                CommunityScreen(
                    questionId = backStackEntry.arguments?.getString("questionId") ?: "",
                    onBack = { navController.popBackStack() }
                )
            }
            composable(ROUTE_JOURNAL) {
                JournalScreen(
                    onEntryClick = { questionId ->
                        navController.navigate("community/$questionId")
                    }
                )
            }
            composable(ROUTE_SETTINGS) {
                SettingsScreen(
                    onSignedOut = {
                        navController.navigate(ROUTE_SIGN_IN) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}
