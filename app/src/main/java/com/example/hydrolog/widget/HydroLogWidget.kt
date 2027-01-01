package com.example.hydrolog.widget

import android.content.Context
import android.content.Context.MODE_PRIVATE
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.hydrolog.MainActivity

class HydroLogWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        try {
            val prefs = context.getSharedPreferences("hydrolog_widget_cache", MODE_PRIVATE)
            val water = prefs.getInt("today_water", 0)
            val dailyGoal = 2000
            val pct = ((water.toFloat() / dailyGoal) * 100).toInt().coerceAtMost(100)
            val fillFraction = (water.toFloat() / dailyGoal).coerceIn(0f, 1f)

            val totalHeightDp = 76
            val fillHeightDp = (totalHeightDp * fillFraction).toInt()
            val emptyHeightDp = totalHeightDp - fillHeightDp

            provideContent {
                GlanceTheme {
                    Box(
                        modifier = GlanceModifier
                            .fillMaxSize()
                            .background(ColorProvider(android.graphics.Color.parseColor("#1E293B")))
                            .padding(6.dp)
                            .clickable(actionStartActivity<MainActivity>()),
                        contentAlignment = Alignment.Center
                    ) {
                        // Bottle container (vertical)
                        Column(
                            modifier = GlanceModifier
                                .fillMaxSize()
                                .background(ColorProvider(android.graphics.Color.parseColor("#0F172A")))
                                .padding(4.dp),
                            horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
                            verticalAlignment = Alignment.Vertical.CenterVertically
                        ) {
                            // Bottle cap
                            Box(
                                modifier = GlanceModifier
                                    .width(16.dp)
                                    .height(5.dp)
                                    .background(ColorProvider(android.graphics.Color.parseColor("#38BDF8")))
                            ) {}

                            Spacer(modifier = GlanceModifier.height(2.dp))

                            // Bottle body with fill and text overlay
                            Box(
                                modifier = GlanceModifier
                                    .width(50.dp)
                                    .height(totalHeightDp.dp)
                                    .background(ColorProvider(android.graphics.Color.parseColor("#334155"))),
                                contentAlignment = Alignment.Center
                            ) {
                                // Fill column (empty space on top, water at bottom)
                                Column(
                                    modifier = GlanceModifier
                                        .width(50.dp)
                                        .height(totalHeightDp.dp),
                                    horizontalAlignment = Alignment.Horizontal.CenterHorizontally
                                ) {
                                    if (emptyHeightDp > 0) {
                                        Spacer(
                                            modifier = GlanceModifier
                                                .width(50.dp)
                                                .height(emptyHeightDp.dp)
                                        )
                                    }
                                    if (fillHeightDp > 0) {
                                        Box(
                                            modifier = GlanceModifier
                                                .width(50.dp)
                                                .height(fillHeightDp.dp)
                                                .background(ColorProvider(android.graphics.Color.parseColor("#0EA5E9")))
                                        ) {}
                                    }
                                }

                                // Text overlay
                                Column(
                                    modifier = GlanceModifier
                                        .width(50.dp)
                                        .height(totalHeightDp.dp)
                                        .padding(2.dp),
                                    horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
                                    verticalAlignment = Alignment.Vertical.CenterVertically
                                ) {
                                    Text(
                                        text = "$pct%",
                                        style = TextStyle(
                                            color = ColorProvider(android.graphics.Color.WHITE),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        text = "$water ml",
                                        style = TextStyle(
                                            color = ColorProvider(android.graphics.Color.parseColor("#CBD5E1")),
                                            fontSize = 9.sp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            provideContent {
                Box(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(ColorProvider(android.graphics.Color.parseColor("#1E293B")))
                        .padding(8.dp)
                        .clickable(actionStartActivity<MainActivity>()),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "HydroLog",
                        style = TextStyle(
                            color = ColorProvider(android.graphics.Color.WHITE),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}
