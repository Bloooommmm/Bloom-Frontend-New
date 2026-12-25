package id.ac.binus.bloommts.ui.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Personalization : Screen("personalization")
    data object Today : Screen("today")
    data object Calendar : Screen("calendar")
    data object Learn : Screen("learn")
    data object Profile : Screen("profile")
}