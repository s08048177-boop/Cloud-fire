package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.CloudPortal
import com.example.data.MemoryMonitor
import com.example.data.appStringsFor
import com.example.ui.screens.CloudBrowserScreen
import com.example.ui.screens.CloudHubScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MemoryVaultScreen
import com.example.ui.theme.CloudFireTheme

const val ROUTE_HOME = "home"
const val ROUTE_CLOUD = "cloud"
const val ROUTE_MEMORY = "memory"
const val ROUTE_BROWSER = "cloud_browser"

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

@Composable
fun CloudFireApp(
    viewModel: MainViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = remember(state.preferences.language) {
        appStringsFor(state.preferences.language)
    }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_HOME
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.cacheEventCounter) {
        if (state.cacheEventCounter > 0) {
            val freed = state.lastCacheMessageBytes ?: 0L
            val message = if (freed > 0L) {
                strings.cacheClearedMsg(MemoryMonitor.formatBytes(freed))
            } else {
                strings.cacheAlreadyClean
            }
            snackbarHostState.showSnackbar(message)
        }
    }

    val openPortal: (CloudPortal) -> Unit = { portal ->
        viewModel.openBrowserPortal(portal.name, portal.url)
        navController.navigate(ROUTE_BROWSER)
    }

    val navigateTab: (String) -> Unit = { route ->
        viewModel.refreshTelemetry()
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    CloudFireTheme(
        darkTheme = true,
        isUrdu = strings.isUrdu,
    ) {
        val tabs = remember(strings) {
            listOf(
                NavTab(ROUTE_HOME, strings.navHome, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home_tab"),
                NavTab(ROUTE_CLOUD, strings.navCloud, Icons.Rounded.Cloud, Icons.Outlined.Cloud, "nav_cloud_tab"),
                NavTab(ROUTE_MEMORY, strings.navMemory, Icons.Rounded.Memory, Icons.Outlined.Memory, "nav_memory_tab"),
            )
        }
        val showChrome = currentRoute != ROUTE_BROWSER

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (showChrome && !useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 6.dp,
                        ) {
                            tabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTab(tab.route) },
                                    modifier = Modifier.testTag(tab.testTag),
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(if (showChrome) innerPadding else androidx.compose.foundation.layout.PaddingValues(0.dp)),
                ) {
                    if (showChrome && useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ) {
                            tabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTab(tab.route) },
                                    modifier = Modifier.testTag(tab.testTag),
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_HOME,
                        ) {
                            composable(ROUTE_HOME) {
                                HomeScreen(
                                    strings = strings,
                                    memory = state.memory,
                                    cacheCapMb = state.preferences.cacheCapMb,
                                    networkState = state.networkState,
                                    onOpenPortal = openPortal,
                                    onOpenCloudTab = { navigateTab(ROUTE_CLOUD) },
                                    onOpenMemoryTab = { navigateTab(ROUTE_MEMORY) },
                                    onClearCache = { viewModel.clearCacheNow() },
                                )
                            }
                            composable(ROUTE_CLOUD) {
                                CloudHubScreen(
                                    strings = strings,
                                    networkState = state.networkState,
                                    customPortals = state.customPortals,
                                    onOpenInApp = openPortal,
                                    onAddPortal = { name, url -> viewModel.addCustomPortal(name, url) },
                                    onRemovePortal = { id -> viewModel.removeCustomPortal(id) },
                                )
                            }
                            composable(ROUTE_MEMORY) {
                                MemoryVaultScreen(
                                    strings = strings,
                                    memory = state.memory,
                                    preferences = state.preferences,
                                    onRefresh = { viewModel.refreshTelemetry() },
                                    onClearCache = { viewModel.clearCacheNow() },
                                    onCacheCapChange = { viewModel.setCacheCapMb(it) },
                                    onLanguageChange = { viewModel.setLanguage(it) },
                                    onAutoClearChange = { viewModel.setAutoClearOnExit(it) },
                                    onDesktopDefaultChange = { viewModel.setDesktopModeDefault(it) },
                                    onLandscapeDefaultChange = { viewModel.setLandscapeDefault(it) },
                                )
                            }
                            composable(ROUTE_BROWSER) {
                                val url = state.activeBrowserUrl ?: "https://www.easyfun.gg"
                                val title = state.activeBrowserTitle ?: "Cloud Gaming"
                                CloudBrowserScreen(
                                    title = title,
                                    url = url,
                                    strings = strings,
                                    networkState = state.networkState,
                                    cacheBytes = state.memory.appTotalCacheBytes,
                                    defaultDesktopMode = state.preferences.desktopModeDefault,
                                    defaultLandscape = state.preferences.landscapeDefault,
                                    onClearCache = { viewModel.clearCacheNow() },
                                    onExit = {
                                        viewModel.clearCacheSilentlyIfEnabled()
                                        navController.popBackStack()
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
