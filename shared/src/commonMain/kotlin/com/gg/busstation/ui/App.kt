package com.gg.busstation.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.gg.busstation.InitProgress
import com.gg.busstation.data.model.ListItemData
import com.gg.busstation.ui.screen.AboutScreen
import com.gg.busstation.ui.screen.HomeScreen
import com.gg.busstation.ui.screen.SearchScreen
import com.gg.busstation.ui.screen.SettingsScreen
import com.gg.busstation.ui.screen.StopBottomSheet
import com.gg.busstation.ui.theme.BusStationTheme
import com.gg.busstation.viewmodel.AppViewModel
import org.koin.compose.viewmodel.koinViewModel

sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector,
) {
    data object Home : Screen("home", "Home", Icons.Default.Home)

    data object Search : Screen("search", "Search", Icons.Default.Search)

    data object Settings : Screen("settings", "Settings", Icons.Default.Settings)

    data object About : Screen("about", "About", Icons.Default.Settings)
}

val bottomNavItems = listOf(Screen.Home, Screen.Search, Screen.Settings)

@Composable
fun App() {
    BusStationTheme {
        val navController = rememberNavController()
        var selectedItem by remember { mutableStateOf<ListItemData?>(null) }

        val appViewModel: AppViewModel = koinViewModel()

        @Suppress("LocalVariableName")
        val _initState by appViewModel.initState.collectAsState()
        val initState = _initState
        println("[App] initState=$initState")

        val isInitDone = initState is InitProgress.Finish

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("HK BusNow") },
                )
            },
            bottomBar = { if (isInitDone) BottomNavBar(navController) },
        ) { padding ->
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(padding),
            ) {
                if (isInitDone) {
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Home.route,
                        modifier = Modifier.fillMaxSize(),
                        enterTransition = { fadeIn() + slideInHorizontally { it / 4 } },
                        exitTransition = { fadeOut() + slideOutHorizontally { -it / 4 } },
                        popEnterTransition = { fadeIn() + slideInHorizontally { -it / 4 } },
                        popExitTransition = { fadeOut() + slideOutHorizontally { it / 4 } },
                    ) {
                        composable(Screen.Home.route) {
                            HomeScreen(
                                onItemClick = { selectedItem = it },
                            )
                        }
                        composable(Screen.Search.route) {
                            SearchScreen(
                                onItemClick = { selectedItem = it },
                            )
                        }
                        composable(Screen.Settings.route) { SettingsScreen(navController) }
                        composable(Screen.About.route) { AboutScreen(navController) }
                    }
                }

                when (initState) {
                    is InitProgress.Start -> {
                        InitDialog(progress = 0, total = 0, tip = "")
                    }

                    is InitProgress.Progress -> {
                        InitDialog(
                            progress = initState.current,
                            total = initState.total,
                            tip = initState.tip,
                        )
                    }

                    else -> {}
                }
            }
        }

        selectedItem?.let { item ->
            StopBottomSheet(
                item = item,
                onDismiss = { selectedItem = null },
            )
        }
    }
}

@Composable
private fun InitDialog(
    progress: Int,
    total: Int,
    tip: String,
) {
    AlertDialog(
        onDismissRequest = { },
        title = { Text("Initializing data") },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (total > 0) {
                    Text("$progress / $total", fontSize = 14.sp)
                }
                if (tip.isNotBlank()) {
                    Text(tip, fontSize = 14.sp)
                }
                androidx.compose.foundation.layout.Spacer(
                    modifier = Modifier.padding(vertical = 8.dp),
                )
                CircularProgressIndicator()
            }
        },
        confirmButton = {},
    )
}

@Composable
private fun BottomNavBar(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationBar {
        bottomNavItems.forEach { screen ->
            NavigationBarItem(
                icon = { Icon(screen.icon, contentDescription = screen.title) },
                label = { Text(screen.title) },
                selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                onClick = {
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
            )
        }
    }
}
