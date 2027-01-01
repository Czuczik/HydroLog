package com.example.hydrolog.ui.dialogs

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.hydrolog.data.ReminderSettings
import kotlin.math.ceil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderDialog(
    initialSettings: ReminderSettings,
    onDismiss: () -> Unit,
    onSave: (ReminderSettings) -> Unit,
    onTestReminder: () -> Unit
) {
    var enabled by remember { mutableStateOf(initialSettings.enabled) }
    var startTime by remember { mutableStateOf(initialSettings.startTime) }
    var endTime by remember { mutableStateOf(initialSettings.endTime) }
    var soundEnabled by remember { mutableStateOf(initialSettings.soundEnabled) }
    var soundType by remember { mutableStateOf(initialSettings.soundType) }
    var notifyWhenScreenOff by remember { mutableStateOf(initialSettings.notifyWhenScreenOff) }

    // Target Goal & Calculation Mode
    var dailyGoalText by remember { mutableStateOf(initialSettings.dailyGoalMl.toString()) }
    var calculationMode by remember { mutableStateOf(initialSettings.calculationMode) } // "manual" or "dynamic"
    var servingSizeText by remember { mutableStateOf(initialSettings.servingSizeMl.toString()) }

    // Manual interval
    val fixedIntervals = listOf(60, 90, 120, 180)
    var intervalMinutes by remember { mutableIntStateOf(initialSettings.intervalMinutes) }
    var isCustomInterval by remember { mutableStateOf(!fixedIntervals.contains(initialSettings.intervalMinutes)) }
    var customIntervalText by remember { mutableStateOf(if (isCustomInterval) initialSettings.intervalMinutes.toString() else "60") }

    var intervalExpanded by remember { mutableStateOf(false) }
    var soundTypeExpanded by remember { mutableStateOf(false) }

    val soundTypeOptions = listOf(
        "water" to "Odgłos wody (Nalewanie)",
        "system" to "Dźwięk systemowy"
    )

    fun calculateDynamicInterval(): Int {
        val goal = dailyGoalText.toIntOrNull() ?: 2000
        val serving = servingSizeText.toIntOrNull() ?: 250
        try {
            val sp = startTime.split(":")
            val ep = endTime.split(":")
            if (sp.size == 2 && ep.size == 2) {
                val startMin = sp[0].toInt() * 60 + sp[1].toInt()
                val endMin = ep[0].toInt() * 60 + ep[1].toInt()
                var window = endMin - startMin
                if (window <= 0) window = 1440 + window
                val portions = (goal.toFloat() / serving.coerceAtLeast(50).toFloat()).let { ceil(it) }.toInt().coerceAtLeast(1)
                return (window / portions).coerceAtLeast(1)
            }
        } catch (_: Exception) {}
        return 60
    }

    val dynamicInterval = calculateDynamicInterval()

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 680.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Przypomnienia o wodzie",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Enable Switch Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.background)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Włącz przypomnienia",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Switch(
                        checked = enabled,
                        onCheckedChange = { enabled = it }
                    )
                }

                // Daily Goal Field
                Column {
                    Text(
                        text = "Docelowa ilość wody do wypicia (ml)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    OutlinedTextField(
                        value = dailyGoalText,
                        onValueChange = { dailyGoalText = it },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Calculation Mode Selector
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Tryb wyznaczania interwał",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { calculationMode = "manual" },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (calculationMode == "manual") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (calculationMode == "manual") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Text(text = "Ręczny / Stały", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { calculationMode = "dynamic" },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (calculationMode == "dynamic") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (calculationMode == "dynamic") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Text(text = "Dynamiczny", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Start & End Time Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Od godziny",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        OutlinedTextField(
                            value = startTime,
                            onValueChange = { startTime = it },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Do godziny",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        OutlinedTextField(
                            value = endTime,
                            onValueChange = { endTime = it },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }

                // If Dynamic Mode: Serving size & Preview
                if (calculationMode == "dynamic") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.background)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Porcja wody na 1 raz (ml)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = servingSizeText,
                            onValueChange = { servingSizeText = it },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        val goal = dailyGoalText.toIntOrNull() ?: 2000
                        val serving = servingSizeText.toIntOrNull() ?: 250
                        val portions = (goal.toFloat() / serving.coerceAtLeast(50).toFloat()).let { ceil(it) }.toInt().coerceAtLeast(1)
                        Text(
                            text = "✨ Wyliczenie: ok. $dynamicInterval min interwał ($portions porcji po $serving ml w wybranym oknie czasowym)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                } else {
                    // Manual Interval Dropdown or Custom input
                    Column {
                        Text(
                            text = "Przypominaj co",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )

                        val displayIntervalLabel = if (isCustomInterval) {
                            "Własny: $intervalMinutes min"
                        } else {
                            when (intervalMinutes) {
                                60 -> "60 minut (1 godz.)"
                                90 -> "90 minut (1.5 godz.)"
                                120 -> "120 minut (2 godz.)"
                                180 -> "180 minut (3 godz.)"
                                else -> "$intervalMinutes minut"
                            }
                        }

                        ExposedDropdownMenuBox(
                            expanded = intervalExpanded,
                            onExpandedChange = { intervalExpanded = !intervalExpanded }
                        ) {
                            OutlinedTextField(
                                value = displayIntervalLabel,
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = intervalExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(),
                                shape = RoundedCornerShape(12.dp)
                            )

                            ExposedDropdownMenu(
                                expanded = intervalExpanded,
                                onDismissRequest = { intervalExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(text = "60 minut (1 godz.)", fontWeight = FontWeight.SemiBold) },
                                    onClick = {
                                        intervalMinutes = 60
                                        isCustomInterval = false
                                        intervalExpanded = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(text = "90 minut (1.5 godz.)", fontWeight = FontWeight.SemiBold) },
                                    onClick = {
                                        intervalMinutes = 90
                                        isCustomInterval = false
                                        intervalExpanded = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(text = "120 minut (2 godz.)", fontWeight = FontWeight.SemiBold) },
                                    onClick = {
                                        intervalMinutes = 120
                                        isCustomInterval = false
                                        intervalExpanded = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(text = "180 minut (3 godz.)", fontWeight = FontWeight.SemiBold) },
                                    onClick = {
                                        intervalMinutes = 180
                                        isCustomInterval = false
                                        intervalExpanded = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(text = "Własny interwał w minutach...", fontWeight = FontWeight.SemiBold) },
                                    onClick = {
                                        isCustomInterval = true
                                        intervalExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    if (isCustomInterval) {
                        Column {
                            Text(
                                text = "Własny interwał (minuty)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            OutlinedTextField(
                                value = customIntervalText,
                                onValueChange = {
                                    customIntervalText = it
                                    it.toIntOrNull()?.let { m -> if (m > 0) intervalMinutes = m }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // Notify When Screen Off Switch Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.background)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = "Powiadamiaj przy wygaszonym ekranie",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Gdy wyłączone, aplikacja nie powiadamia przy wygaszonym ekranie",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = notifyWhenScreenOff,
                        onCheckedChange = { notifyWhenScreenOff = it }
                    )
                }

                // Sound Switch Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.background)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Dźwięk powiadomienia",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Switch(
                        checked = soundEnabled,
                        onCheckedChange = { soundEnabled = it }
                    )
                }

                // Sound Type Dropdown (if sound enabled)
                if (soundEnabled) {
                    Column {
                        Text(
                            text = "Rodzaj dźwięku",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )

                        ExposedDropdownMenuBox(
                            expanded = soundTypeExpanded,
                            onExpandedChange = { soundTypeExpanded = !soundTypeExpanded }
                        ) {
                            OutlinedTextField(
                                value = soundTypeOptions.find { it.first == soundType }?.second ?: "Odgłos wody (Nalewanie)",
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = soundTypeExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(),
                                shape = RoundedCornerShape(12.dp)
                            )

                            ExposedDropdownMenu(
                                expanded = soundTypeExpanded,
                                onDismissRequest = { soundTypeExpanded = false }
                            ) {
                                soundTypeOptions.forEach { (type, label) ->
                                    DropdownMenuItem(
                                        text = { Text(text = label, fontWeight = FontWeight.SemiBold) },
                                        onClick = {
                                            soundType = type
                                            soundTypeExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Samsung Tip Card
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "💡 Wskazówka dla telefonów Samsung (Galaxy S25)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Aby powiadomienia działały w tle, upewnij się, że w ustawieniach systemu -> Aplikacje -> HydroLog -> Bateria wybrano \"Bez ograniczeń\".",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Test Reminder Button
                OutlinedButton(
                    onClick = onTestReminder,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(text = "🔔 Testuj przypomnienie", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                // Dialog Footer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = "Anuluj", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            val goal = dailyGoalText.toIntOrNull() ?: 2000
                            val serving = servingSizeText.toIntOrNull() ?: 250
                            val finalInterval = if (calculationMode == "dynamic") {
                                calculateDynamicInterval()
                            } else {
                                if (isCustomInterval) (customIntervalText.toIntOrNull() ?: intervalMinutes) else intervalMinutes
                            }

                            onSave(
                                ReminderSettings(
                                    enabled = enabled,
                                    intervalMinutes = finalInterval,
                                    startTime = startTime,
                                    endTime = endTime,
                                    soundEnabled = soundEnabled,
                                    soundType = soundType,
                                    notifyWhenScreenOff = notifyWhenScreenOff,
                                    dailyGoalMl = goal,
                                    calculationMode = calculationMode,
                                    servingSizeMl = serving
                                )
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = "Zapisz", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
