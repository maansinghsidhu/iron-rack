package io.appfactory.ironrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.appfactory.ironrack.ui.AppRoot
import io.appfactory.ironrack.ui.theme.AppFactoryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppFactoryTheme {
                AppRoot()
            }
        }
    }
}
