package com.poetmari.wave.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.poetmari.wave.ui.screens.CompareScreen
import com.poetmari.wave.ui.screens.FlagDetailScreen
import com.poetmari.wave.ui.screens.HomeScreen
import com.poetmari.wave.ui.screens.QuizResultScreen
import com.poetmari.wave.ui.screens.QuizScreen
import com.poetmari.wave.ui.screens.QuizSetupScreen
import com.poetmari.wave.ui.screens.SettingsScreen
import com.poetmari.wave.ui.screens.StatsScreen
import com.poetmari.wave.ui.screens.StudyScreen

private data class BottomTab(val route: String, val label: String, val icon: ImageVector)

private val bottomTabs = listOf(
    BottomTab("home", "Home", Icons.Rounded.Home),
    BottomTab("study", "Study", Icons.Rounded.MenuBook),
    BottomTab("quiz_setup", "Quiz", Icons.Rounded.Quiz),
    BottomTab("compare", "Compare", Icons.Rounded.CompareArrows),
    BottomTab("stats", "Stats", Icons.Rounded.BarChart)
)

@Composable
fun WaveApp(vm: WaveViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val state by vm.state.collectAsState()
    val quizState by vm.quizState.collectAsState()
    val statusMessage by vm.statusMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var pendingTabRoute by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(statusMessage) {
        val msg = statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        vm.clearStatusMessage()
    }

    val sortedFlags = remember(vm.allFlags) { vm.allFlags.sortedBy { it.name } }
    val showBottomBar = currentRoute in bottomTabs.map { it.route }

    if (pendingTabRoute != null) {
        AlertDialog(
            onDismissRequest = { pendingTabRoute = null },
            title = { Text("Leave Current Quiz?") },
            text = { Text("Your current quiz progress will be lost if you switch tabs now.") },
            confirmButton = {
                TextButton(onClick = {
                    val dest = pendingTabRoute!!
                    pendingTabRoute = null
                    vm.abandonQuiz()
                    navController.navigate(dest) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }) { Text("Leave Quiz") }
            },
            dismissButton = {
                TextButton(onClick = { pendingTabRoute = null }) { Text("Stay in Quiz") }
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (selected) return@NavigationBarItem
                                if (currentRoute == "quiz_active" && quizState.inProgress) {
                                    pendingTabRoute = tab.route
                                } else {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { outerPadding ->
        Box(modifier = Modifier.padding(outerPadding)) {
            NavHost(navController = navController, startDestination = "home") {
                composable("home") {
                    HomeScreen(
                        totalFlags = vm.allFlags.size,
                        state = state,
                        onStudy = { navController.navigate("study") },
                        onQuiz = { navController.navigate("quiz_setup") },
                        onCompare = { navController.navigate("compare") },
                        onStats = { navController.navigate("stats") },
                        onSettings = { navController.navigate("settings") }
                    )
                }

                composable("study") {
                    StudyScreen(
                        allFlags = vm.allFlags,
                        state = state,
                        onBack = { navController.popBackStack() },
                        onSelectFlag = { id -> navController.navigate("flag/$id") }
                    )
                }

                composable(
                    route = "flag/{flagId}",
                    arguments = listOf(navArgument("flagId") { type = NavType.StringType })
                ) { entry ->
                    val flagId = entry.arguments?.getString("flagId").orEmpty()
                    val idx = sortedFlags.indexOfFirst { it.id == flagId }
                    val flag = sortedFlags.getOrNull(idx)
                    if (flag != null) {
                        FlagDetailScreen(
                            flag = flag,
                            state = state,
                            hasPrev = idx > 0,
                            hasNext = idx < sortedFlags.lastIndex,
                            onBack = { navController.popBackStack() },
                            onPrev = {
                                if (idx > 0) {
                                    navController.navigate("flag/${sortedFlags[idx - 1].id}") {
                                        popUpTo("flag/$flagId") { inclusive = true }
                                    }
                                }
                            },
                            onNext = {
                                if (idx < sortedFlags.lastIndex) {
                                    navController.navigate("flag/${sortedFlags[idx + 1].id}") {
                                        popUpTo("flag/$flagId") { inclusive = true }
                                    }
                                }
                            },
                            onToggleBookmark = { vm.toggleBookmark(flag.id) },
                            onToggleMastered = { vm.toggleManualMastered(flag.id) },
                            onSaveTip = { tip -> vm.saveMemoryTip(flag.id, tip) },
                            onReadAloud = { text -> vm.feedback.speak(text) }
                        )
                    }
                }

                composable("quiz_setup") {
                    QuizSetupScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onToggleAutoNext = { vm.toggleAutoNext() },
                        onToggleShowSvg = { show -> vm.updateSettings { it.copy(showSvgInQuiz = show) } },
                        onStartQuiz = { mode, scope, count ->
                            if (vm.startQuiz(mode, scope, count)) {
                                navController.navigate("quiz_active")
                            }
                        }
                    )
                }

                composable("quiz_active") {
                    if (quizState.isFinished && quizState.result != null) {
                        QuizResultScreen(
                            result = quizState.result!!,
                            onQuizMissed = { missedIds ->
                                if (vm.startMissedFlagsQuiz(missedIds)) {
                                    navController.navigate("quiz_active") {
                                        popUpTo("quiz_active") { inclusive = true }
                                    }
                                }
                            },
                            onPlayAgain = {
                                vm.abandonQuiz()
                                navController.popBackStack("quiz_setup", inclusive = false)
                            },
                            onBackHome = {
                                vm.abandonQuiz()
                                navController.popBackStack("home", inclusive = false)
                            }
                        )
                    } else {
                        QuizScreen(
                            quizState = quizState,
                            appState = state,
                            onSelectOption = { vm.submitOption(it) },
                            onTypedChange = { vm.updateTypedAnswer(it) },
                            onSubmitTyped = { vm.submitTypedAnswer() },
                            onRevealHint = { vm.revealNextHint() },
                            onToggleExpandPrompt = { vm.toggleExpandedPrompt() },
                            onToggleAutoNext = { vm.toggleAutoNext() },
                            onReadAloud = { text -> vm.feedback.speak(text) },
                            onNext = { vm.nextQuestion() },
                            onAbandon = {
                                vm.abandonQuiz()
                                navController.popBackStack("home", inclusive = false)
                            }
                        )
                    }
                }

                composable("compare") {
                    CompareScreen(
                        allFlags = vm.allFlags,
                        onBack = { navController.popBackStack() },
                        onReadAloud = { text -> vm.feedback.speak(text) }
                    )
                }

                composable("stats") {
                    StatsScreen(
                        allFlags = vm.allFlags,
                        state = state,
                        onBack = { navController.popBackStack() },
                        onSelectFlag = { id -> navController.navigate("flag/$id") },
                        onQuizMissed = { missedIds ->
                            if (vm.startMissedFlagsQuiz(missedIds)) {
                                navController.navigate("quiz_active")
                            }
                        }
                    )
                }

                composable("settings") {
                    SettingsScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onUpdateSettings = { vm.updateSettings(it) },
                        onExportJson = { vm.exportJson() },
                        onImportJson = { vm.importJson(it) },
                        onResetProgress = { vm.resetProgress() }
                    )
                }
            }
        }
    }
}
