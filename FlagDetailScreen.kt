package com.poetmari.wave.ui.screens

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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.poetmari.wave.data.FlagItem
import com.poetmari.wave.data.WaveState
import com.poetmari.wave.ui.components.FlagSvgImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlagDetailScreen(
    flag: FlagItem,
    state: WaveState,
    hasPrev: Boolean,
    hasNext: Boolean,
    onBack: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleMastered: () -> Unit,
    onSaveTip: (String) -> Unit,
    onReadAloud: (String) -> Unit
) {
    val isMastered = flag.id in state.mastered
    val isBookmarked = flag.id in state.bookmarks
    val history = state.history[flag.id]
    var tipText by remember(flag.id, state.notes[flag.id]) {
        mutableStateOf(state.notes[flag.id].orEmpty())
    }

    val readOutText = buildString {
        append("${flag.name}. ${flag.category} in ${flag.continent}. ")
        if (flag.capital.isNotBlank()) append("Capital: ${flag.capital}. ")
        append("Pattern: ${flag.pattern}. Ratio: ${flag.ratio}. ")
        append("${flag.detailedDescription} ")
        if (flag.symbolism.isNotBlank()) append("Symbolism: ${flag.symbolism} ")
        if (flag.lookAlikeNote.isNotBlank()) append("Look-alike tip: ${flag.lookAlikeNote}")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        flag.name,
                        modifier = Modifier.semantics { heading() }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { onReadAloud(readOutText) }) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = "Read Aloud")
                    }
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = if (isBookmarked) "Remove Bookmark" else "Bookmark"
                        )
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
            FlagSvgImage(
                svgAsset = flag.svgAsset,
                contentDescription = "Flat vector flag of ${flag.name}: ${flag.shortSummary}",
                cornerRadius = 12.dp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onToggleMastered,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        if (isMastered) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 6.dp)
                    )
                    Text(if (isMastered) "Mastered" else "Mark Mastered")
                }
                OutlinedButton(
                    onClick = { onReadAloud(readOutText) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Rounded.VolumeUp,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 6.dp)
                    )
                    Text("Read Aloud")
                }
            }

            InfoCard(
                title = "Metadata",
                body = buildString {
                    appendLine("Category: ${flag.category}")
                    appendLine("Continent: ${flag.continent}")
                    if (flag.capital.isNotBlank()) appendLine("Capital: ${flag.capital}")
                    appendLine("Pattern: ${flag.pattern}")
                    appendLine("Ratio: ${flag.ratio}")
                    if (flag.trickyGroup.isNotBlank()) append("Look-alike Group: ${flag.trickyGroup}")
                }.trim()
            )

            if (flag.shortSummary.isNotBlank()) {
                InfoCard("Quick Overview", flag.shortSummary)
            }
            InfoCard("Full Geometric Description", flag.detailedDescription)
            if (flag.symbolism.isNotBlank()) {
                InfoCard("Symbolism", flag.symbolism)
            }
            if (flag.lookAlikeNote.isNotBlank()) {
                InfoCard("Look-Alike Tip", flag.lookAlikeNote)
            }

            if (flag.variant != null) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = flag.variant.heading.ifBlank { "Variant Flag" },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.semantics { heading() }
                        )
                        if (flag.variant.svgAsset.isNotBlank()) {
                            FlagSvgImage(
                                svgAsset = flag.variant.svgAsset,
                                contentDescription = "${flag.name} variant: ${flag.variant.heading}",
                                cornerRadius = 10.dp
                            )
                        }
                        Text(
                            text = flag.variant.description,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "My Memory Tip",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.semantics { heading() }
                    )
                    OutlinedTextField(
                        value = tipText,
                        onValueChange = { tipText = it },
                        placeholder = { Text("Add a personal clue for quizzes & Hint 2") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                    Button(onClick = { onSaveTip(tipText) }) {
                        Text("Save Memory Tip")
                    }
                }
            }

            val recordText = if (history == null || history.total == 0) {
                "Not quizzed yet. Answer correctly once in a quiz to mark this flag as mastered."
            } else {
                "Correct: ${history.correct} • Wrong: ${history.wrong} • Accuracy: ${history.accuracy.toInt()}%"
            }
            InfoCard("Quiz Record", recordText)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onPrev,
                    enabled = hasPrev,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                    Text("Previous", modifier = Modifier.padding(start = 6.dp))
                }
                OutlinedButton(
                    onClick = onNext,
                    enabled = hasNext,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Next", modifier = Modifier.padding(end = 6.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun InfoCard(title: String, body: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
