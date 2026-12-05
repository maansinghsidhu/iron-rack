package io.appfactory.ironrack

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.appfactory.ironrack.platform.AppLocaleManager
import io.appfactory.ironrack.ui.AppRoot

data class LaunchActionEvent(val action: String, val token: Long)

class MainActivity : ComponentActivity() {
    private var launchAction by mutableStateOf<LaunchActionEvent?>(null)
    private var nextLaunchToken: Long = 0L

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLocaleManager.wrapContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyEdgeToEdgeTheme(darkTheme = true)
        if (savedInstanceState == null) {
            intent?.action?.let { action ->
                launchAction = LaunchActionEvent(action = action, token = ++nextLaunchToken)
            }
        }
        setContent {
            AppRoot(
                launchAction = launchAction,
                onDarkThemeResolved = ::applyEdgeToEdgeTheme,
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.action?.let { action ->
            launchAction = LaunchActionEvent(action = action, token = ++nextLaunchToken)
        }
    }

    private fun applyEdgeToEdgeTheme(darkTheme: Boolean) {
        val barStyle =
            if (darkTheme) {
                SystemBarStyle.dark(Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            }
        enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
    }

    companion object {
        const val ACTION_START_WORKOUT = "io.appfactory.ironrack.action.START_WORKOUT"
        const val ACTION_OPEN_PLATE_CALC = "io.appfactory.ironrack.action.OPEN_PLATE_CALC"
        const val ACTION_QUICK_REST_TIMER = "io.appfactory.ironrack.action.QUICK_REST_TIMER"
    }
}
