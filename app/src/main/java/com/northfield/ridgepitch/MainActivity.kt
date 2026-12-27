package com.northfield.ridgepitch

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.northfield.ridgepitch.ui.RidgePitchAppRoot
import com.northfield.ridgepitch.ui.RidgePitchViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: RidgePitchViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleLaunchAction(intent)
        setContent {
            RidgePitchAppRoot(viewModel = viewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleLaunchAction(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResumeLifecycle()
    }

    private fun handleLaunchAction(intent: Intent?) {
        when (intent?.action) {
            ACTION_SIGHT_PITCH -> viewModel.openCameraReticle(true)
            ACTION_NEW_GABLE -> viewModel.applyPreset("gable_standard")
        }
    }

    companion object {
        const val ACTION_SIGHT_PITCH = "com.northfield.ridgepitch.ACTION_SIGHT_PITCH"
        const val ACTION_NEW_GABLE = "com.northfield.ridgepitch.ACTION_NEW_GABLE"
    }
}
