package id.ac.binus.bloommts.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import id.ac.binus.bloommts.data.repository.CycleRepository
import id.ac.binus.bloommts.data.repository.LearnRepository
import id.ac.binus.bloommts.ui.components.navigation.BottomNavigationBar
import id.ac.binus.bloommts.ui.screens.auth.LoginScreen
import id.ac.binus.bloommts.ui.screens.calendar.CalendarScreen
import id.ac.binus.bloommts.ui.screens.learn.ArticleDetailScreen
import id.ac.binus.bloommts.ui.screens.learn.LearnScreen
import id.ac.binus.bloommts.ui.screens.personalization.PersonalizationScreen
import id.ac.binus.bloommts.ui.screens.personalization.PersonalizationViewModel
import id.ac.binus.bloommts.ui.screens.personalization.PersonalizationViewModelFactory
import id.ac.binus.bloommts.ui.screens.profile.ProfileScreen
import id.ac.binus.bloommts.ui.screens.today.TodayScreen

@Composable
fun AppNavigation(
    repository: CycleRepository,
    learnRepository: LearnRepository
) {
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
            modifier = Modifier.padding(innerPadding)
        ) {

            composable(Screen.Login.route) {
                LoginScreen(
                    onLoginClick = {
                        navController.navigate(Screen.Personalization.route)
                    }
                )
            }

            composable(Screen.Personalization.route) {

                val viewModel: PersonalizationViewModel = viewModel(
                    factory = PersonalizationViewModelFactory(repository)
                )

                PersonalizationScreen(
                    viewModel = viewModel,
                    onComplete = {
                        viewModel.completeOnboarding()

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
                LearnScreen(
                    learnRepository = learnRepository,
                    onArticleClick = { articleId ->
                        navController.navigate(
                            Screen.ArticleDetail.createRoute(articleId)
                        ) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(
                route = Screen.ArticleDetail.route,
                arguments = listOf(
                    navArgument("articleId") {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->
                val articleId = backStackEntry.arguments
                    ?.getString("articleId")
                    .orEmpty()

                ArticleDetailScreen(
                    articleId = articleId,
                    learnRepository = learnRepository,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Screen.Profile.route) {
                ProfileScreen(
                    repository = repository,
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
