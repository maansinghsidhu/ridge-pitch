package com.northfield.ridgepitch.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Architecture
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.ridgepitch.BuildConfig
import com.northfield.ridgepitch.R
import com.northfield.ridgepitch.domain.RoofTakeoffEngine
import com.northfield.ridgepitch.ui.components.AiRoofParserSheet
import com.northfield.ridgepitch.ui.components.CameraPitchReticleDialog
import com.northfield.ridgepitch.ui.components.FacetEditorSheet
import com.northfield.ridgepitch.ui.components.PaywallSheet
import com.northfield.ridgepitch.ui.components.RegionalRatesDialog
import com.northfield.ridgepitch.ui.screens.JobsQuotesWorkbench
import com.northfield.ridgepitch.ui.screens.PitchFacetsWorkbench
import com.northfield.ridgepitch.ui.screens.SyncProWorkbench
import com.northfield.ridgepitch.ui.screens.TakeoffNfaWorkbench
import com.northfield.ridgepitch.ui.theme.RidgePitchTheme
import com.northfield.ridgepitch.ui.theme.TabularMetricSmall

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun RidgePitchAppRoot(
    viewModel: RidgePitchViewModel,
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val jsonImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            viewModel.importJsonBackup(uri)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is UiOneShotEvent.ShowMessage -> {
                    snackbarHostState.showSnackbar(event.text)
                }
                is UiOneShotEvent.ShareText -> {
                    val shareIntent = Intent.createChooser(
                        viewModel.exportManager.buildShareTextIntent(event.text, event.subject),
                        event.subject,
                    )
                    runCatching { context.startActivity(shareIntent) }
                }
                is UiOneShotEvent.ShareFile -> {
                    val shareIntent = Intent.createChooser(
                        viewModel.exportManager.buildShareFileIntent(
                            event.file,
                            event.mimeType,
                            event.subject,
                        ),
                        event.subject,
                    )
                    runCatching { context.startActivity(shareIntent) }
                }
            }
        }
    }

    val takeoff = state.takeoff

    RidgePitchTheme(useDynamicColor = state.settings.useDynamicColor) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true }
                .testTag("root_workbench"),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                HudTopInstrumentBar(
                    pitchLabel = "${RoofTakeoffEngine.formatRise(takeoff.primaryPitchRise)}/12",
                    squaresLabel = "${RoofTakeoffEngine.formatOneDecimal(takeoff.grossSquares)} sq",
                    isPro = state.isPro,
                    onOpenCamera = { viewModel.openCameraReticle(true) },
                    onOpenPaywall = { viewModel.openPaywall(true) },
                )
            },
            bottomBar = {
                NavigationBar(modifier = Modifier.navigationBarsPadding()) {
                    NavigationBarItem(
                        selected = state.activeMode == WorkbenchMode.FACETS,
                        onClick = { viewModel.setActiveMode(WorkbenchMode.FACETS) },
                        icon = { Icon(Icons.Outlined.Architecture, contentDescription = null) },
                        label = {
                            Text(
                                text = stringResource(R.string.nav_pitch_facets),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        modifier = Modifier.testTag("nav_tab_facets"),
                    )
                    NavigationBarItem(
                        selected = state.activeMode == WorkbenchMode.TAKEOFF,
                        onClick = { viewModel.setActiveMode(WorkbenchMode.TAKEOFF) },
                        icon = { Icon(Icons.Outlined.Inventory2, contentDescription = null) },
                        label = {
                            Text(
                                text = stringResource(R.string.nav_takeoff_nfa),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        modifier = Modifier.testTag("nav_tab_takeoff"),
                    )
                    NavigationBarItem(
                        selected = state.activeMode == WorkbenchMode.JOBS,
                        onClick = { viewModel.setActiveMode(WorkbenchMode.JOBS) },
                        icon = { Icon(Icons.Outlined.Description, contentDescription = null) },
                        label = {
                            Text(
                                text = stringResource(R.string.nav_jobs_quotes),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        modifier = Modifier.testTag("nav_tab_jobs"),
                    )
                    NavigationBarItem(
                        selected = state.activeMode == WorkbenchMode.SYNC,
                        onClick = { viewModel.setActiveMode(WorkbenchMode.SYNC) },
                        icon = { Icon(Icons.Outlined.CloudSync, contentDescription = null) },
                        label = {
                            Text(
                                text = stringResource(R.string.nav_sync_pro),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        modifier = Modifier.testTag("nav_tab_sync"),
                    )
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                when (state.activeMode) {
                    WorkbenchMode.FACETS -> PitchFacetsWorkbench(
                        facets = state.facets,
                        selectedFacetId = state.selectedFacetId,
                        shingleSpec = state.shingleSpec,
                        wasteOverridePct = state.wasteOverridePct,
                        doubleIceEaves = state.doubleIceEaves,
                        takeoff = takeoff,
                        isPro = state.isPro,
                        onSelectFacet = viewModel::selectFacet,
                        onUpdateSelectedPitch = viewModel::updateSelectedPitch,
                        onApplyPreset = viewModel::applyPreset,
                        onSelectShingleType = viewModel::selectShingleType,
                        onWasteOverrideChanged = viewModel::setWasteOverride,
                        onDoubleIceChanged = viewModel::setDoubleIceEaves,
                        onOpenCameraReticle = { viewModel.openCameraReticle(true) },
                        onOpenAddFacet = viewModel::openAddFacet,
                        onOpenEditFacet = viewModel::openEditFacet,
                        onDeleteFacet = viewModel::deleteFacet,
                        onOpenAiParser = viewModel::openAiParser,
                    )
                    WorkbenchMode.TAKEOFF -> TakeoffNfaWorkbench(
                        takeoff = takeoff,
                        ventilationInput = state.ventilationInput,
                        onVentilationChanged = viewModel::updateVentilation,
                        onShareOrderText = viewModel::shareDistributorText,
                        onExportCsv = viewModel::exportCsvOrder,
                    )
                    WorkbenchMode.JOBS -> JobsQuotesWorkbench(
                        jobTitle = state.jobTitle,
                        clientName = state.clientName,
                        address = state.address,
                        onJobTitleChanged = { viewModel.updateJobMeta(title = it) },
                        onClientNameChanged = { viewModel.updateJobMeta(client = it) },
                        onAddressChanged = { viewModel.updateJobMeta(address = it) },
                        savedEstimates = state.savedEstimates,
                        comparison = state.proposalComparison,
                        isPro = state.isPro,
                        onSaveCurrentJob = viewModel::saveCurrentEstimate,
                        onLoadEstimate = viewModel::loadEstimate,
                        onDeleteEstimate = viewModel::deleteEstimate,
                        onOpenRatesEditor = { viewModel.openRatesDialog(true) },
                        onExportPdfProposal = viewModel::exportPdfProposal,
                        onExportJsonBackup = viewModel::exportJsonBackup,
                        onImportJsonBackup = {
                            jsonImportLauncher.launch(arrayOf("application/json", "text/*"))
                        },
                        onOpenPaywall = { viewModel.openPaywall(true) },
                    )
                    WorkbenchMode.SYNC -> SyncProWorkbench(
                        isPro = state.isPro,
                        settings = state.settings,
                        cloudSyncState = state.cloudSyncState,
                        onOpenPaywall = { viewModel.openPaywall(true) },
                        onSignInGoogle = viewModel::signInGoogle,
                        onSignOutGoogle = viewModel::signOutGoogle,
                        onSyncCloudNow = viewModel::syncCloudNow,
                        onToggleDynamicColor = viewModel::toggleDynamicColor,
                        onDefaultVentRatioChanged = viewModel::setDefaultVentRatio,
                        onDoubleIceDefaultChanged = viewModel::setDoubleIceDefault,
                        onOpenPrivacyPolicy = {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.PRIVACY_POLICY_URL)),
                                )
                            }
                        },
                    )
                }
            }
        }

        if (state.showCameraReticle) {
            CameraPitchReticleDialog(
                initialRise = takeoff.primaryPitchRise,
                onLockPitch = { lockedRise ->
                    viewModel.updateSelectedPitch(lockedRise)
                    viewModel.openCameraReticle(false)
                },
                onDismiss = { viewModel.openCameraReticle(false) },
            )
        }

        if (state.showPaywall) {
            PaywallSheet(
                billingState = state.billingState,
                debugProPreview = state.debugProOverride ?: state.settings.debugProPreview,
                onToggleDebugPreview = viewModel::toggleDebugProPreview,
                onPurchaseSku = viewModel::purchaseSku,
                onRestorePurchases = viewModel::restorePurchases,
                onDismiss = { viewModel.openPaywall(false) },
            )
        }

        if (state.showFacetEditor) {
            FacetEditorSheet(
                existingFacet = state.editingFacet,
                onSave = viewModel::saveFacet,
                onDismiss = viewModel::dismissFacetEditor,
            )
        }

        if (state.showAiParser) {
            AiRoofParserSheet(
                isLoading = state.isAiLoading,
                suggestion = state.aiSuggestion,
                onAnalyzeUri = viewModel::analyzePhotoUri,
                onRunPreviewSample = viewModel::runAiSampleAnalysis,
                onApplySuggestion = viewModel::applyAiSuggestion,
                onDismiss = viewModel::dismissAiParser,
            )
        }

        if (state.showRatesDialog) {
            RegionalRatesDialog(
                rates = state.settings.regionalRates,
                onSave = viewModel::saveRegionalRates,
                onDismiss = { viewModel.openRatesDialog(false) },
            )
        }
    }
}

@Composable
private fun HudTopInstrumentBar(
    pitchLabel: String,
    squaresLabel: String,
    isPro: Boolean,
    onOpenCamera: () -> Unit,
    onOpenPaywall: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "$pitchLabel  •  $squaresLabel",
                    style = TabularMetricSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("hud_summary_metrics"),
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onOpenCamera,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_hud_camera"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CameraAlt,
                        contentDescription = stringResource(R.string.cd_open_camera_reticle),
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Surface(
                    onClick = onOpenPaywall,
                    shape = RoundedCornerShape(10.dp),
                    color = if (isPro) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("chip_hud_pro"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WorkspacePremium,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = if (isPro) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            },
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isPro) {
                                stringResource(R.string.badge_pro)
                            } else {
                                stringResource(R.string.badge_free)
                            },
                            style = TabularMetricSmall,
                        )
                    }
                }
            }
        }
    }
}
