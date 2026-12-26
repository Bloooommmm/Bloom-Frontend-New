package id.ac.binus.bloommts.ui.navigation

import android.net.Uri

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Personalization : Screen("personalization")
    data object Today : Screen("today")
    data object Calendar : Screen("calendar")
    data object Learn : Screen("learn")
    
    data object ArticleDetail : Screen("article/{articleId}") {
        fun createRoute(articleId: String): String {
            return "article/${Uri.encode(articleId)}"
        }
    }

    data object Profile : Screen("profile")
}