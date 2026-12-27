package com.northfield.ridgepitch.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.ridgepitch.MainActivity
import com.northfield.ridgepitch.R
import com.northfield.ridgepitch.data.preferences.RidgePitchPreferences

class RidgePitchGlanceWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = RidgePitchPreferences(context).getSnapshot()
        provideContent {
            WidgetContent(
                title = context.getString(R.string.app_name),
                pitchLabel = snapshot.activePitchLabel,
                multiplierLabel = snapshot.activeMultiplierLabel,
                squaresLabel = snapshot.activeSquaresLabel,
                bundlesLabel = snapshot.activeBundlesLabel,
                tapHint = context.getString(R.string.widget_tap_open),
            )
        }
    }

    @Composable
    private fun WidgetContent(
        title: String,
        pitchLabel: String,
        multiplierLabel: String,
        squaresLabel: String,
        bundlesLabel: String,
        tapHint: String,
    ) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(Color(0xFF141518))
                .clickable(actionStartActivity<MainActivity>())
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title.uppercase(),
                    style = TextStyle(
                        color = ColorProvider(Color(0xFFEF7459)),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Spacer(modifier = GlanceModifier.defaultWeight())
                Text(
                    text = multiplierLabel,
                    style = TextStyle(
                        color = ColorProvider(Color(0xFF52B788)),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
            Spacer(modifier = GlanceModifier.height(6.dp))
            Text(
                text = pitchLabel,
                style = TextStyle(
                    color = ColorProvider(Color(0xFFF6F4F0)),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Spacer(modifier = GlanceModifier.height(4.dp))
            Text(
                text = "$squaresLabel  •  $bundlesLabel",
                style = TextStyle(
                    color = ColorProvider(Color(0xFFB8BCC4)),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                ),
            )
            Spacer(modifier = GlanceModifier.height(4.dp))
            Text(
                text = tapHint,
                style = TextStyle(
                    color = ColorProvider(Color(0xFF7EB2D6)),
                    fontSize = 11.sp,
                ),
            )
        }
    }
}
