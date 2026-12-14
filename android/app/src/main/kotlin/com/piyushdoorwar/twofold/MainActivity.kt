package com.piyushdoorwar.twofold

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.piyushdoorwar.twofold.ui.GameScreen
import com.piyushdoorwar.twofold.ui.GameViewModel
import com.piyushdoorwar.twofold.ui.theme.TwofoldTheme

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels { GameViewModel.factory(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        // UI-06: the splash stays only until the saved game is loaded.
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        splash.setKeepOnScreenCondition { !viewModel.ui.value.loaded }
        // UI-05: draw behind the system bars with light icons on the dark background.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            TwofoldTheme {
                GameScreen(viewModel)
            }
        }
    }
}
