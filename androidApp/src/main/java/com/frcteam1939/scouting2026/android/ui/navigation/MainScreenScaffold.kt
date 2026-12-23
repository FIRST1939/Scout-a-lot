package com.frcteam1939.scouting2026.android.ui.navigation

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun MainScreenScaffold(
    navController: NavController,
    drawerState: DrawerState,
    scope: CoroutineScope,
    topBar: @Composable () -> Unit = { DefaultTopBar(onOpenDrawer = { scope.launch { drawerState.open() } }) },
    modifier: Modifier = Modifier,
    onCurrentPageClicked: () -> Unit = {},
    content: @Composable () -> Unit,
) {
    // List of items to show in the Navigation Drawer
    val items = listOf(
        Screen.ScoutMatches,
        Screen.MatchReports,
        Screen.TeamStats,
        Screen.Sync,
        Screen.DataChecklist,
        Screen.EditForms,
    )

    val currentRoute = navController.currentBackStackEntry?.destination?.route
    val selectedItem = items.indexOfFirst { it.route == currentRoute }

    // Building the hidden items right away would slow down switching pages
    var showItems by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(TAB_ANIMATION_MILLIS * 2L)
        showItems = true
    }

    ModalNavigationDrawer(
        drawerState = drawerState, drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.primary,
            ) {
                // Keeps the drawer the same width without items, or it could get stuck while closing
                Spacer(Modifier.fillMaxWidth().height(12.dp))
                if (showItems || drawerState.targetValue == DrawerValue.Open) items.forEachIndexed { index, screen ->
                    NavigationDrawerItem(
                        icon = {
                            Icon(
                                screen.icon,
                                contentDescription = screen.label
                            )
                        },
                        label = { Text(screen.label) },
                        selected = index == selectedItem,
                        onClick = {
                            scope.launch { drawerState.close() }
                            if (screen.route != currentRoute) {
                                navController.navigateToTopLevel(screen.route)
                            } else {
                                onCurrentPageClicked()
                            }
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.onBackground,
                            selectedIconColor = MaterialTheme.colorScheme.onBackground,
                            unselectedContainerColor = MaterialTheme.colorScheme.primary,
                            unselectedTextColor = MaterialTheme.colorScheme.onPrimary,
                            unselectedIconColor = MaterialTheme.colorScheme.onPrimary,
                        )
                    )
                }
            }
        }) {
        Scaffold(
            modifier = modifier,
            topBar = topBar
        ) { innerPadding ->
            Surface(Modifier.padding(innerPadding).consumeWindowInsets(innerPadding)) { content() }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun DefaultTopBar(onOpenDrawer: () -> Unit) {
    TopAppBar(
        title = { Text("Scout-a-lot") },
        navigationIcon = { MenuButton(onOpenDrawer) },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onBackground,
            navigationIconContentColor = MaterialTheme.colorScheme.onBackground
        )
    )
}

@Composable
fun MenuButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(imageVector = Icons.Default.Menu, contentDescription = "Menu")
    }
}
