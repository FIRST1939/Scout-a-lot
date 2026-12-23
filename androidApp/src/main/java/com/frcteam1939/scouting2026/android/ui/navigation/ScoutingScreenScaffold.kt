package com.frcteam1939.scouting2026.android.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animate
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.frcteam1939.scouting2026.android.ui.AdaptiveTypography
import com.frcteam1939.scouting2026.android.ui.TagsAndWarnings
import com.frcteam1939.scouting2026.android.ui.screens.ScoutMatchesScreen
import com.frcteam1939.scouting2026.android.ui.screens.ScoutPitScreen
import com.frcteam1939.scouting2026.android.ui.screens.SettingsScreen
import com.frcteam1939.scouting2026.feature.scouting.ScoutingViewModel
import com.frcteam1939.scouting2026.feature.settings.SettingsViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

private val bottomBarTabs = ScoutingPage.entries.map { BottomBarTab(it.label, it.icon) }

/**
 * Scout Matches, Scout Pits and Settings
 * They stay built while another one is showing to reduce lag
 */
@Composable
fun ScoutingTabs(
    navController: NavController,
    drawerState: DrawerState,
    scope: CoroutineScope,
    selectedTab: MutableIntState,
    scoutingViewModel: ScoutingViewModel,
    settingsViewModel: SettingsViewModel
) {
    val openDrawer: () -> Unit = { scope.launch { drawerState.open() } }
    val openSettings = { selectedTab.intValue = ScoutingPage.SETTINGS.ordinal }

    BackToFirstTab(selectedTab)

    MainScreenScaffold(
        navController = navController,
        drawerState = drawerState,
        scope = scope,
        topBar = {},
        onCurrentPageClicked = { selectedTab.intValue = 0 }
    ) {
        Scaffold(bottomBar = { ScoutingTabsBar(selectedTab) }) { innerPadding ->
            Surface(
                modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding).imePadding(),
                color = MaterialTheme.colorScheme.background
            ) {
                Box(Modifier.fillMaxSize()) {
                    ScoutingTabPage(ScoutingPage.MATCHES, selectedTab) {
                        LargeTitlePage("Scout-a-lot", scoutingViewModel, openDrawer, scrollable = false) {
                            ScoutMatchesScreen(navController, scoutingViewModel, onOpenSettings = openSettings)
                        }
                    }
                    ScoutingTabPage(ScoutingPage.PITS, selectedTab) {
                        LargeTitlePage("Scout Pits", scoutingViewModel, openDrawer) {
                            ScoutPitScreen(scoutingViewModel, navController, onOpenSettings = openSettings)
                        }
                    }
                    ScoutingTabPage(ScoutingPage.SETTINGS, selectedTab) {
                        Column {
                            DefaultTopBar(openDrawer)
                            SettingsScreen(navController, settingsViewModel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BackToFirstTab(selectedTab: MutableIntState) {
    BackHandler(enabled = selectedTab.intValue != 0) { selectedTab.intValue = 0 }
}

@Composable
private fun ScoutingTabsBar(selectedTab: MutableIntState) {
    val focusManager = LocalFocusManager.current

    AdaptiveTypography {
        ScoutingBottomBar(
            tabs = bottomBarTabs,
            selectedIndex = selectedTab.intValue,
            onTabSelected = {
                focusManager.clearFocus()
                selectedTab.intValue = it
            }
        )
    }
}

@Composable
private fun ScoutingTabPage(page: ScoutingPage, selectedTab: MutableIntState, content: @Composable () -> Unit) {
    var built by remember { mutableStateOf(selectedTab.intValue == page.ordinal) }

    // The other pages are built one at a time once the first one is showing
    LaunchedEffect(Unit) {
        withTimeoutOrNull(600L + 300L * page.ordinal) {
            snapshotFlow { selectedTab.intValue }.first { it == page.ordinal }
        }
        built = true
    }
    if (!built) return

    Box(
        Modifier.layout { measurable, constraints ->
            val placeable = measurable.measure(constraints)
            layout(placeable.width, placeable.height) {
                // ain't no one using this app with a screen reader
                if (selectedTab.intValue == page.ordinal) placeable.place(0, 0)
            }
        }
    ) { content() }
}

private val COLLAPSED_TITLE_HEIGHT = 64.dp
private val EXPANDED_TITLE_HEIGHT = 120.dp

// Pages that don't scroll shrink the title so everything fits on small devices
@Composable
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
private fun LargeTitlePage(
    title: String,
    scoutingViewModel: ScoutingViewModel,
    onOpenDrawer: () -> Unit,
    scrollable: Boolean = true,
    content: @Composable () -> Unit,
) {
    val settings by scoutingViewModel.settings.collectAsState()
    val collapsedOffset = with(LocalDensity.current) { (COLLAPSED_TITLE_HEIGHT - EXPANDED_TITLE_HEIGHT).toPx() }
    val shortScreen = !scrollable && LocalConfiguration.current.screenHeightDp < 700
    val titleState = rememberTopAppBarState(
        initialHeightOffsetLimit = collapsedOffset,
        initialHeightOffset = if (shortScreen) collapsedOffset else 0f
    )
    val scrollBehavior = if (scrollable) TopAppBarDefaults.exitUntilCollapsedScrollBehavior(titleState)
    else TopAppBarDefaults.pinnedScrollBehavior(titleState)

    if (!scrollable) {
        val collapsed = shortScreen || WindowInsets.isImeVisible
        LaunchedEffect(collapsed, collapsedOffset) {
            animate(titleState.heightOffset, if (collapsed) collapsedOffset else 0f) { offset, _ ->
                titleState.heightOffset = offset
            }
        }
    }

    Column(if (scrollable) Modifier.nestedScroll(scrollBehavior.nestedScrollConnection) else Modifier) {
        LargeTitleTopBar(title, settings?.deviceRobotAssignment, scrollBehavior, onOpenDrawer)
        AdaptiveTypography(content)
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun LargeTitleTopBar(
    title: String,
    robotAssignment: String?,
    scrollBehavior: TopAppBarScrollBehavior,
    onOpenDrawer: () -> Unit
) {
    AdaptiveTypography {
        val typography = MaterialTheme.typography
        // LargeTopAppBar takes its big and small title styles from these two
        MaterialTheme(
            typography = typography.copy(
                headlineMedium = typography.displayMedium,
                titleLarge = typography.headlineMedium
            )
        ) {
            LargeTopAppBar(
                title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = { MenuButton(onOpenDrawer) },
                actions = {
                    Row(Modifier.padding(end = 12.dp)) {
                        TagsAndWarnings.RobotAssignmentTag(robotAssignment)
                    }
                },
                collapsedHeight = COLLAPSED_TITLE_HEIGHT,
                expandedHeight = EXPANDED_TITLE_HEIGHT,
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                ),
                scrollBehavior = scrollBehavior
            )
        }
    }
}
