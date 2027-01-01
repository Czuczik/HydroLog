package com.example.hydrolog.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hydrolog.data.DailyLogEntity
import com.example.hydrolog.data.ReminderSettings
import com.example.hydrolog.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class HistoryDayItem(
    val dateKey: String,
    val dayLabel: String,
    val fullDateLabel: String,
    val water: Int,
    val vitD: Boolean,
    val magnez: Boolean
)

@Composable
fun HistoryScreen(
    historyLogs: List<DailyLogEntity>,
    chartRange: Int,
    reminderSettings: ReminderSettings,
    onSetChartRange: (Int) -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onClearHistory: () -> Unit
) {
    var selectedItemDetail by remember { mutableStateOf<String?>("Dotknij słupek, aby zobaczyć szczegóły dnia") }
    var showClearConfirmDialog by remember { mutableStateOf(false) }

    val dailyGoal = reminderSettings.dailyGoalMl.coerceAtLeast(100)

    // Compute history days for chartRange (7 or 14)
    val historyItems = remember(historyLogs, chartRange) {
        val list = mutableListOf<HistoryDayItem>()
        val cal = Calendar.getInstance()
        val sdfKey = SimpleDateFormat("yyyy-MM-DD", Locale.getDefault())
        val sdfLabel = SimpleDateFormat("d.M", Locale.getDefault())
        val sdfFull = SimpleDateFormat("EEEE, d MMMM", Locale("pl", "PL"))

        val today = Date()
        val logsMap = historyLogs.associateBy { it.dateKey }

        for (i in (chartRange - 1) downTo 0) {
            cal.time = today
            cal.add(Calendar.DAY_OF_YEAR, -i)
            val d = cal.time

            val y = cal.get(Calendar.YEAR)
            val m = String.format("%02d", cal.get(Calendar.MONTH) + 1)
            val day = String.format("%02d", cal.get(Calendar.DAY_OF_MONTH))
            val key = "$y-$m-$day"

            val rec = logsMap[key] ?: DailyLogEntity(dateKey = key)
            val fullStr = sdfFull.format(d).replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale("pl", "PL")) else it.toString() }

            list.add(
                HistoryDayItem(
                    dateKey = key,
                    dayLabel = sdfLabel.format(d),
                    fullDateLabel = fullStr,
                    water = rec.water.coerceAtLeast(0),
                    vitD = rec.vitD,
                    magnez = rec.magnez
                )
            )
        }
        list
    }

    val maxWaterInChart = remember(historyItems) {
        val maxInList = historyItems.maxOfOrNull { it.water } ?: 0
        maxOf(dailyGoal, maxInList)
    }

    val avgWater = remember(historyItems) {
        if (historyItems.isEmpty()) 0 else (historyItems.sumOf { it.water } / historyItems.size)
    }
    val vitDDays = remember(historyItems) { historyItems.count { it.vitD } }
    val mgDays = remember(historyItems) { historyItems.count { it.magnez } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 14.dp, top = 14.dp, end = 14.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Chart Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header + Segment Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Historia nawodnienia",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Segmented Button Group (7 dni / 14 dni)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.background)
                            .padding(3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (chartRange == 7) MaterialTheme.colorScheme.surface else Color.Transparent)
                                .clickable { onSetChartRange(7) }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "7 dni",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (chartRange == 7) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (chartRange == 14) MaterialTheme.colorScheme.surface else Color.Transparent)
                                .clickable { onSetChartRange(14) }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "14 dni",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (chartRange == 14) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Chart Container
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                ) {
                    // Goal Line Tag (top right indicator)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopEnd),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = "Cel 2L",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = GoalGreen,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }

                    // Bars Row
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 22.dp, bottom = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        historyItems.forEach { item ->
                            val heightRatio = if (maxWaterInChart > 0) (item.water.toFloat() / maxWaterInChart) else 0f
                            val animatedRatio by animateFloatAsState(
                                targetValue = heightRatio,
                                animationSpec = tween(durationMillis = 350),
                                label = "barHeight"
                            )

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clickable {
                                        val supps = mutableListOf<String>()
                                        if (item.vitD) supps.add("Wit. D")
                                        if (item.magnez) supps.add("Magnez")
                                        val suppStr = if (supps.isNotEmpty()) " • ${supps.joinToString(", ")}" else ""
                                        selectedItemDetail = "${item.fullDateLabel}: ${item.water} ml$suppStr"
                                    },
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                val barBrush = when {
                                    item.water >= dailyGoal -> Brush.verticalGradient(listOf(Color(0xFF34D399), Color(0xFF059669)))
                                    item.water > 0 -> Brush.verticalGradient(listOf(Color(0xFF38BDF8), Color(0xFF0284C7)))
                                    else -> Brush.verticalGradient(listOf(MaterialTheme.colorScheme.outline, MaterialTheme.colorScheme.outline))
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.85f)
                                        .fillMaxHeight(fraction = animatedRatio.coerceAtLeast(0.03f))
                                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 3.dp, bottomEnd = 3.dp))
                                        .background(barBrush)
                                )
                            }
                        }
                    }
                }

                // Chart Labels Row (Day labels & Supplement Dots)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    historyItems.forEach { item ->
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = item.dayLabel,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                // Vit D dot
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(
                                            if (item.vitD) VitDColor else MaterialTheme.colorScheme.background.copy(alpha = 0.5f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "D",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (item.vitD) Color.White else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                    )
                                }

                                // Mg dot
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(
                                            if (item.magnez) MgColor else MaterialTheme.colorScheme.background.copy(alpha = 0.5f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "M",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (item.magnez) Color.White else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Tapped Bar Detail String
                Text(
                    text = selectedItemDetail ?: "",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                // Stats Row (3 boxes)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Avg
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.background)
                            .padding(vertical = 10.dp, horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "$avgWater ml", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                            Text(text = "Średnia/dzień", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    // Vit D days
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.background)
                            .padding(vertical = 10.dp, horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "$vitDDays", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                            Text(text = "Dni z Wit. D", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    // Mg days
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.background)
                            .padding(vertical = 10.dp, horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "$mgDays", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                            Text(text = "Dni z Mg", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // Data JSON Actions Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Lokalny plik danych (JSON)",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onExportJson,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        Text(text = "⬇ Eksportuj JSON", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onImportJson,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        Text(text = "⬆ Importuj JSON", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Button(
                    onClick = { showClearConfirmDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(text = "🗑 Wyczyść historię", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            title = { Text(text = "Wyczyść historię", fontWeight = FontWeight.Bold) },
            text = { Text(text = "Czy na pewno chcesz usunąć całą zapisaną historię nawodnienia?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearConfirmDialog = false
                        onClearHistory()
                    }
                ) {
                    Text(text = "Tak, usuń", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmDialog = false }) {
                    Text(text = "Anuluj")
                }
            }
        )
    }
}
