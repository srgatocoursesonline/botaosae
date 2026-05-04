package com.agzos.admin.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.agzos.admin.ui.screens.auth.LoginScreen
import com.agzos.admin.ui.screens.dashboard.DashboardScreen
import com.agzos.admin.ui.screens.featureflags.FeatureFlagsScreen
import com.agzos.admin.ui.screens.links.LinksScreen
import com.agzos.admin.ui.screens.notifications.NotificationsScreen
import com.agzos.admin.ui.screens.templates.TemplatesScreen
import com.agzos.admin.ui.screens.versions.VersionsScreen
import com.agzos.admin.ui.theme.*
import com.agzos.admin.viewmodel.AuthViewModel

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    data object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Dashboard)
    data object Templates : Screen("templates", "Templates", Icons.Default.Description)
    data object FeatureFlags : Screen("feature_flags", "Flags", Icons.Default.Flag)
    data object Versions : Screen("versions", "Versões", Icons.Default.History)
    data object Notifications : Screen("notifications", "Notifs.", Icons.Default.Notifications)
    data object Links : Screen("links", "Links", Icons.Default.Link)
}

val bottomNavItems = listOf(
    Screen.Dashboard,
    Screen.Templates,
    Screen.FeatureFlags,
    Screen.Versions,
    Screen.Notifications,
    Screen.Links
)

@Composable
fun AppNavigation() {
    val authViewModel: AuthViewModel = hiltViewModel()
    val isLoggedIn by authViewModel.isLoggedIn.collectAsState()

    if (!isLoggedIn) {
        LoginScreen(authViewModel = authViewModel)
    } else {
        MainScaffold(authViewModel = authViewModel)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(authViewModel: AuthViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        containerColor = BackgroundDark,
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceDark,
                contentColor = TextSecondary,
                tonalElevation = androidx.compose.ui.unit.Dp(0f)
            ) {
                bottomNavItems.forEach { screen ->
                    val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.label) },
                        label = { Text(screen.label, style = MaterialTheme.typography.labelSmall) },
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
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PurplePrimary,
                            selectedTextColor = PurplePrimary,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextMuted,
                            indicatorColor = PurpleAlpha20
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(authViewModel = authViewModel)
            }
            composable(Screen.Templates.route) {
                TemplatesScreen()
            }
            composable(Screen.FeatureFlags.route) {
                FeatureFlagsScreen()
            }
            composable(Screen.Versions.route) {
                VersionsScreen()
            }
            composable(Screen.Notifications.route) {
                NotificationsScreen()
            }
            composable(Screen.Links.route) {
                LinksScreen()
            }
        }
    }
}
