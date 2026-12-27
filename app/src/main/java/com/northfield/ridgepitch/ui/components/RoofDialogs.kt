package com.northfield.ridgepitch.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.ridgepitch.R
import com.northfield.ridgepitch.domain.AiRoofSpecSuggestion
import com.northfield.ridgepitch.domain.FacetType
import com.northfield.ridgepitch.domain.RegionalRates
import com.northfield.ridgepitch.domain.RoofFacet
import com.northfield.ridgepitch.domain.RoofTakeoffEngine
import com.northfield.ridgepitch.ui.theme.TabularMetricSmall
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
fun FacetEditorSheet(
    existingFacet: RoofFacet?,
    onSave: (RoofFacet) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable(existingFacet) {
        mutableStateOf(existingFacet?.name ?: "Garage Wing")
    }
    var facetType by rememberSaveable(existingFacet) {
        mutableStateOf(existingFacet?.facetType ?: FacetType.GABLE)
    }
    var lengthText by rememberSaveable(existingFacet) {
        mutableStateOf((existingFacet?.horizontalLengthFt ?: 24.0).toInt().toString())
    }
    var widthText by rememberSaveable(existingFacet) {
        mutableStateOf((existingFacet?.horizontalWidthFt ?: 22.0).toInt().toString())
    }
    var riseText by rememberSaveable(existingFacet) {
        mutableStateOf((existingFacet?.risePer12 ?: 6.0).let { RoofTakeoffEngine.formatRise(it) })
    }
    var valleyText by rememberSaveable(existingFacet) {
        mutableStateOf((existingFacet?.valleyLengthFt ?: 0.0).toInt().toString())
    }
    var hipText by rememberSaveable(existingFacet) {
        mutableStateOf((existingFacet?.hipLengthFt ?: 0.0).toInt().toString())
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .testTag("sheet_facet_editor"),
        ) {
            Text(
                text = if (existingFacet == null) {
                    stringResource(R.string.title_add_facet)
                } else {
                    stringResource(R.string.title_edit_facet)
                },
                style = MaterialTheme.typography.headlineMedium,
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.field_facet_name)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_facet_name"),
            )
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.field_facet_type),
                style = MaterialTheme.typography.labelLarge,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FacetType.entries.forEach { type ->
                    FilterChip(
                        selected = facetType == type,
                        onClick = { facetType = type },
                        label = { Text(type.name) },
                        modifier = Modifier.testTag("chip_facet_type_${type.name}"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = lengthText,
                    onValueChange = { lengthText = it },
                    label = { Text(stringResource(R.string.field_length_ft)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_facet_length"),
                )
                OutlinedTextField(
                    value = widthText,
                    onValueChange = { widthText = it },
                    label = { Text(stringResource(R.string.field_width_ft)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_facet_width"),
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = riseText,
                    onValueChange = { riseText = it },
                    label = { Text(stringResource(R.string.field_pitch_rise)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_facet_rise"),
                )
                OutlinedTextField(
                    value = valleyText,
                    onValueChange = { valleyText = it },
                    label = { Text(stringResource(R.string.field_valley_ft)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_facet_valley"),
                )
                OutlinedTextField(
                    value = hipText,
                    onValueChange = { hipText = it },
                    label = { Text(stringResource(R.string.field_hip_ft)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_facet_hip"),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("btn_cancel_facet"),
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        val len = (lengthText.toDoubleOrNull() ?: 24.0).coerceIn(4.0, 400.0)
                        val wid = (widthText.toDoubleOrNull() ?: 20.0).coerceIn(4.0, 400.0)
                        val rise = RoofTakeoffEngine.clampRise(riseText.toDoubleOrNull() ?: 6.0)
                        val valFt = (valleyText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 400.0)
                        val hipFt = (hipText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 400.0)
                        val eaveFt = when (facetType) {
                            FacetType.HIP -> (len + wid) * 2.0
                            FacetType.SHED -> len
                            else -> len * 2.0
                        }
                        val ridgeFt = if (facetType == FacetType.HIP) {
                            (len - wid).coerceAtLeast(6.0)
                        } else if (facetType == FacetType.SHED) {
                            0.0
                        } else {
                            len
                        }
                        val computedRake = if (facetType == FacetType.HIP) {
                            0.0
                        } else {
                            wid * RoofTakeoffEngine.pitchMultiplier(rise) * 2.0
                        }
                        onSave(
                            RoofFacet(
                                id = existingFacet?.id ?: UUID.randomUUID().toString(),
                                name = name.ifBlank { "Roof Facet" },
                                facetType = facetType,
                                horizontalLengthFt = len,
                                horizontalWidthFt = wid,
                                risePer12 = rise,
                                upperRisePer12 = existingFacet?.upperRisePer12 ?: 4.0,
                                eaveLengthFt = eaveFt,
                                rakeLengthFt = computedRake,
                                ridgeLengthFt = ridgeFt,
                                hipLengthFt = hipFt,
                                valleyLengthFt = valFt,
                            ),
                        )
                    },
                    modifier = Modifier.testTag("btn_save_facet"),
                ) {
                    Text(stringResource(R.string.action_save))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun AiRoofParserSheet(
    isLoading: Boolean,
    suggestion: AiRoofSpecSuggestion?,
    onAnalyzeUri: (android.net.Uri) -> Unit,
    onRunPreviewSample: () -> Unit,
    onApplySuggestion: (AiRoofSpecSuggestion) -> Unit,
    onDismiss: () -> Unit,
) {
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onAnalyzeUri(uri)
        }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .testTag("sheet_ai_parser"),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.ai_parser_title),
                    style = MaterialTheme.typography.headlineMedium,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.ai_parser_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_pick_roof_photo"),
                ) {
                    Icon(Icons.Outlined.PhotoLibrary, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_pick_photo))
                }

                OutlinedButton(
                    onClick = onRunPreviewSample,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_ai_sample_analyze"),
                ) {
                    Text(stringResource(R.string.action_ai_sample))
                }
            }

            if (isLoading) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(stringResource(R.string.ai_analyzing))
                }
            }

            suggestion?.let { item ->
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = item.complexityLabel,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val pitchLabel = RoofTakeoffEngine.formatRise(item.suggestedPitchRise)
                        Text(
                            text = "${item.shingleManufacturer} • $pitchLabel/12 • ${item.suggestedWastePct}% waste",
                            style = TabularMetricSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = item.notes,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { onApplySuggestion(item) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("btn_apply_ai_spec"),
                        ) {
                            Text(stringResource(R.string.action_apply_ai_spec))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.End)
                    .testTag("btn_close_ai_sheet"),
            ) {
                Text(stringResource(R.string.action_close))
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun RegionalRatesDialog(
    rates: RegionalRates,
    onSave: (RegionalRates) -> Unit,
    onDismiss: () -> Unit,
) {
    var betterMat by rememberSaveable(rates) { mutableStateOf(rates.betterMaterialPerSq.toInt().toString()) }
    var laborSq by rememberSaveable(rates) { mutableStateOf(rates.baseLaborPerSq.toInt().toString()) }
    var tearOffSq by rememberSaveable(rates) { mutableStateOf(rates.tearOffPerSq.toInt().toString()) }
    var layers by rememberSaveable(rates) { mutableStateOf(rates.tearOffLayers.toString()) }
    var marginPct by rememberSaveable(rates) { mutableStateOf(rates.overheadAndMarginPct.toInt().toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.title_regional_rates),
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { testTagsAsResourceId = true }
                    .verticalScroll(rememberScrollState())
                    .testTag("dialog_regional_rates"),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = betterMat,
                    onValueChange = { betterMat = it },
                    label = { Text(stringResource(R.string.field_material_sq_rate)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.testTag("input_rate_material"),
                )
                OutlinedTextField(
                    value = laborSq,
                    onValueChange = { laborSq = it },
                    label = { Text(stringResource(R.string.field_labor_sq_rate)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.testTag("input_rate_labor"),
                )
                OutlinedTextField(
                    value = tearOffSq,
                    onValueChange = { tearOffSq = it },
                    label = { Text(stringResource(R.string.field_tearoff_sq_rate)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.testTag("input_rate_tearoff"),
                )
                OutlinedTextField(
                    value = layers,
                    onValueChange = { layers = it },
                    label = { Text(stringResource(R.string.field_tearoff_layers)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.testTag("input_rate_layers"),
                )
                OutlinedTextField(
                    value = marginPct,
                    onValueChange = { marginPct = it },
                    label = { Text(stringResource(R.string.field_margin_pct)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.testTag("input_rate_margin"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val mat = (betterMat.toDoubleOrNull() ?: rates.betterMaterialPerSq).coerceIn(40.0, 1200.0)
                    val lab = (laborSq.toDoubleOrNull() ?: rates.baseLaborPerSq).coerceIn(50.0, 1200.0)
                    val tear = (tearOffSq.toDoubleOrNull() ?: rates.tearOffPerSq).coerceIn(0.0, 500.0)
                    val lay = (layers.toIntOrNull() ?: rates.tearOffLayers).coerceIn(0, 3)
                    val marg = (marginPct.toDoubleOrNull() ?: rates.overheadAndMarginPct).coerceIn(5.0, 60.0)
                    onSave(
                        rates.copy(
                            goodMaterialPerSq = (mat * 0.78),
                            betterMaterialPerSq = mat,
                            bestMaterialPerSq = (mat * 1.44),
                            baseLaborPerSq = lab,
                            tearOffPerSq = tear,
                            tearOffLayers = lay,
                            overheadAndMarginPct = marg,
                        ),
                    )
                },
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("btn_save_rates"),
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .testTag("btn_cancel_rates"),
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
