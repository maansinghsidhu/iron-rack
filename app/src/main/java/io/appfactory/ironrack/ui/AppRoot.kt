package io.appfactory.ironrack.ui

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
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
import android.graphics.Color as AndroidColor

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun AppRoot(launchAction: LaunchActionEvent? = null, container: AppContainer? = null, modifier: Modifier = Modifier) {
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

    LaunchedEffect(state.activeOverlay) {
        snackbarHostState.currentSnackbarData?.dismiss()
    }

    RestTimerNotificationPermissionEffect(isTimerRunning = state.restTimer.isRunning)

    val darkTheme = resolveDarkTheme(state.preferences.themeMode)
    SystemBarsEdgeToEdgeEffect(useDarkTheme = darkTheme)

    IronRackTheme(darkTheme = darkTheme, dynamicColor = state.preferences.dynamicColor) {
        val barInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout)
        val showModalOverlay =
            state.activeOverlay == IronRackOverlay.SUBSCRIPTION ||
                (state.activeOverlay == IronRackOverlay.AUTH && !DistributionInfo.IS_FOSS)

        Box(modifier = modifier.fillMaxSize().semantics { testTagsAsResourceId = true }) {
            when {
                state.activeOverlay == IronRackOverlay.AUTH && !DistributionInfo.IS_FOSS ->
                    AuthScreen(state = state, onAction = viewModel::onAction)
                state.activeOverlay == IronRackOverlay.SUBSCRIPTION ->
                    SubscriptionScreen(state = state, onAction = viewModel::onAction)
                else ->
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        contentWindowInsets = barInsets,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        bottomBar = {
                            IronRackBottomBarSection(
                                state = state,
                                barInsets = barInsets,
                                onAction = viewModel::onAction,
                            )
                        },
                    ) { innerPadding ->
                        IronRackMainContent(
                            state = state,
                            onAction = viewModel::onAction,
                            modifier = Modifier.fillMaxSize().padding(innerPadding),
                        )
                    }
            }
            if (showModalOverlay) {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(16.dp),
                )
            }
        }
    }
}

@Composable
private fun IronRackBottomBarSection(
    state: IronRackUiState,
    barInsets: WindowInsets,
    onAction: (IronRackAction) -> Unit,
) {
    Column {
        RestTimerBanner(
            state = state.restTimer,
            onAdd30s = { onAction(IronRackAction.AddRest30s) },
            onSkip = { onAction(IronRackAction.SkipRestTimer) },
        )
        IronRackBottomBar(
            selectedTab = state.selectedTab,
            onSelectTab = { onAction(IronRackAction.SelectTab(it)) },
            windowInsets = barInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
        )
    }
}

@Composable
private fun SystemBarsEdgeToEdgeEffect(useDarkTheme: Boolean) {
    val context = LocalContext.current
    val view = LocalView.current
    val componentActivity = context.findComponentActivity()
    if (!view.isInEditMode) {
        DisposableEffect(componentActivity, view, useDarkTheme) {
            val barStyle =
                SystemBarStyle.auto(
                    lightScrim = AndroidColor.TRANSPARENT,
                    darkScrim = AndroidColor.TRANSPARENT,
                ) { useDarkTheme }
            componentActivity?.enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            (componentActivity?.window ?: view.context.findActivity()?.window)?.let { window ->
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !useDarkTheme
                    isAppearanceLightNavigationBars = !useDarkTheme
                }
            }
            onDispose {}
        }
    }
}

@Composable
private fun RestTimerNotificationPermissionEffect(isTimerRunning: Boolean) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val context = LocalContext.current
    val activity = context.findComponentActivity() ?: return
    var promptedThisSession by rememberSaveable { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(isTimerRunning, activity) {
        if (isTimerRunning && !promptedThisSession) {
            val granted =
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                promptedThisSession = true
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}

internal tailrec fun Context.findComponentActivity(): ComponentActivity? = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.findComponentActivity()
    else -> null
}

internal tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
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
private fun IronRackBottomBar(
    selectedTab: IronRackTab,
    onSelectTab: (IronRackTab) -> Unit,
    windowInsets: WindowInsets,
) {
    NavigationBar(windowInsets = windowInsets) {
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
