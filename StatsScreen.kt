package com.poetmari.wave.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.poetmari.wave.data.ACHIEVEMENTS_LIST
import com.poetmari.wave.data.FlagItem
import com.poetmari.wave.data.WaveState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    allFlags: List<FlagItem>,
    state: WaveState,
    onBack: () -> Unit,
    onSelectFlag: (String) -> Unit,
    onQuizMissed: (List<String>) -> Unit
) {
    val masteredSet = state.mastered.toSet()
    val byContinent = remember(allFlags) { allFlags.groupBy { it.continent }.toSortedMap() }
    val missedFlags = remember(allFlags, state.missed) {
        val mSet = state.missed.toSet()
        allFlags.filter { it.id in mSet }.sortedBy { it.name }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Stats & Achievements", modifier = Modifier.semantics { heading() }) },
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
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Overall Progress", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Mastered: ${state.mastered.size} / ${allFlags.size}")
                    Text("Accuracy: ${state.accuracyPercent}% (${state.totalCorrect} / ${state.totalAnswered})")
                    Text("Current Streak: ${state.streak} • Best Streak: ${state.bestStreak}")
                    Text("Best Endless Streak: ${state.quizStats.bestEndless}")
                }
            }

            Text("Continent Mastery", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    byContinent.forEach { (continent, list) ->
                        val count = list.count { it.id in masteredSet }
                        val ratio = if (list.isEmpty()) 0f else count.toFloat() / list.size.toFloat()
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(continent, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                Text("$count / ${list.size}", style = MaterialTheme.typography.bodySmall)
                            }
                            LinearProgressIndicator(progress = { ratio }, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            }

            Text("Achievements (${state.achievements.size} / ${ACHIEVEMENTS_LIST.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
            ACHIEVEMENTS_LIST.forEach { ach ->
                val unlocked = ach.id in state.achievements
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = if (unlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                            contentDescription = if (unlocked) "Unlocked" else "Locked",
                            tint = if (unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Column {
                            Text(ach.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(ach.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            Text("Missed Flags (${missedFlags.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
            if (missedFlags.isEmpty()) {
                Text("No missed flags right now.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Button(
                    onClick = { onQuizMissed(missedFlags.map { it.id }) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Quiz Missed Flags Now")
                }
                missedFlags.forEach { flag ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectFlag(flag.id) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(flag.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            Text(flag.continent, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}
