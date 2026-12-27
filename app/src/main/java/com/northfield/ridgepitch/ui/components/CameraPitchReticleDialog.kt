package com.northfield.ridgepitch.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.northfield.ridgepitch.R
import com.northfield.ridgepitch.domain.RoofTakeoffEngine
import com.northfield.ridgepitch.superpower.PitchSensorController
import com.northfield.ridgepitch.ui.theme.TabularMetricLarge
import com.northfield.ridgepitch.ui.theme.TabularMetricSmall
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun CameraPitchReticleDialog(
    initialRise: Double,
    onLockPitch: (Double) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val sensorController = remember(context) { PitchSensorController(context) }
    val sensorReading by sensorController.reading.collectAsState()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    var cameraFailed by remember { mutableStateOf(false) }
    var manualTrimRise by remember { mutableDoubleStateOf(initialRise) }
    var useSensorAuto by remember { mutableStateOf(true) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasCameraPermission = granted
    }

    DisposableEffect(sensorController) {
        sensorController.start()
        onDispose { sensorController.stop() }
    }

    val activeRise = if (useSensorAuto && sensorReading.hasHardwareSensor) {
        sensorReading.risePer12
    } else {
        manualTrimRise
    }
    val activeDegrees = RoofTakeoffEngine.pitchDegrees(activeRise)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true }
                .testTag("dialog_camera_reticle"),
            color = Color(0xFF0E1013),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (hasCameraPermission && !cameraFailed) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            val previewView = PreviewView(ctx)
                            val future = ProcessCameraProvider.getInstance(ctx)
                            future.addListener(
                                {
                                    runCatching {
                                        val provider: ProcessCameraProvider = future.get()
                                        val preview = Preview.Builder().build().also {
                                            it.surfaceProvider = previewView.surfaceProvider
                                        }
                                        provider.unbindAll()
                                        provider.bindToLifecycle(
                                            lifecycleOwner,
                                            CameraSelector.DEFAULT_BACK_CAMERA,
                                            preview,
                                        )
                                    }.onFailure {
                                        cameraFailed = true
                                    }
                                },
                                ContextCompat.getMainExecutor(ctx),
                            )
                            previewView
                        },
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF141518))
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = stringResource(R.string.camera_fallback_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color(0xFFF6F4F0),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.camera_fallback_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFB8BCC4),
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        if (!hasCameraPermission) {
                            FilledTonalButton(
                                onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                                modifier = Modifier.testTag("btn_grant_camera"),
                            ) {
                                Icon(Icons.Outlined.CameraAlt, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.action_enable_camera))
                            }
                        }
                    }
                }

                // Optical Pitch Reticle Overlay
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val radius = size.minDimension * 0.34f
                    val rad = Math.toRadians(activeDegrees)
                    val dx = (cos(rad) * radius).toFloat()
                    val dy = (sin(rad) * radius).toFloat()

                    // Horizon baseline
                    drawLine(
                        color = Color(0x88FFFFFF),
                        start = Offset(cx - radius * 1.1f, cy),
                        end = Offset(cx + radius * 1.1f, cy),
                        strokeWidth = 2.5f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)),
                    )
                    // Optical pitch slope reticle line
                    drawLine(
                        color = Color(0xFFEF7459),
                        start = Offset(cx - dx, cy + dy),
                        end = Offset(cx + dx, cy - dy),
                        strokeWidth = 5f,
                    )
                    drawCircle(
                        color = Color(0xFF52B788),
                        radius = 12f,
                        center = Offset(cx, cy),
                    )
                }

                // Top HUD bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 20.dp)
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = Color(0xCC141518),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                            Text(
                                text = stringResource(R.string.reticle_title),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFFB8BCC4),
                            )
                            val riseTxt = RoofTakeoffEngine.formatRise(activeRise)
                            val degTxt = RoofTakeoffEngine.formatOneDecimal(activeDegrees)
                            Text(
                                text = "$riseTxt/12  ($degTxt°)",
                                style = TabularMetricLarge,
                                color = Color(0xFFEF7459),
                                modifier = Modifier.testTag("text_reticle_pitch"),
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .background(Color(0xCC141518), RoundedCornerShape(24.dp))
                            .testTag("btn_close_reticle"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = Color.White,
                        )
                    }
                }

                // Bottom HUD calibration + lock
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(16.dp),
                    color = Color(0xE6141518),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (useSensorAuto && sensorReading.hasHardwareSensor) {
                                    stringResource(R.string.reticle_sensor_live)
                                } else {
                                    stringResource(R.string.reticle_manual_trim)
                                },
                                style = TabularMetricSmall,
                                color = Color(0xFF52B788),
                            )
                            FilledTonalButton(
                                onClick = { useSensorAuto = !useSensorAuto },
                                modifier = Modifier.testTag("btn_toggle_sensor_mode"),
                            ) {
                                Text(
                                    if (useSensorAuto) {
                                        stringResource(R.string.action_manual_trim)
                                    } else {
                                        stringResource(R.string.action_use_sensor)
                                    },
                                )
                            }
                        }

                        if (!useSensorAuto || !sensorReading.hasHardwareSensor) {
                            Slider(
                                value = manualTrimRise.toFloat(),
                                onValueChange = { manualTrimRise = RoofTakeoffEngine.clampRise(it.toDouble()) },
                                valueRange = 2f..18f,
                                modifier = Modifier.testTag("slider_reticle_trim"),
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = { onLockPitch(activeRise) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("btn_lock_sighted_pitch"),
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.action_lock_pitch,
                                    RoofTakeoffEngine.formatRise(activeRise),
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}
