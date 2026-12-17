package com.poetmari.wave.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.poetmari.wave.data.QuizMode
import com.poetmari.wave.data.QuizResult
import com.poetmari.wave.data.QuizScope
import com.poetmari.wave.data.WaveState
import com.poetmari.wave.ui.ActiveQuizUiState
import com.poetmari.wave.ui.components.FlagSvgImage
import com.poetmari.wave.util.ShareResultHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizSetupScreen(
    state: WaveState,
    onBack: () -> Unit,
    onToggleAutoNext: () -> Unit,
    onToggleShowSvg: (Boolean) -> Unit,
    onStartQuiz: (QuizMode, QuizScope, Int) -> Unit
) {
    var selectedMode by remember { mutableStateOf(QuizMode.MC) }
    var selectedScope by remember { mutableStateOf(QuizScope.ALL) }
    var selectedCount by remember { mutableIntStateOf(10) }

    val continentDrills = listOf(
        QuizScope.AFRICA to "Africa",
        QuizScope.ASIA to "Asia",
        QuizScope.EUROPE to "Europe",
        QuizScope.NORTH_AMERICA to "North America",
        QuizScope.SOUTH_AMERICA to "South America",
        QuizScope.OCEANIA to "Oceania",
        QuizScope.ALL to "Entire World"
    )

    val familyDrills = listOf(
        QuizScope.FAM_NORDIC to "Nordic Crosses",
        QuizScope.FAM_PAN_ARAB to "Pan-Arab",
        QuizScope.FAM_PAN_AFRICAN to "Pan-African",
        QuizScope.FAM_GRAN_COLOMBIA to "Gran Colombia",
        QuizScope.FAM_BYR to "Blue-Yellow-Red",
        QuizScope.FAM_SLAVIC to "Slavic"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quiz Setup", modifier = Modifier.semantics { heading() }) },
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
            Text(
                "Quick Continent Drills",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.semantics { heading() }
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                continentDrills.forEach { (scope, label) ->
                    Button(onClick = { onStartQuiz(selectedMode, scope, selectedCount) }) {
                        Text(label)
                    }
                }
            }

            Text(
                "Quick Practice Modes",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.semantics { heading() }
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AssistChip(
                    onClick = { onStartQuiz(QuizMode.MC, QuizScope.SMART, 5) },
                    label = { Text("Smart Review (5)") }
                )
                AssistChip(
                    onClick = { onStartQuiz(QuizMode.MC, QuizScope.TRICKY, selectedCount) },
                    label = { Text("Look-Alikes") }
                )
                AssistChip(
                    onClick = { onStartQuiz(QuizMode.MC, QuizScope.BOOKMARKED, selectedCount) },
                    label = { Text("Bookmarked") }
                )
                AssistChip(
                    onClick = { onStartQuiz(QuizMode.ENDLESS, QuizScope.ALL, 253) },
                    label = { Text("Endless Streak") }
                )
                AssistChip(
                    onClick = { onStartQuiz(QuizMode.LIE, QuizScope.ALL, selectedCount) },
                    label = { Text("Spot the Error") }
                )
                AssistChip(
                    onClick = { onStartQuiz(QuizMode.CHAIN, QuizScope.ALL, selectedCount) },
                    label = { Text("Flag Chain") }
                )
            }

            Text(
                "Flag Family Drills",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.semantics { heading() }
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                familyDrills.forEach { (scope, label) ->
                    AssistChip(
                        onClick = { onStartQuiz(selectedMode, scope, selectedCount) },
                        label = { Text(label) }
                    )
                }
            }

            Text(
                "Configure Custom Quiz",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.semantics { heading() }
            )
            QuizMode.entries.forEach { mode ->
                val isSelected = selectedMode == mode
                Card(
                    onClick = { selectedMode = mode },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { stateDescription = if (isSelected) "Selected" else "Not selected" }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(mode.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(
                            mode.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            CompactDropdown(
                label = "Flag Pool / Scope",
                selected = selectedScope.label,
                options = QuizScope.entries.map { it.label },
                onSelect = { label ->
                    selectedScope = QuizScope.entries.find { it.label == label } ?: QuizScope.ALL
                }
            )

            if (selectedMode != QuizMode.ENDLESS) {
                Text("Questions per Round", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(5, 10, 15, 20, 30).forEach { cnt ->
                        FilterChip(
                            selected = selectedCount == cnt,
                            onClick = { selectedCount = cnt },
                            label = { Text("$cnt") }
                        )
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Auto-Next on Correct", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            Text("Automatically advance after a right answer", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = state.settings.autoAdvanceCorrect, onCheckedChange = { onToggleAutoNext() })
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Show Visual Flag During Quiz", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            Text("Display native SVG vector flag when applicable", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = state.settings.showSvgInQuiz, onCheckedChange = onToggleShowSvg)
                    }
                }
            }

            Button(
                onClick = { onStartQuiz(selectedMode, selectedScope, selectedCount) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Practice Selected Set")
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    quizState: ActiveQuizUiState,
    appState: WaveState,
    onSelectOption: (String) -> Unit,
    onTypedChange: (String) -> Unit,
    onSubmitTyped: () -> Unit,
    onRevealHint: () -> Unit,
    onToggleExpandPrompt: () -> Unit,
    onToggleAutoNext: () -> Unit,
    onReadAloud: (String) -> Unit,
    onNext: () -> Unit,
    onAbandon: () -> Unit
) {
    var showLeaveDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = quizState.inProgress) {
        showLeaveDialog = true
    }

    if (showLeaveDialog) {
        val totalStr = if (quizState.mode == QuizMode.ENDLESS) "Endless" else "${quizState.questions.size}"
        AlertDialog(
            onDismissRequest = { showLeaveDialog = false },
            title = { Text("Leave Current Quiz?") },
            text = { Text("You are on question ${quizState.currentIndex + 1} of $totalStr. Leaving will end this round.") },
            confirmButton = {
                TextButton(onClick = {
                    showLeaveDialog = false
                    onAbandon()
                }) { Text("Leave Quiz") }
            },
            dismissButton = {
                TextButton(onClick = { showLeaveDialog = false }) { Text("Stay in Quiz") }
            }
        )
    }

    val q = quizState.currentQuestion ?: return
    val progress = if (quizState.questions.isEmpty()) 0f else (quizState.currentIndex + 1f) / quizState.questions.size.toFloat()
    val useConcise = appState.settings.concise && !quizState.showExpandedPrompt
    val displayPrompt = if (useConcise) q.concisePrompt else q.prompt

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (quizState.mode == QuizMode.ENDLESS) {
                            "Streak: ${quizState.roundStreak} • Score: ${quizState.correctCount}"
                        } else {
                            "Q ${quizState.currentIndex + 1}/${quizState.questions.size} • Score: ${quizState.correctCount}"
                        },
                        modifier = Modifier.semantics { heading() }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { showLeaveDialog = true }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back and leave quiz")
                    }
                },
                actions = {
                    FilterChip(
                        selected = appState.settings.autoAdvanceCorrect,
                        onClick = onToggleAutoNext,
                        label = { Text(if (appState.settings.autoAdvanceCorrect) "Auto: On" else "Auto: Off") },
                        modifier = Modifier.padding(end = 8.dp)
                    )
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
            if (quizState.mode != QuizMode.ENDLESS) {
                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
            }

            if (quizState.mode == QuizMode.CHAIN && q.chainPreviousFlag != null) {
                Text(
                    "Linked from: ${q.chainPreviousFlag.name}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                if (appState.settings.showSvgInQuiz) {
                    FlagSvgImage(
                        svgAsset = q.chainPreviousFlag.svgAsset,
                        contentDescription = "Previous chain flag: ${q.chainPreviousFlag.name}",
                        cornerRadius = 10.dp
                    )
                }
            } else if (appState.settings.showSvgInQuiz && quizState.mode in listOf(QuizMode.MC, QuizMode.ENDLESS, QuizMode.TYPE, QuizMode.LIE)) {
                FlagSvgImage(
                    svgAsset = q.flag.svgAsset,
                    contentDescription = if (quizState.isAnswered) "Flag of ${q.flag.name}" else "Mystery flag graphic",
                    cornerRadius = 10.dp
                )
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite },
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = quizState.mode.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = displayPrompt,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(onClick = { onReadAloud(displayPrompt) }) {
                    Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.padding(end = 6.dp))
                    Text("Read Description")
                }
                if (!quizState.isAnswered && quizState.hintLevel < 2) {
                    OutlinedButton(onClick = onRevealHint) {
                        Icon(Icons.Rounded.Lightbulb, contentDescription = null, modifier = Modifier.padding(end = 6.dp))
                        Text("Show Hint (${quizState.hintLevel + 1}/2)")
                    }
                }
                if (appState.settings.concise && q.concisePrompt != q.prompt) {
                    OutlinedButton(onClick = onToggleExpandPrompt) {
                        Text(if (quizState.showExpandedPrompt) "Concise" else "Full Description")
                    }
                }
            }

            if (quizState.hintLevel >= 1) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { liveRegion = LiveRegionMode.Polite }
                ) {
                    Text(
                        "Hint 1: ${q.hint1}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
            if (quizState.hintLevel >= 2) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { liveRegion = LiveRegionMode.Polite }
                ) {
                    Text(
                        "Hint 2: ${q.hint2}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (q.mode == QuizMode.TYPE) {
                OutlinedTextField(
                    value = quizState.typedAnswer,
                    onValueChange = onTypedChange,
                    label = { Text("Type country or territory name") },
                    singleLine = true,
                    enabled = !quizState.isAnswered,
                    modifier = Modifier.fillMaxWidth()
                )
                if (!quizState.isAnswered) {
                    Button(onClick = onSubmitTyped, modifier = Modifier.fillMaxWidth()) {
                        Text("Submit Answer")
                    }
                }
            } else {
                q.options.forEach { option ->
                    val isSelected = quizState.selectedOptionId == option.id
                    val isCorrectOpt = option.id == q.correctOptionId
                    val colors = when {
                        quizState.isAnswered && isCorrectOpt -> ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                        quizState.isAnswered && isSelected && !isCorrectOpt -> ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                        else -> ButtonDefaults.outlinedButtonColors()
                    }
                    OutlinedButton(
                        onClick = { onSelectOption(option.id) },
                        enabled = !quizState.isAnswered,
                        colors = colors,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(option.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            if (option.sublabel.isNotBlank() && (quizState.isAnswered || q.mode == QuizMode.LIE)) {
                                Text(option.sublabel, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            if (quizState.isAnswered) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (quizState.isLastCorrect) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.errorContainer
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { liveRegion = LiveRegionMode.Polite }
                ) {
                    Text(
                        text = quizState.feedbackText,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(14.dp)
                    )
                }
                Button(
                    onClick = onNext,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (quizState.mode == QuizMode.ENDLESS && !quizState.isLastCorrect) "See Results"
                        else if (quizState.currentIndex + 1 >= quizState.questions.size) "Finish Round"
                        else "Next Question"
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizResultScreen(
    result: QuizResult,
    onQuizMissed: (List<String>) -> Unit,
    onPlayAgain: () -> Unit,
    onBackHome: () -> Unit
) {
    val context = LocalContext.current
    val stars = "★".repeat(result.stars) + "☆".repeat((5 - result.stars).coerceAtLeast(0))

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quiz Result", modifier = Modifier.semantics { heading() }) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(stars, style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary)
            Text(
                "${result.accuracyPercent}%",
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                if (result.isPerfect) "Perfect Round! Victory fanfare played." else "Round Complete",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Mode: ${result.mode.label}")
                    Text("Scope: ${result.scopeLabel}")
                    Text("Score: ${result.correctCount} / ${result.totalQuestions}")
                    Text("Time: ${result.elapsedSeconds}s")
                    Text("Best Round Streak: ${result.bestStreakInRound}")
                }
            }

            if (result.missedFlagIds.isNotEmpty()) {
                Button(
                    onClick = { onQuizMissed(result.missedFlagIds) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Quiz Missed Flags Now (${result.missedFlagIds.size})")
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { ShareResultHelper.copyResultToClipboard(context, result) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.padding(end = 6.dp))
                    Text("Copy")
                }
                OutlinedButton(
                    onClick = { ShareResultHelper.shareResultPng(context, result) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.padding(end = 6.dp))
                    Text("Share PNG")
                }
            }

            Button(onClick = onPlayAgain, modifier = Modifier.fillMaxWidth()) {
                Text("New Quiz Setup")
            }
            OutlinedButton(onClick = onBackHome, modifier = Modifier.fillMaxWidth()) {
                Text("Back to Home")
            }
        }
    }
}
