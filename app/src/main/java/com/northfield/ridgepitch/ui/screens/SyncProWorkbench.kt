package com.northfield.ridgepitch.ui.screens

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.ridgepitch.BuildConfig
import com.northfield.ridgepitch.R
import com.northfield.ridgepitch.data.preferences.UserSettingsState
import com.northfield.ridgepitch.data.sync.CloudSyncState
import com.northfield.ridgepitch.domain.VentilationCodeRatio
import com.northfield.ridgepitch.ui.components.findActivity

@Composable
fun SyncProWorkbench(
    isPro: Boolean,
    settings: UserSettingsState,
    cloudSyncState: CloudSyncState,
    onOpenPaywall: () -> Unit,
    onSignInGoogle: (Activity) -> Unit,
    onSignOutGoogle: () -> Unit,
    onSyncCloudNow: () -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onDefaultVentRatioChanged: (VentilationCodeRatio) -> Unit,
    onDoubleIceDefaultChanged: (Boolean) -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val activity = context.findActivity()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Pro Subscription / Entitlement Status
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (isPro) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.WorkspacePremium,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isPro) {
                                stringResource(R.string.pro_status_active)
                            } else {
                                stringResource(R.string.pro_status_free)
                            },
                            style = MaterialTheme.typography.headlineMedium,
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.pro_status_summary),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onOpenPaywall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_open_paywall"),
                    ) {
                        Text(
                            text = if (isPro) {
                                stringResource(R.string.action_manage_pro)
                            } else {
                                stringResource(R.string.action_upgrade_pro)
                            },
                        )
                    }
                }
            }
        }

        // Optional Multi-Tenant Cloud Sync (Google Auth + Named Firestore)
        item {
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
                        text = stringResource(R.string.section_cloud_sync),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = cloudSyncState.signedInEmail?.let { email ->
                            stringResource(R.string.sync_signed_in_as, email)
                        } ?: if (cloudSyncState.isFirebaseProvisioned) {
                            stringResource(R.string.sync_optional_ready)
                        } else {
                            stringResource(R.string.sync_offline_preview)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    cloudSyncState.statusMessage?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (cloudSyncState.signedInUid == null) {
                            OutlinedButton(
                                onClick = { activity?.let(onSignInGoogle) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("btn_google_signin"),
                            ) {
                                Icon(Icons.AutoMirrored.Outlined.Login, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.action_google_signin))
                            }
                        } else {
                            OutlinedButton(
                                onClick = onSignOutGoogle,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("btn_google_signout"),
                            ) {
                                Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.action_sign_out))
                            }
                        }

                        Button(
                            onClick = { if (isPro) onSyncCloudNow() else onOpenPaywall() },
                            enabled = !cloudSyncState.isSyncing,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("btn_cloud_sync_now"),
                        ) {
                            Icon(Icons.Outlined.CloudSync, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.action_sync_now))
                        }
                    }
                }
            }
        }

        // Preferences & Appearance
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
                    Text(
                        text = stringResource(R.string.section_preferences),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.pref_dynamic_color),
                                style = MaterialTheme.typography.bodyLarge,
                            )
                            Text(
                                text = stringResource(R.string.pref_dynamic_color_sub),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = settings.useDynamicColor,
                            onCheckedChange = onToggleDynamicColor,
                            modifier = Modifier.testTag("switch_dynamic_color"),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.pref_double_ice),
                                style = MaterialTheme.typography.bodyLarge,
                            )
                            Text(
                                text = stringResource(R.string.pref_double_ice_sub),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = settings.doubleIceEavesDefault,
                            onCheckedChange = onDoubleIceDefaultChanged,
                            modifier = Modifier.testTag("switch_double_ice_default"),
                        )
                    }

                    Text(
                        text = stringResource(R.string.pref_default_vent_code),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = settings.defaultVentRatio == VentilationCodeRatio.IRC_1_300,
                            onClick = { onDefaultVentRatioChanged(VentilationCodeRatio.IRC_1_300) },
                            label = { Text(stringResource(R.string.vent_ratio_300)) },
                        )
                        FilterChip(
                            selected = settings.defaultVentRatio == VentilationCodeRatio.IRC_1_150,
                            onClick = { onDefaultVentRatioChanged(VentilationCodeRatio.IRC_1_150) },
                            label = { Text(stringResource(R.string.vent_ratio_150)) },
                        )
                    }
                }
            }
        }

        // Legal & Version Info
        item {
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
                        text = stringResource(R.string.app_legal_footer, BuildConfig.VERSION_NAME),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedButton(
                        onClick = onOpenPrivacyPolicy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_privacy_policy"),
                    ) {
                        Icon(Icons.Outlined.Policy, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.action_privacy_policy))
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
