package com.northfield.ridgepitch.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.ridgepitch.R
import com.northfield.ridgepitch.domain.RoofFacet
import com.northfield.ridgepitch.domain.RoofTakeoffEngine
import com.northfield.ridgepitch.domain.RoofTakeoffResult
import com.northfield.ridgepitch.domain.ShingleSpec
import com.northfield.ridgepitch.domain.ShingleType
import com.northfield.ridgepitch.ui.components.PitchProtractorCanvasCard
import com.northfield.ridgepitch.ui.theme.TabularMetricMedium
import com.northfield.ridgepitch.ui.theme.TabularMetricSmall
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PitchFacetsWorkbench(
    facets: List<RoofFacet>,
    selectedFacetId: String?,
    shingleSpec: ShingleSpec,
    wasteOverridePct: Int?,
    doubleIceEaves: Boolean,
    takeoff: RoofTakeoffResult,
    isPro: Boolean,
    onSelectFacet: (String) -> Unit,
    onUpdateSelectedPitch: (Double) -> Unit,
    onApplyPreset: (String) -> Unit,
    onSelectShingleType: (ShingleType) -> Unit,
    onWasteOverrideChanged: (Int?) -> Unit,
    onDoubleIceChanged: (Boolean) -> Unit,
    onOpenCameraReticle: () -> Unit,
    onOpenAddFacet: () -> Unit,
    onOpenEditFacet: (RoofFacet) -> Unit,
    onDeleteFacet: (String) -> Unit,
    onOpenAiParser: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeFacet = facets.firstOrNull { it.id == selectedFacetId } ?: facets.firstOrNull()
    val activeRise = activeFacet?.risePer12 ?: takeoff.primaryPitchRise

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            PitchProtractorCanvasCard(
                risePer12 = activeRise,
                facetType = activeFacet?.facetType ?: com.northfield.ridgepitch.domain.FacetType.GABLE,
                onRiseChanged = onUpdateSelectedPitch,
                onOpenCameraReticle = onOpenCameraReticle,
            )
        }

        // Quick Roof Archetype Presets
        item {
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
                            text = stringResource(R.string.section_roof_presets),
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        FilledTonalButton(
                            onClick = onOpenAiParser,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_ai_spec_parser"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPro) {
                                    stringResource(R.string.action_ai_parse)
                                } else {
                                    stringResource(R.string.action_ai_parse_pro)
                                },
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        val presets = listOf(
                            "gable_standard" to R.string.preset_gable,
                            "hip_estate" to R.string.preset_hip,
                            "valley_intersection" to R.string.preset_valley,
                            "gambrel_barn" to R.string.preset_gambrel,
                        )
                        presets.forEach { (id, labelRes) ->
                            OutlinedButton(
                                onClick = { onApplyPreset(id) },
                                modifier = Modifier.testTag("preset_$id"),
                            ) {
                                Text(stringResource(labelRes))
                            }
                        }
                    }
                }
            }
        }

        // Shingle Spec & Waste Controls
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = stringResource(R.string.section_shingle_spec),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ShingleType.entries.forEach { type ->
                            val labelRes = when (type) {
                                ShingleType.ARCHITECTURAL_LAMINATE -> R.string.shingle_architectural
                                ShingleType.THREE_TAB -> R.string.shingle_three_tab
                                ShingleType.HEAVYWEIGHT_DESIGNER -> R.string.shingle_designer
                            }
                            FilterChip(
                                selected = shingleSpec.shingleType == type,
                                onClick = { onSelectShingleType(type) },
                                label = { Text(stringResource(labelRes)) },
                                modifier = Modifier.testTag("chip_shingle_${type.name}"),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.label_waste_factor, takeoff.wastePercent),
                            style = TabularMetricMedium,
                        )
                        if (wasteOverridePct != null) {
                            OutlinedButton(
                                onClick = { onWasteOverrideChanged(null) },
                                modifier = Modifier.testTag("btn_reset_waste"),
                            ) {
                                Text(stringResource(R.string.action_auto_waste))
                            }
                        }
                    }
                    Slider(
                        value = takeoff.wastePercent.toFloat(),
                        onValueChange = { onWasteOverrideChanged(it.roundToInt()) },
                        valueRange = 5f..25f,
                        modifier = Modifier.testTag("slider_waste_pct"),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.label_double_ice_eave),
                                style = MaterialTheme.typography.bodyLarge,
                            )
                            Text(
                                text = stringResource(R.string.sub_double_ice_eave),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = doubleIceEaves,
                            onCheckedChange = onDoubleIceChanged,
                            modifier = Modifier.testTag("switch_double_ice"),
                        )
                    }
                }
            }
        }

        // Facet List Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.section_roof_facets, facets.size),
                    style = MaterialTheme.typography.titleLarge,
                )
                Button(
                    onClick = onOpenAddFacet,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("btn_add_facet"),
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.action_add_facet))
                }
            }
        }

        if (facets.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = stringResource(R.string.empty_facets_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.empty_facets_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = { onApplyPreset("gable_standard") }) {
                            Text(stringResource(R.string.preset_gable))
                        }
                    }
                }
            }
        } else {
            itemsIndexed(facets, key = { _, item -> item.id }) { index, facet ->
                val metrics = takeoff.facetMetrics.firstOrNull { it.facetId == facet.id }
                val isSelected = facet.id == activeFacet?.id
                Surface(
                    onClick = { onSelectFacet(facet.id) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_facet_$index"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${facet.name} (${facet.facetType.name})",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            val lenFt = facet.horizontalLengthFt.roundToInt()
                            val widFt = facet.horizontalWidthFt.roundToInt()
                            val dims = "${lenFt}x$widFt"
                            val riseTxt = RoofTakeoffEngine.formatRise(facet.risePer12)
                            val areaTxt = metrics?.slopedAreaSqFt?.roundToInt() ?: 0
                            Text(
                                text = "$dims ft • $riseTxt/12 • $areaTxt sq ft",
                                style = TabularMetricSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Row {
                            IconButton(
                                onClick = { onOpenEditFacet(facet) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("btn_edit_facet_$index"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = stringResource(R.string.cd_edit_facet),
                                )
                            }
                            IconButton(
                                onClick = { onDeleteFacet(facet.id) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("btn_delete_facet_$index"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = stringResource(R.string.cd_delete_facet),
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
    }
}
