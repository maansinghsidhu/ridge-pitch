package com.northfield.ridgepitch.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.ridgepitch.R
import com.northfield.ridgepitch.domain.ProposalComparison
import com.northfield.ridgepitch.domain.ProposalTierEstimate
import com.northfield.ridgepitch.domain.RegionalRates
import com.northfield.ridgepitch.domain.RoofTakeoffEngine
import com.northfield.ridgepitch.domain.RoofTakeoffResult
import com.northfield.ridgepitch.domain.SavedEstimateSnapshot
import com.northfield.ridgepitch.ui.theme.TabularMetricMedium
import com.northfield.ridgepitch.ui.theme.TabularMetricSmall
import kotlin.math.roundToInt

@Composable
fun JobsQuotesWorkbench(
    jobTitle: String,
    clientName: String,
    address: String,
    onJobTitleChanged: (String) -> Unit,
    onClientNameChanged: (String) -> Unit,
    onAddressChanged: (String) -> Unit,
    savedEstimates: List<SavedEstimateSnapshot>,
    takeoff: RoofTakeoffResult,
    rates: RegionalRates,
    comparison: ProposalComparison,
    isPro: Boolean,
    onSaveCurrentJob: () -> Unit,
    onLoadEstimate: (SavedEstimateSnapshot) -> Unit,
    onDeleteEstimate: (String) -> Unit,
    onOpenRatesEditor: () -> Unit,
    onExportPdfProposal: () -> Unit,
    onExportJsonBackup: () -> Unit,
    onImportJsonBackup: () -> Unit,
    onOpenPaywall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Active Job Metadata & Save Card
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.section_job_details),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    OutlinedTextField(
                        value = jobTitle,
                        onValueChange = onJobTitleChanged,
                        label = { Text(stringResource(R.string.field_job_title)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_job_title"),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = clientName,
                            onValueChange = onClientNameChanged,
                            label = { Text(stringResource(R.string.field_client_name)) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_client_name"),
                        )
                        OutlinedTextField(
                            value = address,
                            onValueChange = onAddressChanged,
                            label = { Text(stringResource(R.string.field_job_address)) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_job_address"),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = onSaveCurrentJob,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("btn_save_job"),
                        ) {
                            Icon(Icons.Outlined.Save, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.action_save_estimate))
                        }
                        FilledTonalButton(
                            onClick = { if (isPro) onOpenRatesEditor() else onOpenPaywall() },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("btn_edit_rates"),
                        ) {
                            Icon(Icons.Outlined.Tune, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPro) {
                                    stringResource(R.string.action_edit_rates)
                                } else {
                                    stringResource(R.string.action_rates_pro)
                                },
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // Good / Better / Best Shingle Tier Proposal + Margin Analytics
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.section_good_better_best),
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = if (comparison.steepSlopeApplied) {
                                stringResource(R.string.badge_steep_slope)
                            } else {
                                stringResource(R.string.badge_standard_slope)
                            },
                            style = TabularMetricSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }

                    TierSummaryCard(
                        title = stringResource(R.string.tier_good_label),
                        estimate = comparison.good,
                        highlighted = false,
                        tag = "card_tier_good",
                    )
                    TierSummaryCard(
                        title = stringResource(R.string.tier_better_label),
                        estimate = comparison.better,
                        highlighted = true,
                        tag = "card_tier_better",
                    )
                    TierSummaryCard(
                        title = stringResource(R.string.tier_best_label),
                        estimate = comparison.best,
                        highlighted = false,
                        tag = "card_tier_best",
                    )

                    // Pitch-vs-Cost Margin Analytics Bar Chart
                    Text(
                        text = stringResource(R.string.section_margin_analytics),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    MarginAnalyticsBarChart(
                        comparison = comparison,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(78.dp),
                    )

                    Button(
                        onClick = { if (isPro) onExportPdfProposal() else onOpenPaywall() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("btn_export_pdf"),
                    ) {
                        Icon(Icons.Outlined.PictureAsPdf, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPro) {
                                stringResource(R.string.action_export_pdf)
                            } else {
                                stringResource(R.string.action_export_pdf_pro)
                            },
                        )
                    }
                }
            }
        }

        // JSON Backup & Restore
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onExportJsonBackup,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("btn_export_json"),
                ) {
                    Icon(Icons.Outlined.Upload, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_export_json))
                }
                OutlinedButton(
                    onClick = onImportJsonBackup,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("btn_import_json"),
                ) {
                    Icon(Icons.Outlined.Download, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_import_json))
                }
            }
        }

        // Saved Inspections Header
        item {
            Text(
                text = stringResource(R.string.section_saved_inspections, savedEstimates.size),
                style = MaterialTheme.typography.titleLarge,
            )
        }

        if (savedEstimates.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.empty_saved_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = stringResource(R.string.empty_saved_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            itemsIndexed(savedEstimates, key = { _, est -> est.id }) { idx, est ->
                val estTakeoff = RoofTakeoffEngine.calculateTakeoff(
                    facets = est.facets,
                    shingleSpec = est.shingleSpec,
                    wastePercentOverride = est.wasteOverridePct,
                    doubleIceEaves = est.doubleIceEaves,
                    ventilationInput = est.ventilationInput,
                )
                Surface(
                    onClick = { onLoadEstimate(est) },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_saved_job_$idx"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Description,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = est.title,
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = "${RoofTakeoffEngine.formatTwoDecimals(estTakeoff.grossSquares)} sq • " +
                                        "${estTakeoff.fieldBundles} bdl • ${est.clientName}",
                                    style = TabularMetricSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        IconButton(
                            onClick = { onDeleteEstimate(est.id) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("btn_delete_job_$idx"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = stringResource(R.string.cd_delete_estimate),
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
    }
}

@Composable
private fun TierSummaryCard(
    title: String,
    estimate: ProposalTierEstimate,
    highlighted: Boolean,
    tag: String,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (highlighted) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        },
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(
                        R.string.tier_cost_breakdown,
                        estimate.materialCost.roundToInt(),
                        estimate.laborCost.roundToInt(),
                        estimate.tearOffAndDisposalCost.roundToInt(),
                    ),
                    style = TabularMetricSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$${estimate.clientTotalPrice.roundToInt()}",
                    style = TabularMetricMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = stringResource(R.string.tier_margin_label, estimate.marginPercent.roundToInt()),
                    style = TabularMetricSmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
    }
}

@Composable
private fun MarginAnalyticsBarChart(
    comparison: ProposalComparison,
    modifier: Modifier = Modifier,
) {
    val costColor = MaterialTheme.colorScheme.tertiary
    val profitColor = MaterialTheme.colorScheme.secondary
    val maxTotal = comparison.best.clientTotalPrice.coerceAtLeast(1.0).toFloat()
    val tiers = listOf(comparison.good, comparison.better, comparison.best)

    Canvas(modifier = modifier) {
        val rowHeight = size.height / 3f
        val barH = (rowHeight * 0.58f).coerceAtLeast(12f)
        tiers.forEachIndexed { idx, tier ->
            val top = idx * rowHeight + (rowHeight - barH) / 2f
            val costW = (tier.subtotalCost.toFloat() / maxTotal) * size.width
            val profitW = (tier.grossProfit.toFloat() / maxTotal) * size.width
            drawRect(
                color = costColor,
                topLeft = Offset(0f, top),
                size = Size(costW, barH),
            )
            drawRect(
                color = profitColor,
                topLeft = Offset(costW, top),
                size = Size(profitW, barH),
            )
        }
    }
}
