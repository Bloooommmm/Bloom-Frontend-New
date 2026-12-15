package id.ac.binus.bloommts.ui.components.navigation

import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import id.ac.binus.bloommts.R
import id.ac.binus.bloommts.ui.navigation.Screen
import id.ac.binus.bloommts.ui.theme.DMSans
import id.ac.binus.bloommts.ui.theme.Disabled
import id.ac.binus.bloommts.ui.theme.Mint
import id.ac.binus.bloommts.ui.theme.Surface
import id.ac.binus.bloommts.ui.theme.TextTertiary

@Composable
fun BottomNavigationBar(
    navController: NavController
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val items = listOf(
        Triple(Screen.Today, R.drawable.ic_today, "Today"),
        Triple(Screen.Calendar, R.drawable.ic_calendar, "Calendar"),
        Triple(Screen.Learn, R.drawable.ic_lightbulb, "Learn"),
        Triple(Screen.Profile, R.drawable.ic_profile, "Me")
    )

    NavigationBar(
        containerColor = Surface,
        contentColor = Mint,
        tonalElevation = 0.dp
    ) {
        items.forEach { (screen, icon, label) ->
            val selected = currentDestination?.hierarchy?.any {
                it.route == screen.route
            } == true

            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Icon(
                        painter = painterResource(id = icon),
                        contentDescription = label,
                        modifier = Modifier.size(32.dp)
                    )
                },
                label = {
                    Text(
                        text = label,
                        fontFamily = DMSans,
                        modifier = Modifier.offset(y = (-4).dp),
                        fontWeight = if (selected) {
                            FontWeight.SemiBold
                        } else {
                            FontWeight.Medium
                        },
                        letterSpacing = (-0.1).sp
                    )
                },
                alwaysShowLabel = true,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Mint,
                    selectedTextColor = Mint,
                    unselectedIconColor = TextTertiary.copy(alpha = 0.45f),
                    unselectedTextColor = TextTertiary.copy(alpha = 0.65f),
                    indicatorColor = Color.Transparent
                )
            )
        }
    }
}