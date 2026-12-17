package com.poetmari.wave.ui.screens

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.poetmari.wave.data.COMPARE_PRESETS
import com.poetmari.wave.data.FlagItem
import com.poetmari.wave.data.QuizEngine
import com.poetmari.wave.ui.components.FlagSvgImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompareScreen(
    allFlags: List<FlagItem>,
    onBack: () -> Unit,
    onReadAloud: (String) -> Unit
) {
    val sortedNames = remember(allFlags) { allFlags.sortedBy { it.name } }
    var idA by remember { mutableStateOf("chad") }
    var idB by remember { mutableStateOf("romania") }

    val flagA = sortedNames.find { it.id == idA } ?: sortedNames.firstOrNull()
    val flagB = sortedNames.find { it.id == idB } ?: sortedNames.getOrNull(1) ?: flagA

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Compare Two Flags", modifier = Modifier.semantics { heading() }) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (flagA == null || flagB == null) return@Scaffold
        val shared = remember(flagA.id, flagB.id) { QuizEngine.sharedTraits(flagA, flagB) }
        val comparisonSpeech = buildString {
            append("Comparing ${flagA.name} and ${flagB.name}. ")
            if (shared.isNotEmpty()) append("Shared traits: ${shared.joinToString(", ")}. ")
            append("${flagA.name}: ${flagA.detailedDescription} ")
            append("${flagB.name}: ${flagB.detailedDescription}")
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Quick Presets", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                COMPARE_PRESETS.forEach { (a, b, label) ->
                    AssistChip(
                        onClick = { idA = a; idB = b },
                        label = { Text(label) }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CompactDropdown(
                    label = "Flag A",
                    selected = flagA.name,
                    options = sortedNames.map { it.name },
                    modifier = Modifier.weight(1f)
                ) { picked ->
                    sortedNames.find { it.name == picked }?.let { idA = it.id }
                }
                CompactDropdown(
                    label = "Flag B",
                    selected = flagB.name,
                    options = sortedNames.map { it.name },
                    modifier = Modifier.weight(1f)
                ) { picked ->
                    sortedNames.find { it.name == picked }?.let { idB = it.id }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    FlagSvgImage(flagA.svgAsset, "Flag of ${flagA.name}")
                    Text(flagA.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("${flagA.pattern} • ${flagA.ratio}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    FlagSvgImage(flagB.svgAsset, "Flag of ${flagB.name}")
                    Text(flagB.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("${flagB.pattern} • ${flagB.ratio}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Button(onClick = { onReadAloud(comparisonSpeech) }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.padding(end = 6.dp))
                Text("Read Comparison Aloud")
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Shared Traits", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    if (shared.isEmpty()) {
                        Text("No obvious shared traits detected.", style = MaterialTheme.typography.bodyMedium)
                    } else {
                        shared.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(flagA.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(flagA.detailedDescription, style = MaterialTheme.typography.bodyMedium)
                    if (flagA.lookAlikeNote.isNotBlank()) {
                        Text("Tip: ${flagA.lookAlikeNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(flagB.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(flagB.detailedDescription, style = MaterialTheme.typography.bodyMedium)
                    if (flagB.lookAlikeNote.isNotBlank()) {
                        Text("Tip: ${flagB.lookAlikeNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}
