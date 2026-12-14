package com.example.pg77slot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.pg77slot.data.GameRepository
import com.example.pg77slot.ui.GatotKacaScreen
import com.example.pg77slot.ui.HistoryModal
import com.example.pg77slot.ui.LobbyScreen
import com.example.pg77slot.ui.SettingsModal
import com.example.pg77slot.ui.WildBountyScreen
import com.example.pg77slot.ui.theme.PG77SlotTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        GameRepository.init(applicationContext)

        // Enable immersive full-screen landscape mode
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val windowInsetsController = WindowInsetsControllerCompat(window, window.decorView)
        windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())
        windowInsetsController.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        setContent {
            PG77SlotTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    var currentScreen by remember { mutableStateOf("lobby") }
                    var showHistory by remember { mutableStateOf(false) }
                    var showSettings by remember { mutableStateOf(false) }

                    Box(modifier = Modifier.fillMaxSize()) {
                        when (currentScreen) {
                            "lobby" -> LobbyScreen(
                                onSelectGame = { gameId -> currentScreen = gameId },
                                onOpenHistory = { showHistory = true },
                                onOpenProfile = { showSettings = true },
                                onLogout = { finish() }
                            )
                            "gatotkaca" -> GatotKacaScreen(
                                onBackToLobby = { currentScreen = "lobby" }
                            )
                            "wildbounty" -> WildBountyScreen(
                                onBackToLobby = { currentScreen = "lobby" }
                            )
                        }

                        if (showHistory) {
                            HistoryModal(onDismiss = { showHistory = false })
                        }
                        if (showSettings) {
                            SettingsModal(onDismiss = { showSettings = false })
                        }
                    }
                }
            }
        }
    }
}
