package com.example.final_sephiskveradze

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

sealed class AppDestination(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    data object Onboarding : AppDestination("onboarding", "Welcome", Icons.Default.Info)
    data object Brush : AppDestination("brush", "Brush", Icons.Default.Timer)
    data object History : AppDestination("history", "History", Icons.Default.History)
    data object Settings : AppDestination("settings", "Settings", Icons.Default.Settings)
    data object About : AppDestination("about", "About", Icons.Default.Info)
}

private val drawerDestinations = listOf(
    AppDestination.Brush,
    AppDestination.History,
    AppDestination.Settings,
    AppDestination.About
)

private val bottomBarDestinations = listOf(AppDestination.Brush, AppDestination.History)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToothbrushApp(settingsViewModel: SettingsViewModel = viewModel()) {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()

    var startDestination by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val onboardingDone = settingsViewModel.settings.first().onboardingCompleted
        startDestination = if (onboardingDone) {
            AppDestination.Brush.route
        } else {
            AppDestination.Onboarding.route
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    if (startDestination == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val isOnboardingScreen = currentRoute == AppDestination.Onboarding.route ||
        (currentRoute == null && startDestination == AppDestination.Onboarding.route)
    val showChrome = !isOnboardingScreen
    val currentDestination = drawerDestinations.find { it.route == currentRoute } ?: AppDestination.Brush

    val navHost: @Composable (Modifier) -> Unit = { modifier ->
        NavHost(
            navController = navController,
            startDestination = startDestination!!,
            modifier = modifier
        ) {
            composable(AppDestination.Onboarding.route) {
                OnboardingScreen(
                    onComplete = {
                        settingsViewModel.completeOnboarding()
                        navController.navigate(AppDestination.Brush.route) {
                            popUpTo(AppDestination.Onboarding.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(AppDestination.Brush.route) { ToothbrushScreen() }
            composable(AppDestination.History.route) { HistoryScreen() }
            composable(AppDestination.Settings.route) {
                SettingsScreen(viewModel = settingsViewModel)
            }
            composable(AppDestination.About.route) { AboutScreen() }
        }
    }

    if (!showChrome) {
        navHost(Modifier.fillMaxSize())
        return
    }

    val drawerState = rememberDrawerState(DrawerValue.Closed)

    LaunchedEffect(Unit) {
        drawerState.snapTo(DrawerValue.Closed)
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = true,
        drawerContent = {
            ModalDrawerSheet {
                Text(
                    text = "Menu",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 24.dp)
                )
                drawerDestinations.forEach { destination ->
                    NavigationDrawerItem(
                        label = { Text(destination.title) },
                        selected = currentRoute == destination.route,
                        onClick = {
                            scope.launch { drawerState.close() }
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(destination.icon, contentDescription = destination.title) }
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = if (currentRoute == AppDestination.Brush.route) {
                                "Brush Coach"
                            } else {
                                currentDestination.title
                            },
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            },
            bottomBar = {
                if (currentRoute in bottomBarDestinations.map { it.route }) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        bottomBarDestinations.forEach { destination ->
                            NavigationBarItem(
                                selected = currentRoute == destination.route,
                                onClick = {
                                    navController.navigate(destination.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(destination.icon, contentDescription = destination.title) },
                                label = { Text(destination.title) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            navHost(Modifier.padding(innerPadding))
        }
    }
}
