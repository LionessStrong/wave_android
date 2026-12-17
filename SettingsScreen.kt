package com.poetmari.wave.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.poetmari.wave.data.AppSettings
import com.poetmari.wave.data.AppThemeMode
import com.poetmari.wave.data.WaveState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: WaveState,
    onBack: () -> Unit,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onExportJson: () -> String,
    onImportJson: (String) -> Boolean,
    onResetProgress: () -> Unit
) {
    val context = LocalContext.current
    var showResetDialog by remember { mutableStateOf(false) }
    var backupText by remember { mutableStateOf("") }
    var backupMsg by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(onExportJson().toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                backupMsg = "Saved wave-progress.json backup."
            }.onFailure {
                backupMsg = "Could not save backup file."
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
            }.onSuccess { content ->
                val ok = onImportJson(content)
                backupMsg = if (ok) "Backup file imported successfully." else "Invalid JSON backup file."
            }.onFailure {
                backupMsg = "Could not read backup file."
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset All Progress?") },
            text = { Text("This clears mastery, quiz history, missed flags, bookmarks, memory tips, and achievements. Settings stay intact.") },
            confirmButton = {
                TextButton(onClick = {
                    showResetDialog = false
                    onResetProgress()
                }) { Text("Yes, Reset Progress") }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancel") }
            }
        )
    }

    val currentTheme = AppThemeMode.fromId(state.settings.theme)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings & Backup", modifier = Modifier.semantics { heading() }) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CompactDropdown(
                label = "Theme",
                selected = currentTheme.label,
                options = AppThemeMode.entries.map { it.label }
            ) { label ->
                val mode = AppThemeMode.entries.find { it.label == label } ?: AppThemeMode.SYSTEM
                onUpdateSettings { it.copy(theme = mode.id) }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ToggleRow(
                        title = "Concise Quiz Prompts",
                        subtitle = "Show short summaries first with a Full Description button",
                        checked = state.settings.concise
                    ) { v -> onUpdateSettings { it.copy(concise = v) } }

                    ToggleRow(
                        title = "Audio Chimes & Fanfare",
                        subtitle = "Play answer tones and the ~4.7s victory fanfare on 100%",
                        checked = state.settings.audio
                    ) { v -> onUpdateSettings { it.copy(audio = v) } }

                    ToggleRow(
                        title = "Mobile Vibration Feedback",
                        subtitle = "Haptic pulse on right, wrong, finish, and fanfare",
                        checked = state.settings.haptics
                    ) { v -> onUpdateSettings { it.copy(haptics = v) } }

                    ToggleRow(
                        title = "Show Visual Flag During Quiz",
                        subtitle = "Display native vector SVGs inside quiz questions",
                        checked = state.settings.showSvgInQuiz
                    ) { v -> onUpdateSettings { it.copy(showSvgInQuiz = v) } }

                    ToggleRow(
                        title = "Auto-Next on Correct",
                        subtitle = "Advance automatically after answering correctly",
                        checked = state.settings.autoAdvanceCorrect
                    ) { v -> onUpdateSettings { it.copy(autoAdvanceCorrect = v) } }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Backup & Restore (wave-progress.json)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.semantics { heading() }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { exportLauncher.launch("wave-progress.json") },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Save File")
                        }
                        OutlinedButton(
                            onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Open File")
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                backupText = onExportJson()
                                backupMsg = "Exported JSON to text field below."
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Show JSON")
                        }
                        OutlinedButton(
                            onClick = {
                                val ok = onImportJson(backupText)
                                backupMsg = if (ok) "Imported successfully." else "Invalid JSON backup."
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Import Text")
                        }
                    }
                    OutlinedTextField(
                        value = backupText,
                        onValueChange = { backupText = it },
                        label = { Text("Backup JSON") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 8
                    )
                    backupMsg?.let {
                        Text(
                            it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = { showResetDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Reset All Progress")
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
