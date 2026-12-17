package com.poetmari.wave

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.poetmari.wave.data.AppThemeMode
import com.poetmari.wave.ui.WaveApp
import com.poetmari.wave.ui.WaveViewModel
import com.poetmari.wave.ui.theme.WaveTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: WaveViewModel = viewModel()
            val state by vm.state.collectAsState()
            WaveTheme(themeMode = AppThemeMode.fromId(state.settings.theme)) {
                WaveApp(vm = vm)
            }
        }
    }
}
