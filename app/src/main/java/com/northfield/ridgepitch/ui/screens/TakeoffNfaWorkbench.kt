package com.northfield.ridgepitch.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.TableView
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.ridgepitch.R
import com.northfield.ridgepitch.domain.RoofTakeoffEngine
import com.northfield.ridgepitch.domain.RoofTakeoffResult
import com.northfield.ridgepitch.domain.VentilationCodeRatio
import com.northfield.ridgepitch.domain.VentilationInput
import com.northfield.ridgepitch.domain.VentilationStatus
import com.northfield.ridgepitch.ui.theme.TabularMetricLarge
import com.northfield.ridgepitch.ui.theme.TabularMetricMedium
import com.northfield.ridgepitch.ui.theme.TabularMetricSmall
import kotlin.math.roundToInt

@Composable
fun TakeoffNfaWorkbench(
    takeoff: RoofTakeoffResult,
    ventilationInput: VentilationInput,
    onVentilationChanged: (VentilationInput) -> Unit,
    onShareOrderText: () -> Unit,
    onExportCsv: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Primary Takeoff Hero KPI Grid
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val netSqText = RoofTakeoffEngine.formatTwoDecimals(takeoff.netSquares)
                MetricHeroCard(
                    label = stringResource(R.string.kpi_gross_squares),
                    value = RoofTakeoffEngine.formatTwoDecimals(takeoff.grossSquares),
                    sub = stringResource(R.string.kpi_net_sq, netSqText),
                    tag = "text_gross_squares",
                    modifier = Modifier.weight(1f),
                )
                MetricHeroCard(
                    label = stringResource(R.string.kpi_field_bundles),
                    value = takeoff.fieldBundles.toString(),
                    sub = stringResource(R.string.kpi_cap_bundles, takeoff.hipRidgeCapBundles),
                    tag = "text_field_bundles",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Complete Roofing Material Takeoff Bill of Materials
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = stringResource(R.string.section_material_bom),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TakeoffLineRow(
                        label = stringResource(R.string.bom_field_shingles),
                        value = stringResource(R.string.unit_bundles, takeoff.fieldBundles),
                        tag = "row_field_bundles",
                    )
                    TakeoffLineRow(
                        label = stringResource(R.string.bom_hip_ridge_cap),
                        value = stringResource(R.string.unit_bundles, takeoff.hipRidgeCapBundles),
                        tag = "text_cap_bundles",
                    )
                    TakeoffLineRow(
                        label = stringResource(R.string.bom_starter_strip),
                        value = stringResource(R.string.unit_bundles, takeoff.starterStripBundles),
                        tag = "text_starter_bundles",
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                    TakeoffLineRow(
                        label = stringResource(R.string.bom_ice_water),
                        value = stringResource(R.string.unit_rolls, takeoff.iceAndWaterRolls),
                        tag = "text_ice_water_rolls",
                    )
                    TakeoffLineRow(
                        label = stringResource(R.string.bom_synthetic_underlayment),
                        value = stringResource(R.string.unit_rolls, takeoff.syntheticUnderlaymentRolls),
                        tag = "text_synthetic_rolls",
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                    TakeoffLineRow(
                        label = stringResource(R.string.bom_drip_edge),
                        value = stringResource(R.string.unit_sticks, takeoff.dripEdgeSticks10Ft),
                        tag = "text_drip_edge",
                    )
                    TakeoffLineRow(
                        label = stringResource(R.string.bom_valley_flashing),
                        value = stringResource(R.string.unit_sticks, takeoff.wValleyFlashingSticks10Ft),
                        tag = "text_valley_flashing",
                    )
                    TakeoffLineRow(
                        label = stringResource(R.string.bom_coil_nails),
                        value = stringResource(R.string.unit_boxes, takeoff.coilNailBoxes),
                        tag = "text_coil_nails",
                    )
                }
            }
        }

        // IRC 1:150 / 1:300 NFA Ventilation Balance Card
        item {
            val vent = takeoff.ventilation
            val exhaustRatio = if (vent.requiredExhaustNfaSqIn > 0) {
                (vent.providedExhaustNfaSqIn / vent.requiredExhaustNfaSqIn).toFloat().coerceIn(0f, 1.5f)
            } else {
                1f
            }
            val intakeRatio = if (vent.requiredIntakeNfaSqIn > 0) {
                (vent.providedIntakeNfaSqIn / vent.requiredIntakeNfaSqIn).toFloat().coerceIn(0f, 1.5f)
            } else {
                1f
            }
            val statusText = when (vent.status) {
                VentilationStatus.BALANCED -> stringResource(R.string.vent_status_balanced)
                VentilationStatus.EXHAUST_DEFICIT -> stringResource(R.string.vent_status_exhaust_deficit)
                VentilationStatus.INTAKE_DEFICIT -> stringResource(R.string.vent_status_intake_deficit)
                VentilationStatus.BOTH_DEFICIT -> stringResource(R.string.vent_status_both_deficit)
            }
            val statusContainerColor = if (vent.status == VentilationStatus.BALANCED) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.primaryContainer
            }
            val statusContentColor = if (vent.status == VentilationStatus.BALANCED) {
                MaterialTheme.colorScheme.onSecondaryContainer
            } else {
                MaterialTheme.colorScheme.onPrimaryContainer
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.section_irc_ventilation),
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = statusContainerColor,
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = statusText,
                                style = TabularMetricSmall,
                                color = statusContentColor,
                                modifier = Modifier
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .testTag("text_vent_status"),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = ventilationInput.codeRatio == VentilationCodeRatio.IRC_1_300,
                            onClick = {
                                onVentilationChanged(
                                    ventilationInput.copy(codeRatio = VentilationCodeRatio.IRC_1_300),
                                )
                            },
                            label = { Text(stringResource(R.string.vent_ratio_300)) },
                            modifier = Modifier.testTag("chip_vent_1_300"),
                        )
                        FilterChip(
                            selected = ventilationInput.codeRatio == VentilationCodeRatio.IRC_1_150,
                            onClick = {
                                onVentilationChanged(
                                    ventilationInput.copy(codeRatio = VentilationCodeRatio.IRC_1_150),
                                )
                            },
                            label = { Text(stringResource(R.string.vent_ratio_150)) },
                            modifier = Modifier.testTag("chip_vent_1_150"),
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(
                            R.string.vent_exhaust_readout,
                            vent.providedExhaustNfaSqIn.roundToInt(),
                            vent.requiredExhaustNfaSqIn.roundToInt(),
                        ),
                        style = TabularMetricSmall,
                    )
                    LinearProgressIndicator(
                        progress = { exhaustRatio.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .height(8.dp),
                        color = MaterialTheme.colorScheme.primary,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(
                                R.string.label_ridge_vent_ft,
                                ventilationInput.ridgeVentLengthFt.roundToInt(),
                            ),
                            style = TabularMetricMedium,
                        )
                        Row {
                            IconButton(
                                onClick = {
                                    val nextRidge = (ventilationInput.ridgeVentLengthFt - 4.0).coerceAtLeast(0.0)
                                    onVentilationChanged(
                                        ventilationInput.copy(ridgeVentLengthFt = nextRidge),
                                    )
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("btn_ridge_vent_minus"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Remove,
                                    contentDescription = stringResource(R.string.cd_decrease_ridge),
                                )
                            }
                            IconButton(
                                onClick = {
                                    val nextRidge = (ventilationInput.ridgeVentLengthFt + 4.0).coerceAtMost(300.0)
                                    onVentilationChanged(
                                        ventilationInput.copy(ridgeVentLengthFt = nextRidge),
                                    )
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("btn_ridge_vent_plus"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Add,
                                    contentDescription = stringResource(R.string.cd_increase_ridge),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(
                            R.string.vent_intake_readout,
                            vent.providedIntakeNfaSqIn.roundToInt(),
                            vent.requiredIntakeNfaSqIn.roundToInt(),
                        ),
                        style = TabularMetricSmall,
                    )
                    LinearProgressIndicator(
                        progress = { intakeRatio.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .height(8.dp),
                        color = MaterialTheme.colorScheme.secondary,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(
                                R.string.label_soffit_vent_ft,
                                ventilationInput.soffitVentLengthFt.roundToInt(),
                            ),
                            style = TabularMetricMedium,
                        )
                        Row {
                            IconButton(
                                onClick = {
                                    val nextSoffit = (ventilationInput.soffitVentLengthFt - 8.0).coerceAtLeast(0.0)
                                    onVentilationChanged(
                                        ventilationInput.copy(soffitVentLengthFt = nextSoffit),
                                    )
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("btn_soffit_minus"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Remove,
                                    contentDescription = stringResource(R.string.cd_decrease_soffit),
                                )
                            }
                            IconButton(
                                onClick = {
                                    val nextSoffit = (ventilationInput.soffitVentLengthFt + 8.0).coerceAtMost(400.0)
                                    onVentilationChanged(
                                        ventilationInput.copy(soffitVentLengthFt = nextSoffit),
                                    )
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("btn_soffit_plus"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Add,
                                    contentDescription = stringResource(R.string.cd_increase_soffit),
                                )
                            }
                        }
                    }

                    Text(
                        text = stringResource(
                            R.string.vent_recommended_ridge,
                            vent.recommendedRidgeVentFt.roundToInt(),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Distributor Counter Order Export (Free)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onShareOrderText,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("btn_export_text"),
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_share_order))
                }
                OutlinedButton(
                    onClick = onExportCsv,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("btn_export_csv"),
                ) {
                    Icon(Icons.Outlined.TableView, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_export_csv))
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun MetricHeroCard(
    label: String,
    value: String,
    sub: String,
    tag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = TabularMetricLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag(tag),
            )
            Text(
                text = sub,
                style = TabularMetricSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TakeoffLineRow(
    label: String,
    value: String,
    tag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = TabularMetricMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.testTag(tag),
        )
    }
}
