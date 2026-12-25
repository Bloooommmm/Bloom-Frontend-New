package id.ac.binus.bloommts.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import id.ac.binus.bloommts.ui.components.navigation.BottomNavigationBar
import id.ac.binus.bloommts.ui.screens.auth.LoginScreen
import id.ac.binus.bloommts.ui.screens.today.TodayScreen
import id.ac.binus.bloommts.ui.screens.calendar.CalendarScreen
import id.ac.binus.bloommts.ui.screens.learn.LearnScreen
import id.ac.binus.bloommts.ui.screens.profile.ProfileScreen
import id.ac.binus.bloommts.data.repository.CycleRepository

@Composable
fun AppNavigation(repository: CycleRepository) {
    val navController = rememberNavController()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val mainRoutes = listOf(
        Screen.Today.route,
        Screen.Calendar.route,
        Screen.Learn.route,
        Screen.Profile.route
    )

    Scaffold(
        bottomBar = {
            if (currentRoute in mainRoutes) {
                BottomNavigationBar(navController)
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = Screen.Login.route,
            modifier = androidx.compose.ui.Modifier.padding(innerPadding)
        ) {

            composable(Screen.Login.route) {
                LoginScreen(
                    onLoginClick = {
                        navController.navigate(Screen.Today.route) {
                            popUpTo(Screen.Login.route) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Screen.Today.route) {
                TodayScreen(repository)
            }

            composable(Screen.Calendar.route) {
                CalendarScreen(repository)
            }

            composable(Screen.Learn.route) {
                LearnScreen()
            }

            composable(Screen.Profile.route) {
                ProfileScreen(repository = repository,
                    onLogoutClick = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Today.route) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}
