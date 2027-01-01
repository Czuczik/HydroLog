package com.example.hydrolog

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.hydrolog.reminder.NotificationHelper
import com.example.hydrolog.ui.MainViewModel
import com.example.hydrolog.ui.dialogs.ReminderDialog
import com.example.hydrolog.ui.screens.HistoryScreen
import com.example.hydrolog.ui.screens.TodayScreen
import com.example.hydrolog.ui.theme.HydroLogTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val themeMode by viewModel.themeMode.collectAsState()
            val isDarkTheme = when (themeMode) {
                "dark" -> true
                else -> false
            }

            HydroLogTheme(isDarkTheme = isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainAppContent(viewModel = viewModel, isDarkTheme = isDarkTheme)
                }
            }
        }
    }
}

@Composable
fun MainAppContent(viewModel: MainViewModel, isDarkTheme: Boolean) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val todayLog by viewModel.todayLog.collectAsState()
    val historyLogs by viewModel.historyLogs.collectAsState()
    val lastActions by viewModel.lastActions.collectAsState()
    val reminderSettings by viewModel.reminderSettings.collectAsState()
    val chartRange by viewModel.chartRange.collectAsState()
    val toastMessage by viewModel.toastMessage.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Today, 1 = History
    var showReminderModal by remember { mutableStateOf(false) }

    // Notification Permission Launcher (Android 13+)
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (!isGranted) {
                Toast.makeText(context, "Uprawnienie do powiadomień nie zostało przyznane.", Toast.LENGTH_SHORT).show()
            }
        }
    )

    // JSON Export Launcher
    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
        onResult = { uri ->
            if (uri != null) {
                scope.launch {
                    val jsonStr = viewModel.exportDataJson()
                    context.contentResolver.openOutputStream(uri)?.use { os ->
                        os.write(jsonStr.toByteArray())
                    }
                    Toast.makeText(context, "Dane zostały wyeksportowane.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    )

    // JSON Import Launcher
    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri ->
            if (uri != null) {
                try {
                    val jsonStr = context.contentResolver.openInputStream(uri)?.use { isStream ->
                        isStream.bufferedReader().readText()
                    }
                    if (!jsonStr.isNullOrEmpty()) {
                        viewModel.importDataJson(jsonStr) { success ->
                            if (success) {
                                Toast.makeText(context, "Dane zostały zaimportowane.", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Nieprawidłowy plik JSON.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, "Błąd odczytu pliku.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 70.dp)
                .statusBarsPadding()
        ) {
            // Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Brand
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFF0EA5E9), Color(0xFF2563EB))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "💧", fontSize = 20.sp)
                    }

                    Column {
                        Text(
                            text = "HydroLog",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onBackground,
                            letterSpacing = (-0.3).sp
                        )
                        Text(
                            text = viewModel.getFormattedDateString(),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Header Action Buttons
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Reminders Button
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                            .clickable { showReminderModal = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🔔", fontSize = 18.sp)
                    }

                    // Theme Toggle Button
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                            .clickable { viewModel.toggleTheme() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = if (isDarkTheme) "☀️" else "🌙", fontSize = 18.sp)
                    }
                }
            }

            // Main Screen Container
            Box(modifier = Modifier.weight(1f)) {
                if (selectedTab == 0) {
                    TodayScreen(
                        todayLog = todayLog,
                        lastActions = lastActions,
                        reminderSettings = reminderSettings,
                        onAddWater = { amount -> viewModel.addWater(amount) },
                        onToggleVitD = { viewModel.toggleVitD() },
                        onToggleMagnez = { viewModel.toggleMagnez() },
                        onUndo = { viewModel.undoLastAction() },
                        onOpenRemindersModal = { showReminderModal = true }
                    )
                } else {
                    HistoryScreen(
                        historyLogs = historyLogs,
                        chartRange = chartRange,
                        reminderSettings = reminderSettings,
                        onSetChartRange = { range -> viewModel.setChartRange(range) },
                        onExportJson = {
                            val defaultFileName = "hydrolog-historia-${viewModel.getTodayDateKey()}.json"
                            exportJsonLauncher.launch(defaultFileName)
                        },
                        onImportJson = {
                            importJsonLauncher.launch("application/json")
                        },
                        onClearHistory = {
                            viewModel.clearAllHistory()
                            Toast.makeText(context, "Historia została wyczyszczona.", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }

        // Bottom Navigation Bar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.95f))
                .border(width = 1.dp, color = MaterialTheme.colorScheme.outline)
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Nav Button Today
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (selectedTab == 0) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else Color.Transparent
                        )
                        .clickable { selectedTab = 0 }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(text = "💧", fontSize = 18.sp)
                        Text(
                            text = "Dziś",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedTab == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Nav Button History
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (selectedTab == 1) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else Color.Transparent
                        )
                        .clickable { selectedTab = 1 }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(text = "📊", fontSize = 18.sp)
                        Text(
                            text = "Historia",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedTab == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Reminder Modal Dialog
        if (showReminderModal) {
            ReminderDialog(
                initialSettings = reminderSettings,
                onDismiss = { showReminderModal = false },
                onSave = { newSettings ->
                    if (newSettings.enabled) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            val alarmManager = context.getSystemService(android.content.Context.ALARM_SERVICE) as? android.app.AlarmManager
                            if (alarmManager != null && !alarmManager.canScheduleExactAlarms()) {
                                try {
                                    val intent = android.content.Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, android.net.Uri.parse("package:${context.packageName}"))
                                    context.startActivity(intent)
                                } catch (_: Exception) {}
                            }
                        }
                    }
                    viewModel.saveReminders(newSettings)
                    showReminderModal = false
                },
                onTestReminder = {
                    NotificationHelper.playTestSound(context, reminderSettings.soundType)
                    NotificationHelper.showWaterNotification(context, reminderSettings.soundEnabled, reminderSettings.soundType)
                    viewModel.showToast("Testowe powiadomienie zostało wysłane!")
                }
            )
        }

        // Toast Banner overlay
        toastMessage?.let { msg ->
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF0F172A),
                    contentColor = Color.White,
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(text = msg, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Button(
                            onClick = { viewModel.clearToast() },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(text = "OK", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
