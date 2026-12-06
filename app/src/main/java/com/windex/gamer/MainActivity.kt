package com.windex.gamer

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.windex.gamer.controllers.ControllerManager
import com.windex.gamer.screens.HomeScreen
import com.windex.gamer.settings.SettingsRepository
import com.windex.gamer.settings.SettingsState
import com.windex.gamer.ui.GamerTheme

class MainActivity : ComponentActivity() {

    private lateinit var controllers: ControllerManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        controllers = ControllerManager(this)

        setContent {
            val settingsRepository = remember { SettingsRepository(applicationContext) }
            val settings by settingsRepository.settings.collectAsState(initial = SettingsState())

            GamerTheme(animationsEnabled = settings.animations) {
                HomeScreen(
                    settingsRepository = settingsRepository,
                    settings = settings,
                    controllers = controllers
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        controllers.start()
    }

    override fun onStop() {
        controllers.stop()
        super.onStop()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        // Botão A confirma o item focado: reenvia como DPAD_CENTER para o sistema de foco do Compose.
        if (keyCode == KeyEvent.KEYCODE_BUTTON_A) {
            window.decorView.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_CENTER))
            window.decorView.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DPAD_CENTER))
            return true
        }

        val action = controllers.translate(keyCode)
        if (action != null) {
            if (event == null || event.repeatCount == 0) controllers.emit(action)
            return true
        }
        return super.onKeyDown(keyCode, event)
    }
}
