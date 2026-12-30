package com.nessuno6.snapswipe

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.nessuno6.snapswipe.ui.SnapSwipeScreen
import com.nessuno6.snapswipe.ui.SnapSwipeViewModel
import com.nessuno6.snapswipe.ui.oneui.OneUiTheme
import com.nessuno6.snapswipe.update.UpdateCheckWorker

class MainActivity : ComponentActivity() {
    private val viewModel: SnapSwipeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureHighRefreshRate()

        val openUpdate = intent?.getBooleanExtra(UpdateCheckWorker.EXTRA_OPEN_UPDATE, false) == true

        setContent {
            val state by viewModel.uiState.collectAsState()
            OneUiTheme(useM3Expressive = state.useM3Expressive) {
                SnapSwipeScreen(
                    viewModel = viewModel,
                    openUpdateOnStart = openUpdate,
                )
            }
        }
    }

    private fun configureHighRefreshRate() {
        val currentDisplay = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) display else null
        val bestMode = currentDisplay?.supportedModes?.maxByOrNull { it.refreshRate }
        if (bestMode != null) {
            window.attributes = window.attributes.apply {
                preferredDisplayModeId = bestMode.modeId
                preferredRefreshRate = bestMode.refreshRate
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            window.frameRateBoostOnTouchEnabled = true
        }
    }
}
