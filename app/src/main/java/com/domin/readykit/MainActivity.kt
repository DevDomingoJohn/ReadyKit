package com.domin.readykit

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.domin.readykit.AboutScreen
import com.domin.readykit.contacts.ContactsScreen
import com.domin.readykit.home.DashboardScreen
import com.domin.readykit.kits.KitDetailsScreen
import com.domin.readykit.kits.KitsScreen
import com.domin.readykit.ui.theme.ReadyKitTheme
import kotlinx.serialization.Serializable

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = getSharedPreferences("ready_kit_prefs", Context.MODE_PRIVATE)
        setContent {
            var isDarkMode by remember { 
                mutableStateOf(prefs.getBoolean("is_dark_mode", true)) 
            }
            ReadyKitTheme(darkTheme = isDarkMode) {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                val kitDetails = if (currentDestination?.hasRoute(KitDetails::class) == true) {
                    navBackStackEntry?.toRoute<KitDetails>()
                } else null

                val isTopLevelDestination = currentDestination?.hasRoute(Dashboard::class) == true ||
                        currentDestination?.hasRoute(Kits::class) == true ||
                        currentDestination?.hasRoute(Contacts::class) == true

                val title = when {
                    currentDestination?.hasRoute(About::class) == true -> "About"
                    kitDetails != null -> kitDetails.name
                    currentDestination?.hasRoute(Kits::class) == true -> "My Kits"
                    currentDestination?.hasRoute(Contacts::class) == true -> "Emergency Contacts"
                    currentDestination?.hasRoute(Dashboard::class) == true -> "Ready Kit"
                    else -> "Ready Kit"
                }

                var showAddKitDialog by remember { mutableStateOf(false) }
                var showAddItemDialog by remember { mutableStateOf(false) }
                var showAddContactDialog by remember { mutableStateOf(false) }
                var showMenu by remember { mutableStateOf(false) }

                val context = LocalContext.current
                var lastBackPressTime by remember { mutableLongStateOf(0L) }

                @Composable
                fun TopLevelBackHandler() {
                    BackHandler {
                        val currentTime = System.currentTimeMillis()
                        if (currentTime - lastBackPressTime < 2000) {
                            (context as? Activity)?.finish()
                        } else {
                            lastBackPressTime = currentTime
                            Toast.makeText(context, "Press back again to exit", Toast.LENGTH_SHORT).show()
                        }
                    }
                }

                Scaffold(
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = {
                                Text(title)
                            },
                            navigationIcon = {
                                if (currentDestination?.hasRoute(Dashboard::class) == true) {
                                    IconButton(onClick = { navController.navigate(About) }) {
                                        Image(
                                            painter = painterResource(R.drawable.logo), // Placeholder for app icon
                                            contentDescription = "About"
                                        )
                                    }
                                } else if (!isTopLevelDestination && navController.previousBackStackEntry != null) {
                                    IconButton(onClick = { navController.navigateUp() }) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Back"
                                        )
                                    }
                                }
                            },
                            actions = {
                                IconButton(
                                    onClick = { showMenu = !showMenu }
                                ) {
                                    Icon(Icons.Default.MoreVert, "Options")
                                }
                                DropdownMenu(
                                    expanded = showMenu,
                                    onDismissRequest = { showMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(if (isDarkMode) "Light Mode" else "Dark Mode") },
                                        onClick = {
                                            isDarkMode = !isDarkMode
                                            prefs.edit().putBoolean("is_dark_mode", isDarkMode).apply()
                                            showMenu = false
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = if (isDarkMode) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                                contentDescription = null
                                            )
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("About") },
                                        onClick = {
                                            navController.navigate(About)
                                            showMenu = false
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Info,
                                                contentDescription = null
                                            )
                                        }
                                    )
                                }
                            }
                        )
                    },
                    bottomBar = {
                        if (isTopLevelDestination) {
                            NavigationBar {
                                val items = listOf(
                                    BottomNavItem.DashboardItem,
                                    BottomNavItem.KitsItem,
                                    BottomNavItem.ContactsItem
                                )

                                items.forEach { item ->
                                    NavigationBarItem(
                                        icon = { Icon(item.icon, contentDescription = item.title) },
                                        label = { Text(item.title) },
                                        selected = currentDestination?.hasRoute(item.route::class) == true,
                                        onClick = {
                                            navController.navigate(item.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                    inclusive = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    },
                    floatingActionButton = {
                        when {
                            currentDestination?.hasRoute(Kits::class) == true -> {
                                FloatingActionButton(
                                    onClick = { showAddKitDialog = true }
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Add Kit")
                                }
                            }
                            currentDestination?.hasRoute(KitDetails::class) == true -> {
                                FloatingActionButton(
                                    onClick = { showAddItemDialog = true }
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Add Item")
                                }
                            }
                            currentDestination?.hasRoute(Contacts::class) == true -> {
                                FloatingActionButton(
                                    onClick = { showAddContactDialog = true }
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Add Contact")
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                    navController = navController,
                    startDestination = Dashboard,

                    modifier = Modifier.padding(innerPadding),
                    enterTransition = {
                        val fromIndex = getRouteIndex(initialState.destination)
                        val toIndex = getRouteIndex(targetState.destination)
                        if (toIndex > fromIndex) {
                            slideIntoContainer(
                                AnimatedContentTransitionScope.SlideDirection.Left,
                                animationSpec = tween(300)
                            )
                        } else {
                            slideIntoContainer(
                                AnimatedContentTransitionScope.SlideDirection.Right,
                                animationSpec = tween(300)
                            )
                        }
                    },
                    exitTransition = {
                        val fromIndex = getRouteIndex(initialState.destination)
                        val toIndex = getRouteIndex(targetState.destination)
                        if (toIndex > fromIndex) {
                            slideOutOfContainer(
                                AnimatedContentTransitionScope.SlideDirection.Left,
                                animationSpec = tween(300)
                            )
                        } else {
                            slideOutOfContainer(
                                AnimatedContentTransitionScope.SlideDirection.Right,
                                animationSpec = tween(300)
                            )
                        }
                    },
                    popEnterTransition = {
                        val fromIndex = getRouteIndex(initialState.destination)
                        val toIndex = getRouteIndex(targetState.destination)
                        if (toIndex > fromIndex) {
                            slideIntoContainer(
                                AnimatedContentTransitionScope.SlideDirection.Left,
                                animationSpec = tween(300)
                            )
                        } else {
                            slideIntoContainer(
                                AnimatedContentTransitionScope.SlideDirection.Right,
                                animationSpec = tween(300)
                            )
                        }
                    },
                    popExitTransition = {
                        val fromIndex = getRouteIndex(initialState.destination)
                        val toIndex = getRouteIndex(targetState.destination)
                        if (toIndex > fromIndex) {
                            slideOutOfContainer(
                                AnimatedContentTransitionScope.SlideDirection.Left,
                                animationSpec = tween(300)
                            )
                        } else {
                            slideOutOfContainer(
                                AnimatedContentTransitionScope.SlideDirection.Right,
                                animationSpec = tween(300)
                            )
                        }
                    }
                ) {
                        composable<Dashboard> {
                            TopLevelBackHandler()
                            DashboardScreen(
                                onNavigateToKit = { id, name ->
                                    navController.navigate(KitDetails(id, name))
                                }
                            )
                        }
                        composable<Kits> {
                            TopLevelBackHandler()
                            KitsScreen(
                                showAddDialog = showAddKitDialog,
                                onDismissDialog = { showAddKitDialog = false },
                                onKitClick = { id, name ->
                                    navController.navigate(KitDetails(id, name))
                                }
                            )
                        }
                        composable<KitDetails> { backStackEntry ->
                            val details: KitDetails = backStackEntry.toRoute()
                            KitDetailsScreen(
                                kitId = details.id,
                                showAddDialog = showAddItemDialog,
                                onDismissDialog = { showAddItemDialog = false }
                            )
                        }
                        composable<Contacts> {
                            TopLevelBackHandler()
                            ContactsScreen(
                                showAddDialog = showAddContactDialog,
                                onDismissDialog = { showAddContactDialog = false }
                            )
                        }
                        composable<About> {
                            AboutScreen()
                        }
                    }
                }
            }
        }
    }
}

// A sealed class to represent each tab
sealed class BottomNavItem<T : Any>(
    val route: T,
    val title: String,
    val icon: ImageVector
) {
    data object DashboardItem : BottomNavItem<Dashboard>(
        route = Dashboard,
        title = "Home",
        icon = Icons.Default.Home
    )
    data object KitsItem : BottomNavItem<Kits>(
        route = Kits,
        title = "Kits",
        icon = Icons.Default.Backpack
    )
    data object ContactsItem : BottomNavItem<Contacts>(
        route = Contacts,
        title = "Contacts",
        icon = Icons.Default.Phone
    )
}

@Serializable
object Dashboard
@Serializable
object Kits
@Serializable
data class KitDetails(val id: Int, val name: String)
@Serializable
object Contacts
@Serializable
object About

private fun getRouteIndex(destination: androidx.navigation.NavDestination?): Int {
    return when {
        destination?.hasRoute(About::class) == true -> -1
        destination?.hasRoute(Dashboard::class) == true -> 0
        destination?.hasRoute(Kits::class) == true -> 1
        destination?.hasRoute(KitDetails::class) == true -> 2
        destination?.hasRoute(Contacts::class) == true -> 2
        else -> 0
    }
}
