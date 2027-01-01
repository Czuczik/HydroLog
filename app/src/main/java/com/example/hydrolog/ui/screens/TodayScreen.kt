package com.example.hydrolog.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hydrolog.data.DailyLogEntity
import com.example.hydrolog.data.ReminderSettings
import com.example.hydrolog.ui.ActionRecord
import com.example.hydrolog.ui.theme.*

@Composable
fun TodayScreen(
    todayLog: DailyLogEntity,
    lastActions: List<ActionRecord>,
    reminderSettings: ReminderSettings,
    onAddWater: (Int) -> Unit,
    onToggleVitD: () -> Unit,
    onToggleMagnez: () -> Unit,
    onUndo: () -> Unit,
    onOpenRemindersModal: () -> Unit
) {
    val dailyGoal = reminderSettings.dailyGoalMl.coerceAtLeast(100)
    val water = todayLog.water.coerceAtLeast(0)
    val pct = ((water.toFloat() / dailyGoal) * 100).toInt()
    val clampedPct = (water.toFloat() / dailyGoal).coerceIn(0f, 1f)

    val animatedFillRatio by animateFloatAsState(
        targetValue = clampedPct,
        animationSpec = tween(durationMillis = 450),
        label = "fillRatio"
    )

    var showCustomWaterDialog by remember { mutableStateOf(false) }

    // Fill Gradient & Status text logic matching index.html
    val (fillGradient, statusText) = remember(pct, water) {
        when {
            pct < 40 -> Pair(
                Brush.horizontalGradient(listOf(Color(0xFFEF4444), Color(0xFFF97316))),
                if (water == 0) "Czas zacząć się nawadniać!" else "Dobry start, pij dalej!"
            )
            pct < 80 -> Pair(
                Brush.horizontalGradient(listOf(Color(0xFFF59E0B), Color(0xFFEAB308))),
                "Świetnie Ci idzie, tak trzymaj!"
            )
            pct < 100 -> Pair(
                Brush.horizontalGradient(listOf(Color(0xFF0EA5E9), Color(0xFF06B6D4))),
                "Już prawie osiągnąłeś dzienny cel!"
            )
            else -> Pair(
                Brush.horizontalGradient(listOf(Color(0xFF10B981), Color(0xFF22C55E))),
                "Cel osiągnięty! Świetna robota!"
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 14.dp, top = 14.dp, end = 14.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Bilans Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 130.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF1E293B))
                .shadow(elevation = 6.dp, shape = RoundedCornerShape(22.dp))
        ) {
            // Animated Fill layer
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction = animatedFillRatio)
                    .background(fillGradient)
            )

            // Content layer
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "DZISIEJSZY BILANS",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.92f),
                        letterSpacing = 0.5.sp
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.32f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "$pct% celu",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "$water",
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        lineHeight = 42.sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "/ $dailyGoal ml",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = statusText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.95f),
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "Zmień cel ⚙️",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.95f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.28f))
                            .clickable { onOpenRemindersModal() }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Water Add Buttons Row (250ml, 500ml, Własna)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // +250 ml
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF0EA5E9), Color(0xFF0284C7))
                        )
                    )
                    .clickable { onAddWater(250) }
                    .padding(vertical = 20.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = "🥛", fontSize = 26.sp)
                    Text(text = "+ 250 ml", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text(text = "Szklanka", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.88f))
                }
            }

            // +500 ml
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF2563EB), Color(0xFF1D4ED8))
                        )
                    )
                    .clickable { onAddWater(500) }
                    .padding(vertical = 20.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = "🧴", fontSize = 26.sp)
                    Text(text = "+ 500 ml", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text(text = "Butelka", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.88f))
                }
            }

            // + Własna
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF7C3AED), Color(0xFF6D28D9))
                        )
                    )
                    .clickable { showCustomWaterDialog = true }
                    .padding(vertical = 20.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = "✏️", fontSize = 26.sp)
                    Text(text = "+ Własna", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text(text = "Inna ilość", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.88f))
                }
            }
        }

        // Subtract Buttons Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val isSubDisabled = water <= 0

            Button(
                onClick = { onAddWater(-250) },
                enabled = !isSubDisabled,
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.error,
                    disabledContainerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f),
                    disabledContentColor = MaterialTheme.colorScheme.error.copy(alpha = 0.4f)
                )
            ) {
                Text(text = "− 250 ml", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = { onAddWater(-500) },
                enabled = !isSubDisabled,
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.error,
                    disabledContainerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f),
                    disabledContentColor = MaterialTheme.colorScheme.error.copy(alpha = 0.4f)
                )
            ) {
                Text(text = "− 500 ml", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Supplements Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Wit D
            val isVitDActive = todayLog.vitD
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (isVitDActive) VitDBgLight else MaterialTheme.colorScheme.surface
                    )
                    .border(
                        width = 1.dp,
                        color = if (isVitDActive) VitDColor else MaterialTheme.colorScheme.outline,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clickable { onToggleVitD() }
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.background),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "☀️", fontSize = 16.sp)
                        }
                        Text(
                            text = "Wit. D",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(if (isVitDActive) VitDColor else Color.Transparent)
                            .border(
                                width = 2.dp,
                                color = if (isVitDActive) VitDColor else MaterialTheme.colorScheme.outline,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isVitDActive) {
                            Text(text = "✓", fontSize = 12.sp, fontWeight = FontWeight.Black, color = Color.White)
                        }
                    }
                }
            }

            // Magnez
            val isMgActive = todayLog.magnez
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (isMgActive) MgBgLight else MaterialTheme.colorScheme.surface
                    )
                    .border(
                        width = 1.dp,
                        color = if (isMgActive) MgColor else MaterialTheme.colorScheme.outline,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clickable { onToggleMagnez() }
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.background),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "⚡", fontSize = 16.sp)
                        }
                        Text(
                            text = "Magnez",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(if (isMgActive) MgColor else Color.Transparent)
                            .border(
                                width = 2.dp,
                                color = if (isMgActive) MgColor else MaterialTheme.colorScheme.outline,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isMgActive) {
                            Text(text = "✓", fontSize = 12.sp, fontWeight = FontWeight.Black, color = Color.White)
                        }
                    }
                }
            }
        }

        // Undo Button
        OutlinedButton(
            onClick = { onUndo() },
            enabled = lastActions.isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(text = "↩ Cofnij ostatnie", fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }

        // Reminder Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenRemindersModal() },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "🔔 Przypomnienia o wodzie",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (reminderSettings.enabled) {
                            "Co ${reminderSettings.intervalMinutes} min (${reminderSettings.startTime}–${reminderSettings.endTime})"
                        } else {
                            "Wyłączone — dotknij, aby ustawić"
                        },
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                Text(
                    text = "›",
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (showCustomWaterDialog) {
        CustomWaterDialog(
            onDismiss = { showCustomWaterDialog = false },
            onConfirm = { amount ->
                onAddWater(amount)
                showCustomWaterDialog = false
            }
        )
    }
}

@Composable
fun CustomWaterDialog(
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var amountText by remember { mutableStateOf("300") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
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
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Własna pojemność wody",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "Wprowadź ilość wypitej wody w mililitrach (ml):",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        errorMessage = null
                    },
                    singleLine = true,
                    label = { Text("Pojemność (ml)") },
                    isError = errorMessage != null,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                errorMessage?.let {
                    Text(
                        text = it,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }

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
                            val parsed = amountText.toIntOrNull()
                            if (parsed == null || parsed <= 0) {
                                errorMessage = "Wprowadź prawidłową liczbę > 0"
                            } else if (parsed > 10000) {
                                errorMessage = "Za duża wartość (maks. 10000 ml)"
                            } else {
                                onConfirm(parsed)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = "Dodaj", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
