package com.northfield.ridgepitch

import android.app.Application
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.core.app.ApplicationProvider
import com.northfield.ridgepitch.ui.RidgePitchAppRoot
import com.northfield.ridgepitch.ui.RidgePitchViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp")
class RidgePitchUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun workbenchTabsPresetsAndProPreviewSwitchOperateCleanly() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = RidgePitchViewModel(app)

        composeRule.setContent {
            RidgePitchAppRoot(viewModel = viewModel)
        }

        // Initial Pitch & Facets workbench renders 6/12 protractor
        composeRule.onNodeWithTag("text_active_pitch_readout").assertIsDisplayed()
        composeRule.onNodeWithTag("text_pitch_multiplier").assertIsDisplayed()

        // Tap 8/12 quick pitch chip and verify HUD updates
        composeRule.onNodeWithTag("chip_pitch_8").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            viewModel.uiState.value.takeoff.primaryPitchRise == 8.0
        }

        // Switch to Takeoff & NFA tab
        composeRule.onNodeWithTag("nav_tab_takeoff").performClick()
        composeRule.onNodeWithTag("text_gross_squares").assertIsDisplayed()
        composeRule.onNodeWithTag("text_field_bundles").assertIsDisplayed()

        // Switch to Quotes & Jobs tab
        composeRule.onNodeWithTag("nav_tab_jobs").performClick()
        composeRule.onNodeWithTag("card_tier_good").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("card_tier_better").performScrollTo().assertIsDisplayed()

        // Switch to Sync & Pro tab and open Paywall
        composeRule.onNodeWithTag("nav_tab_sync").performClick()
        composeRule.onNodeWithTag("btn_open_paywall").performClick()
        composeRule.onNodeWithTag("sheet_paywall").assertIsDisplayed()

        // Enable QA Debug Pro Preview
        composeRule.onNodeWithTag("switch_debug_pro_preview")
            .performScrollTo()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitUntil(timeoutMillis = 5000) {
            viewModel.uiState.value.isPro
        }
    }
}
