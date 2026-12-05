package io.appfactory.ironrack.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.appfactory.ironrack.AppContainer
import io.appfactory.ironrack.IronRackApplication
import io.appfactory.ironrack.LaunchActionEvent
import io.appfactory.ironrack.MainActivity
import io.appfactory.ironrack.R
import io.appfactory.ironrack.data.preferences.AppThemeMode
import io.appfactory.ironrack.platform.DistributionInfo
import io.appfactory.ironrack.ui.components.RestTimerBanner
import io.appfactory.ironrack.ui.screens.AnalyticsScreen
import io.appfactory.ironrack.ui.screens.AuthScreen
import io.appfactory.ironrack.ui.screens.LibraryScreen
import io.appfactory.ironrack.ui.screens.PlateCalculatorScreen
import io.appfactory.ironrack.ui.screens.SettingsScreen
import io.appfactory.ironrack.ui.screens.SubscriptionScreen
import io.appfactory.ironrack.ui.screens.WorkoutScreen
import io.appfactory.ironrack.ui.theme.IronRackTheme

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun AppRoot(
    launchAction: LaunchActionEvent? = null,
    container: AppContainer? = null,
    onDarkThemeResolved: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val resolvedContainer =
        container ?: (context.applicationContext as? IronRackApplication)?.container
            ?: remember(context) { AppContainer(context) }
    val viewModel: IronRackViewModel =
        viewModel(factory = IronRackViewModel.Factory(context, resolvedContainer))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val quickRestLabel = stringResource(R.string.rest_timer_quick_90s)
    LaunchedEffect(launchAction) {
        dispatchLaunchAction(launchAction?.action, quickRestLabel, viewModel::onAction)
    }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.onAction(IronRackAction.ClearStatusMessage)
    }

    val darkTheme = resolveDarkTheme(state.preferences.themeMode)
    LaunchedEffect(darkTheme) {
        onDarkThemeResolved(darkTheme)
    }

    IronRackTheme(darkTheme = darkTheme, dynamicColor = state.preferences.dynamicColor) {
        Box(modifier = modifier.fillMaxSize().semantics { testTagsAsResourceId = true }) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (state.activeOverlay == IronRackOverlay.NONE) {
                        Column {
                            RestTimerBanner(
                                state = state.restTimer,
                                onAdd30s = { viewModel.onAction(IronRackAction.AddRest30s) },
                                onSkip = { viewModel.onAction(IronRackAction.SkipRestTimer) },
                            )
                            IronRackBottomBar(
                                selectedTab = state.selectedTab,
                                onSelectTab = { viewModel.onAction(IronRackAction.SelectTab(it)) },
                            )
                        }
                    }
                },
            ) { innerPadding ->
                IronRackMainContent(
                    state = state,
                    onAction = viewModel::onAction,
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                )
            }
        }
    }
}

@Composable
private fun IronRackMainContent(
    state: IronRackUiState,
    onAction: (IronRackAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state.activeOverlay) {
        IronRackOverlay.AUTH ->
            if (!DistributionInfo.IS_FOSS) {
                AuthScreen(state = state, onAction = onAction)
            } else {
                SettingsScreen(state, onAction, modifier)
            }
        IronRackOverlay.SUBSCRIPTION -> SubscriptionScreen(state = state, onAction = onAction)
        IronRackOverlay.NONE -> IronRackTabContent(state = state, onAction = onAction, modifier = modifier)
    }
}

private fun dispatchLaunchAction(action: String?, quickRestLabel: String, onAction: (IronRackAction) -> Unit) {
    when (action) {
        MainActivity.ACTION_START_WORKOUT ->
            onAction(IronRackAction.StartEmptyWorkout(preserveExisting = true))
        MainActivity.ACTION_OPEN_PLATE_CALC -> onAction(IronRackAction.SelectTab(IronRackTab.PLATES))
        MainActivity.ACTION_QUICK_REST_TIMER -> onAction(IronRackAction.StartRestTimer(90, quickRestLabel))
    }
}

@Composable
private fun resolveDarkTheme(mode: AppThemeMode): Boolean = when (mode) {
    AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    AppThemeMode.DARK -> true
    AppThemeMode.LIGHT -> false
}

@Composable
private fun IronRackTabContent(
    state: IronRackUiState,
    onAction: (IronRackAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (state.selectedTab) {
        IronRackTab.WORKOUT -> WorkoutScreen(state, onAction, modifier)
        IronRackTab.PLATES -> PlateCalculatorScreen(state, onAction, modifier)
        IronRackTab.LIBRARY -> LibraryScreen(state, onAction, modifier)
        IronRackTab.PROGRESS -> AnalyticsScreen(state, onAction, modifier)
        IronRackTab.SETTINGS -> SettingsScreen(state, onAction, modifier)
    }
}

@Composable
private fun IronRackBottomBar(selectedTab: IronRackTab, onSelectTab: (IronRackTab) -> Unit) {
    NavigationBar {
        IronRackTab.entries.forEach { tab ->
            val icon =
                when (tab) {
                    IronRackTab.WORKOUT -> Icons.Default.FitnessCenter
                    IronRackTab.PLATES -> Icons.Default.Calculate
                    IronRackTab.LIBRARY -> Icons.AutoMirrored.Filled.MenuBook
                    IronRackTab.PROGRESS -> Icons.AutoMirrored.Filled.ShowChart
                    IronRackTab.SETTINGS -> Icons.Default.Settings
                }
            val label = stringResource(tab.labelRes)
            NavigationBarItem(
                selected = selectedTab == tab,
                onClick = { onSelectTab(tab) },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag(tab.testTag),
            )
        }
    }
}
