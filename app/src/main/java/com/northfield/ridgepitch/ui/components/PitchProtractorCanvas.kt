package com.northfield.ridgepitch.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.northfield.ridgepitch.R
import com.northfield.ridgepitch.domain.FacetType
import com.northfield.ridgepitch.domain.RoofTakeoffEngine
import com.northfield.ridgepitch.ui.theme.TabularMetricLarge
import com.northfield.ridgepitch.ui.theme.TabularMetricMedium
import com.northfield.ridgepitch.ui.theme.TabularMetricSmall
import kotlin.math.cos
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PitchProtractorCanvasCard(
    risePer12: Double,
    facetType: FacetType,
    onRiseChanged: (Double) -> Unit,
    onOpenCameraReticle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val animatedRise by animateFloatAsState(
        targetValue = risePer12.toFloat(),
        animationSpec = spring(stiffness = 500f, dampingRatio = 0.85f),
        label = "pitch_rise_anim",
    )
    val multiplier = RoofTakeoffEngine.pitchMultiplier(risePer12)
    val slopeDeg = RoofTakeoffEngine.pitchDegrees(risePer12)

    val copperColor = MaterialTheme.colorScheme.primary
    val pineColor = MaterialTheme.colorScheme.secondary
    val slateBlueColor = MaterialTheme.colorScheme.tertiary
    val inkColor = MaterialTheme.colorScheme.onSurface
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
    val canvasA11y = stringResource(
        R.string.cd_pitch_protractor_canvas,
        RoofTakeoffEngine.formatRise(risePer12),
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 2.dp,
        shadowElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.label_pitch_protractor),
                        style = MaterialTheme.typography.titleLarge,
                        color = inkColor,
                    )
                    val riseLabel = RoofTakeoffEngine.formatRise(risePer12)
                    val degLabel = RoofTakeoffEngine.formatOneDecimal(slopeDeg)
                    Text(
                        text = "$riseLabel/12  •  $degLabel°",
                        style = TabularMetricLarge,
                        color = copperColor,
                        modifier = Modifier.testTag("text_active_pitch_readout"),
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Text(
                            text = "x${RoofTakeoffEngine.formatThreeDecimals(multiplier)}",
                            style = TabularMetricMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("text_pitch_multiplier"),
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    FilledTonalButton(
                        onClick = onOpenCameraReticle,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_open_camera_reticle"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CameraAlt,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_sight_pitch),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp)
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(14.dp),
                    )
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(14.dp),
                    )
                    .pointerInput(risePer12) {
                        detectTapGestures { offset ->
                            val frac = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                            val raw = RoofTakeoffEngine.MIN_RISE_PER_12 +
                                frac * (RoofTakeoffEngine.MAX_RISE_PER_12 - RoofTakeoffEngine.MIN_RISE_PER_12)
                            val snapped = (raw * 2.0).roundToInt() / 2.0
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onRiseChanged(RoofTakeoffEngine.clampRise(snapped))
                        }
                    }
                    .pointerInput(Unit) {
                        var lastSnapped = -1.0
                        detectDragGestures { change, _ ->
                            change.consume()
                            val frac = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                            val raw = RoofTakeoffEngine.MIN_RISE_PER_12 +
                                frac * (RoofTakeoffEngine.MAX_RISE_PER_12 - RoofTakeoffEngine.MIN_RISE_PER_12)
                            val snapped = RoofTakeoffEngine.clampRise((raw * 2.0).roundToInt() / 2.0)
                            if (snapped != lastSnapped) {
                                lastSnapped = snapped
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onRiseChanged(snapped)
                            }
                        }
                    }
                    .testTag("canvas_pitch_protractor"),
            ) {
                Canvas(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(12.dp)
                        .semantics { contentDescription = canvasA11y },
                ) {
                    val w = size.width
                    val h = size.height
                    val leftPaneW = w * 0.62f
                    val baseY = h * 0.84f
                    val leftX = 12f
                    val runPx = (leftPaneW - 36f).coerceAtLeast(80f)
                    val risePx = (runPx * (animatedRise / 12f)).coerceAtMost(h * 0.72f)
                    val peakX = leftX + runPx * 0.5f
                    val peakY = baseY - risePx
                    val rightX = leftX + runPx

                    // Blueprint grid lines
                    val step = 28f
                    var gx = 0f
                    while (gx <= w) {
                        drawLine(
                            color = gridColor,
                            start = Offset(gx, 0f),
                            end = Offset(gx, h),
                            strokeWidth = 1f,
                        )
                        gx += step
                    }
                    var gy = 0f
                    while (gy <= h) {
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, gy),
                            end = Offset(w, gy),
                            strokeWidth = 1f,
                        )
                        gy += step
                    }

                    // Protractor arc from left eave
                    val arcRadius = runPx * 0.34f
                    val angleDeg = RoofTakeoffEngine.pitchDegrees(animatedRise.toDouble()).toFloat()
                    drawArc(
                        color = pineColor.copy(alpha = 0.22f),
                        startAngle = -angleDeg,
                        sweepAngle = angleDeg,
                        useCenter = true,
                        topLeft = Offset(leftX - arcRadius, baseY - arcRadius),
                        size = Size(arcRadius * 2f, arcRadius * 2f),
                    )
                    drawArc(
                        color = pineColor,
                        startAngle = -angleDeg,
                        sweepAngle = angleDeg,
                        useCenter = false,
                        topLeft = Offset(leftX - arcRadius, baseY - arcRadius),
                        size = Size(arcRadius * 2f, arcRadius * 2f),
                        style = Stroke(width = 3.5f, cap = StrokeCap.Round),
                    )

                    // Roof cross-section triangle
                    val roofPath = Path().apply {
                        moveTo(leftX, baseY)
                        if (facetType == FacetType.SHED) {
                            lineTo(rightX, peakY)
                            lineTo(rightX, baseY)
                        } else if (facetType == FacetType.GAMBREL) {
                            val kneeLeftX = leftX + runPx * 0.22f
                            val kneeRightX = rightX - runPx * 0.22f
                            val kneeY = baseY - risePx * 0.68f
                            lineTo(kneeLeftX, kneeY)
                            lineTo(peakX, peakY)
                            lineTo(kneeRightX, kneeY)
                            lineTo(rightX, baseY)
                        } else {
                            lineTo(peakX, peakY)
                            lineTo(rightX, baseY)
                        }
                        close()
                    }
                    drawPath(
                        path = roofPath,
                        color = copperColor.copy(alpha = 0.14f),
                    )
                    drawPath(
                        path = roofPath,
                        color = copperColor,
                        style = Stroke(width = 5f, join = StrokeJoin.Round, cap = StrokeCap.Round),
                    )

                    // Plumb rise guide line
                    if (facetType != FacetType.SHED) {
                        drawLine(
                            color = pineColor,
                            start = Offset(peakX, peakY),
                            end = Offset(peakX, baseY),
                            strokeWidth = 2.5f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
                        )
                    }

                    // Drag handle knob on slope
                    val knobCenter = if (facetType == FacetType.SHED) {
                        Offset(rightX, peakY)
                    } else {
                        Offset(peakX, peakY)
                    }
                    drawCircle(color = Color.White, radius = 11f, center = knobCenter)
                    drawCircle(color = copperColor, radius = 8f, center = knobCenter)

                    // Right-side Facet Plan Polygon schematic
                    val planLeft = w * 0.68f
                    val planRight = w - 10f
                    val planTop = h * 0.20f
                    val planBottom = h * 0.80f
                    val planMidY = (planTop + planBottom) / 2f
                    val inset = (planRight - planLeft) * 0.22f

                    drawRect(
                        color = slateBlueColor.copy(alpha = 0.12f),
                        topLeft = Offset(planLeft, planTop),
                        size = Size(planRight - planLeft, planBottom - planTop),
                    )
                    drawRect(
                        color = slateBlueColor,
                        topLeft = Offset(planLeft, planTop),
                        size = Size(planRight - planLeft, planBottom - planTop),
                        style = Stroke(width = 3f),
                    )
                    when (facetType) {
                        FacetType.HIP -> {
                            val leftHip = Offset(planLeft + inset, planMidY)
                            val rightHip = Offset(planRight - inset, planMidY)
                            drawLine(copperColor, Offset(planLeft, planTop), leftHip, 3f)
                            drawLine(copperColor, Offset(planLeft, planBottom), leftHip, 3f)
                            drawLine(copperColor, Offset(planRight, planTop), rightHip, 3f)
                            drawLine(copperColor, Offset(planRight, planBottom), rightHip, 3f)
                            drawLine(pineColor, leftHip, rightHip, 4f)
                        }
                        FacetType.VALLEY -> {
                            val cx = (planLeft + planRight) / 2f
                            drawLine(pineColor, Offset(planLeft, planMidY), Offset(planRight, planMidY), 3.5f)
                            drawLine(copperColor, Offset(cx, planTop), Offset(cx - inset * 0.7f, planMidY), 3f)
                            drawLine(copperColor, Offset(cx, planTop), Offset(cx + inset * 0.7f, planMidY), 3f)
                        }
                        FacetType.SHED -> {
                            val angleRad = Math.toRadians(angleDeg.toDouble())
                            val tickX = planLeft + (planRight - planLeft) * 0.5f
                            val arrowEndY = planBottom - 10f
                            val offsetX = (cos(angleRad) * 6.0).toFloat()
                            drawLine(
                                pineColor,
                                Offset(tickX, planTop + 10f),
                                Offset(tickX + offsetX, arrowEndY),
                                3f,
                            )
                        }
                        else -> {
                            drawLine(pineColor, Offset(planLeft, planMidY), Offset(planRight, planMidY), 4f)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onRiseChanged(RoofTakeoffEngine.clampRise(risePer12 - 0.5))
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_pitch_minus"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Remove,
                        contentDescription = stringResource(R.string.cd_decrease_pitch),
                    )
                }

                FlowRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.Center,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    listOf(4.0, 6.0, 8.0, 10.0, 12.0).forEach { quickPitch ->
                        val selected = kotlin.math.abs(risePer12 - quickPitch) < 0.25
                        FilterChip(
                            selected = selected,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onRiseChanged(quickPitch)
                            },
                            label = {
                                Text(
                                    text = "${quickPitch.toInt()}/12",
                                    style = TabularMetricSmall,
                                    maxLines = 1,
                                )
                            },
                            modifier = Modifier
                                .padding(horizontal = 2.dp)
                                .testTag("chip_pitch_${quickPitch.toInt()}"),
                        )
                    }
                }

                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onRiseChanged(RoofTakeoffEngine.clampRise(risePer12 + 0.5))
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_pitch_plus"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = stringResource(R.string.cd_increase_pitch),
                    )
                }
            }
        }
    }
}
