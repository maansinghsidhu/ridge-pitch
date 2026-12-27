package com.northfield.ridgepitch.ui

import android.app.Activity
import android.app.Application
import android.net.Uri
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.ridgepitch.BuildConfig
import com.northfield.ridgepitch.data.ai.RoofSpecAiParser
import com.northfield.ridgepitch.data.billing.BillingRepository
import com.northfield.ridgepitch.data.billing.BillingSku
import com.northfield.ridgepitch.data.billing.BillingUiState
import com.northfield.ridgepitch.data.export.RoofExportManager
import com.northfield.ridgepitch.data.preferences.UserSettingsState
import com.northfield.ridgepitch.data.repository.RidgePitchRepository
import com.northfield.ridgepitch.data.sync.CloudSyncRepository
import com.northfield.ridgepitch.data.sync.CloudSyncState
import com.northfield.ridgepitch.domain.AiRoofSpecSuggestion
import com.northfield.ridgepitch.domain.EstimateBackupPayload
import com.northfield.ridgepitch.domain.ProposalComparison
import com.northfield.ridgepitch.domain.RegionalRates
import com.northfield.ridgepitch.domain.RoofFacet
import com.northfield.ridgepitch.domain.RoofTakeoffEngine
import com.northfield.ridgepitch.domain.RoofTakeoffResult
import com.northfield.ridgepitch.domain.SavedEstimateSnapshot
import com.northfield.ridgepitch.domain.ShingleSpec
import com.northfield.ridgepitch.domain.ShingleType
import com.northfield.ridgepitch.domain.VentilationCodeRatio
import com.northfield.ridgepitch.domain.VentilationInput
import com.northfield.ridgepitch.widget.RidgePitchGlanceWidget
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

enum class WorkbenchMode {
    FACETS,
    TAKEOFF,
    JOBS,
    SYNC,
}

sealed interface UiOneShotEvent {
    data class ShowMessage(val text: String) : UiOneShotEvent
    data class ShareText(val text: String, val subject: String) : UiOneShotEvent
    data class ShareFile(val file: File, val mimeType: String, val subject: String) : UiOneShotEvent
}

data class RidgePitchUiState(
    val activeMode: WorkbenchMode = WorkbenchMode.FACETS,
    val activeEstimateId: String = "estimate-starter-gable",
    val jobTitle: String = "Oakridge Gable 24x40",
    val clientName: String = "Sample Inspection",
    val address: String = "412 Cedar Ridge Ln",
    val facets: List<RoofFacet> = RoofTakeoffEngine.defaultGableTemplate().facets,
    val selectedFacetId: String? = "gable-main",
    val shingleSpec: ShingleSpec = ShingleSpec(),
    val wasteOverridePct: Int? = null,
    val doubleIceEaves: Boolean = false,
    val ventilationInput: VentilationInput = RoofTakeoffEngine.defaultGableTemplate().ventilationInput,
    val settings: UserSettingsState = UserSettingsState(),
    val savedEstimates: List<SavedEstimateSnapshot> = emptyList(),
    val billingState: BillingUiState = BillingUiState(),
    val cloudSyncState: CloudSyncState = CloudSyncState(),
    val showCameraReticle: Boolean = false,
    val showPaywall: Boolean = false,
    val editingFacet: RoofFacet? = null,
    val showFacetEditor: Boolean = false,
    val showAiParser: Boolean = false,
    val isAiLoading: Boolean = false,
    val aiSuggestion: AiRoofSpecSuggestion? = null,
    val showRatesDialog: Boolean = false,
    val debugProOverride: Boolean? = null,
) {
    val isPro: Boolean
        get() = billingState.isPlayProActive ||
            (BuildConfig.DEBUG && (debugProOverride ?: settings.debugProPreview))

    val takeoff: RoofTakeoffResult
        get() = RoofTakeoffEngine.calculateTakeoff(
            facets = facets,
            shingleSpec = shingleSpec,
            wastePercentOverride = wasteOverridePct,
            doubleIceEaves = doubleIceEaves || settings.doubleIceEavesDefault,
            ventilationInput = ventilationInput,
        )

    val proposalComparison: ProposalComparison
        get() = RoofTakeoffEngine.calculateProposalComparison(
            takeoff = takeoff,
            rates = settings.regionalRates,
        )
}

class RidgePitchViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: RidgePitchRepository = RidgePitchRepository(application),
    private val billingRepository: BillingRepository = BillingRepository(application),
    private val aiParser: RoofSpecAiParser = RoofSpecAiParser(application),
    private val cloudSyncRepository: CloudSyncRepository = CloudSyncRepository(application),
    val exportManager: RoofExportManager = RoofExportManager(application),
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(RidgePitchUiState())
    val uiState: StateFlow<RidgePitchUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<UiOneShotEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<UiOneShotEvent> = _events.asSharedFlow()

    init {
        billingRepository.startConnectionAndRefresh()
        cloudSyncRepository.refreshSession()

        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
        }

        repository.settingsFlow
            .onEach { settings ->
                _uiState.update { it.copy(settings = settings) }
            }
            .launchIn(viewModelScope)

        repository.savedEstimatesFlow
            .onEach { estimates ->
                _uiState.update { it.copy(savedEstimates = estimates) }
            }
            .launchIn(viewModelScope)

        billingRepository.state
            .onEach { billing ->
                _uiState.update { it.copy(billingState = billing) }
            }
            .launchIn(viewModelScope)

        cloudSyncRepository.state
            .onEach { sync ->
                _uiState.update { it.copy(cloudSyncState = sync) }
            }
            .launchIn(viewModelScope)
    }

    fun onResumeLifecycle() {
        billingRepository.onResumeRefresh()
        cloudSyncRepository.refreshSession()
    }

    fun setActiveMode(mode: WorkbenchMode) {
        _uiState.update { it.copy(activeMode = mode) }
    }

    fun openCameraReticle(open: Boolean) {
        _uiState.update { it.copy(showCameraReticle = open) }
    }

    fun openPaywall(open: Boolean) {
        _uiState.update { it.copy(showPaywall = open) }
    }

    fun selectFacet(facetId: String) {
        _uiState.update { it.copy(selectedFacetId = facetId) }
    }

    fun updateSelectedPitch(risePer12: Double) {
        val clamped = RoofTakeoffEngine.clampRise(risePer12)
        _uiState.update { state ->
            val targetId = state.selectedFacetId ?: state.facets.firstOrNull()?.id
            val updated = state.facets.map { facet ->
                if (facet.id == targetId) {
                    val mult = RoofTakeoffEngine.pitchMultiplier(clamped)
                    val newRake = if (facet.facetType == com.northfield.ridgepitch.domain.FacetType.HIP) {
                        0.0
                    } else {
                        facet.horizontalWidthFt * mult * 2.0
                    }
                    facet.copy(risePer12 = clamped, rakeLengthFt = newRake)
                } else {
                    facet
                }
            }
            state.copy(facets = updated)
        }
        syncWidgetSnapshot()
    }

    fun applyPreset(presetId: String) {
        val template = RoofTakeoffEngine.presetTemplates().firstOrNull { it.id == presetId } ?: return
        _uiState.update { state ->
            state.copy(
                facets = template.facets,
                selectedFacetId = template.facets.firstOrNull()?.id,
                ventilationInput = template.ventilationInput.copy(codeRatio = state.settings.defaultVentRatio),
                wasteOverridePct = null,
            )
        }
        syncWidgetSnapshot()
    }

    fun selectShingleType(type: ShingleType) {
        val preset = repository.defaultShingleCatalog().firstOrNull { it.shingleType == type }
            ?: ShingleSpec(shingleType = type)
        _uiState.update { it.copy(shingleSpec = preset) }
        syncWidgetSnapshot()
    }

    fun setWasteOverride(pct: Int?) {
        _uiState.update { it.copy(wasteOverridePct = pct) }
        syncWidgetSnapshot()
    }

    fun setDoubleIceEaves(enabled: Boolean) {
        _uiState.update { it.copy(doubleIceEaves = enabled) }
    }

    fun openAddFacet() {
        _uiState.update { it.copy(editingFacet = null, showFacetEditor = true) }
    }

    fun openEditFacet(facet: RoofFacet) {
        _uiState.update { it.copy(editingFacet = facet, showFacetEditor = true) }
    }

    fun dismissFacetEditor() {
        _uiState.update { it.copy(showFacetEditor = false, editingFacet = null) }
    }

    fun saveFacet(facet: RoofFacet) {
        _uiState.update { state ->
            val exists = state.facets.any { it.id == facet.id }
            val next = if (exists) {
                state.facets.map { if (it.id == facet.id) facet else it }
            } else {
                state.facets + facet
            }
            state.copy(
                facets = next,
                selectedFacetId = facet.id,
                showFacetEditor = false,
                editingFacet = null,
            )
        }
        syncWidgetSnapshot()
    }

    fun deleteFacet(facetId: String) {
        _uiState.update { state ->
            val next = state.facets.filterNot { it.id == facetId }
            state.copy(
                facets = next,
                selectedFacetId = next.firstOrNull()?.id,
            )
        }
        syncWidgetSnapshot()
    }

    fun updateVentilation(input: VentilationInput) {
        _uiState.update { it.copy(ventilationInput = input) }
    }

    fun updateJobMeta(title: String? = null, client: String? = null, address: String? = null) {
        _uiState.update { state ->
            state.copy(
                jobTitle = title ?: state.jobTitle,
                clientName = client ?: state.clientName,
                address = address ?: state.address,
            )
        }
    }

    fun saveCurrentEstimate() {
        val state = _uiState.value
        val now = System.currentTimeMillis()
        val id = state.activeEstimateId.ifBlank { UUID.randomUUID().toString() }
        val snapshot = SavedEstimateSnapshot(
            id = id,
            title = state.jobTitle.ifBlank { "Roof Inspection" },
            clientName = state.clientName.ifBlank { "Client" },
            address = state.address,
            createdAtEpochMs = now,
            updatedAtEpochMs = now,
            wasteOverridePct = state.wasteOverridePct,
            doubleIceEaves = state.doubleIceEaves,
            shingleSpec = state.shingleSpec,
            ventilationInput = state.ventilationInput,
            facets = state.facets,
        )
        viewModelScope.launch {
            repository.saveEstimate(snapshot)
            _events.tryEmit(UiOneShotEvent.ShowMessage("Saved '${snapshot.title}'"))
            syncWidgetSnapshot()
        }
    }

    fun loadEstimate(snapshot: SavedEstimateSnapshot) {
        _uiState.update { state ->
            state.copy(
                activeEstimateId = snapshot.id,
                jobTitle = snapshot.title,
                clientName = snapshot.clientName,
                address = snapshot.address,
                facets = snapshot.facets,
                selectedFacetId = snapshot.facets.firstOrNull()?.id,
                shingleSpec = snapshot.shingleSpec,
                wasteOverridePct = snapshot.wasteOverridePct,
                doubleIceEaves = snapshot.doubleIceEaves,
                ventilationInput = snapshot.ventilationInput,
                activeMode = WorkbenchMode.FACETS,
            )
        }
        syncWidgetSnapshot()
    }

    fun deleteEstimate(estimateId: String) {
        viewModelScope.launch {
            repository.deleteEstimate(estimateId)
            _events.tryEmit(UiOneShotEvent.ShowMessage("Deleted saved estimate."))
        }
    }

    fun openAiParser() {
        if (!_uiState.value.isPro) {
            _uiState.update { it.copy(showPaywall = true) }
            return
        }
        _uiState.update { it.copy(showAiParser = true) }
    }

    fun dismissAiParser() {
        _uiState.update { it.copy(showAiParser = false) }
    }

    fun analyzePhotoUri(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAiLoading = true) }
            val res = aiParser.analyzePhoto(uri)
            res.onSuccess { suggestion ->
                _uiState.update { it.copy(isAiLoading = false, aiSuggestion = suggestion) }
                cloudSyncRepository.logAiHistory(suggestion)
            }.onFailure { err ->
                _uiState.update { it.copy(isAiLoading = false) }
                _events.tryEmit(UiOneShotEvent.ShowMessage(err.message ?: "AI analysis failed."))
            }
        }
    }

    fun runAiSampleAnalysis() {
        viewModelScope.launch {
            _uiState.update { it.copy(isAiLoading = true) }
            val suggestion = aiParser.analyzePreviewSample("Aerial Roof & Shingle Wrapper Sample")
            _uiState.update { it.copy(isAiLoading = false, aiSuggestion = suggestion) }
        }
    }

    fun applyAiSuggestion(suggestion: AiRoofSpecSuggestion) {
        _uiState.update { state ->
            val updatedFacets = state.facets.mapIndexed { idx, facet ->
                if (idx == 0) {
                    facet.copy(
                        facetType = suggestion.recommendedFacetType,
                        risePer12 = RoofTakeoffEngine.clampRise(suggestion.suggestedPitchRise),
                    )
                } else {
                    facet
                }
            }
            state.copy(
                facets = updatedFacets,
                wasteOverridePct = suggestion.suggestedWastePct,
                shingleSpec = ShingleSpec(
                    manufacturerName = suggestion.shingleManufacturer,
                    shingleType = suggestion.shingleType,
                    exposureInches = suggestion.exposureInches,
                    sqFtPerBundle = suggestion.sqFtPerBundle,
                    capLinFtPerBundle = suggestion.shingleType.capLinFtPerBundle,
                ),
                showAiParser = false,
            )
        }
        syncWidgetSnapshot()
        _events.tryEmit(UiOneShotEvent.ShowMessage("Applied AI roof & shingle specs."))
    }

    fun openRatesDialog(open: Boolean) {
        _uiState.update { it.copy(showRatesDialog = open) }
    }

    fun saveRegionalRates(rates: RegionalRates) {
        viewModelScope.launch {
            repository.preferences.setRegionalRates(rates)
            _uiState.update { it.copy(showRatesDialog = false) }
        }
    }

    fun shareDistributorText() {
        val state = _uiState.value
        val text = RoofTakeoffEngine.buildDistributorOrderText(
            jobTitle = state.jobTitle,
            shingleSpec = state.shingleSpec,
            takeoff = state.takeoff,
        )
        _events.tryEmit(UiOneShotEvent.ShareText(text, "RidgePitch Material Order - ${state.jobTitle}"))
    }

    fun exportCsvOrder() {
        val state = _uiState.value
        viewModelScope.launch {
            val file = exportManager.writeCsvToCache(
                jobTitle = state.jobTitle,
                shingleSpec = state.shingleSpec,
                takeoff = state.takeoff,
            )
            _events.tryEmit(
                UiOneShotEvent.ShareFile(file, "text/csv", "RidgePitch CSV - ${state.jobTitle}"),
            )
        }
    }

    fun exportPdfProposal() {
        val state = _uiState.value
        if (!state.isPro) {
            _uiState.update { it.copy(showPaywall = true) }
            return
        }
        viewModelScope.launch {
            val pdfFile = exportManager.generateProposalPdf(
                jobTitle = state.jobTitle,
                clientName = state.clientName,
                address = state.address,
                shingleSpec = state.shingleSpec,
                takeoff = state.takeoff,
                rates = state.settings.regionalRates,
                comparison = state.proposalComparison,
            )
            _events.tryEmit(
                UiOneShotEvent.ShareFile(pdfFile, "application/pdf", "Roofing Proposal - ${state.jobTitle}"),
            )
        }
    }

    fun exportJsonBackup() {
        viewModelScope.launch {
            val all = repository.getAllEstimates()
            val file = exportManager.writeBackupJsonToCache(
                EstimateBackupPayload(
                    exportedAtEpochMs = System.currentTimeMillis(),
                    estimates = all,
                ),
            )
            _events.tryEmit(
                UiOneShotEvent.ShareFile(file, "application/json", "RidgePitch Backup"),
            )
        }
    }

    fun importJsonBackup(uri: Uri) {
        viewModelScope.launch {
            exportManager.readBoundedBackupFromUri(uri)
                .onSuccess { payload ->
                    payload.estimates.forEach { repository.saveEstimate(it) }
                    _events.tryEmit(
                        UiOneShotEvent.ShowMessage("Imported ${payload.estimates.size} estimate(s)."),
                    )
                }
                .onFailure { err ->
                    _events.tryEmit(
                        UiOneShotEvent.ShowMessage(err.message ?: "Invalid backup JSON."),
                    )
                }
        }
    }

    fun toggleDynamicColor(enabled: Boolean) {
        _uiState.update {
            it.copy(settings = it.settings.copy(useDynamicColor = enabled))
        }
        viewModelScope.launch {
            repository.preferences.setDynamicColor(enabled)
        }
    }

    fun setDefaultVentRatio(ratio: VentilationCodeRatio) {
        _uiState.update {
            it.copy(
                settings = it.settings.copy(defaultVentRatio = ratio),
                ventilationInput = it.ventilationInput.copy(codeRatio = ratio),
            )
        }
        viewModelScope.launch {
            repository.preferences.setDefaultVentRatio(ratio)
        }
    }

    fun setDoubleIceDefault(enabled: Boolean) {
        _uiState.update {
            it.copy(settings = it.settings.copy(doubleIceEavesDefault = enabled))
        }
        viewModelScope.launch {
            repository.preferences.setDoubleIceEavesDefault(enabled)
        }
    }

    fun toggleDebugProPreview(enabled: Boolean) {
        if (!BuildConfig.DEBUG) return
        _uiState.update {
            it.copy(
                debugProOverride = enabled,
                settings = it.settings.copy(debugProPreview = enabled),
            )
        }
        viewModelScope.launch {
            repository.preferences.setDebugProPreview(enabled)
        }
    }

    fun purchaseSku(activity: Activity, sku: BillingSku) {
        billingRepository.launchPurchase(activity, sku)
    }

    fun restorePurchases() {
        billingRepository.restorePurchases()
    }

    fun signInGoogle(activity: Activity) {
        viewModelScope.launch {
            cloudSyncRepository.signInWithGoogle(activity)
        }
    }

    fun signOutGoogle() {
        cloudSyncRepository.signOut()
    }

    fun syncCloudNow() {
        val state = _uiState.value
        if (!state.isPro) {
            _uiState.update { it.copy(showPaywall = true) }
            return
        }
        viewModelScope.launch {
            val all = repository.getAllEstimates()
            val res = cloudSyncRepository.syncEstimatesAndPreferences(all, state.settings.regionalRates)
            res.onSuccess { count ->
                repository.preferences.markCloudSyncCompleted(System.currentTimeMillis())
                _events.tryEmit(UiOneShotEvent.ShowMessage("Synced $count estimates to cloud."))
            }.onFailure { err ->
                _events.tryEmit(UiOneShotEvent.ShowMessage(err.message ?: "Cloud sync unavailable."))
            }
        }
    }

    private fun syncWidgetSnapshot() {
        val takeoff = _uiState.value.takeoff
        viewModelScope.launch {
            repository.preferences.updateWidgetSnapshot(
                pitchLabel = "${RoofTakeoffEngine.formatRise(takeoff.primaryPitchRise)}/12",
                multiplierLabel = "x${RoofTakeoffEngine.formatThreeDecimals(takeoff.weightedPitchMultiplier)}",
                squaresLabel = "${RoofTakeoffEngine.formatOneDecimal(takeoff.grossSquares)} sq",
                bundlesLabel = "${takeoff.fieldBundles} bdl",
            )
            runCatching { RidgePitchGlanceWidget().updateAll(getApplication()) }
        }
    }
}
