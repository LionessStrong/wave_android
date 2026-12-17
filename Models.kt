package com.poetmari.wave.data

import kotlinx.serialization.Serializable

@Serializable
data class FlagVariant(
    val heading: String = "",
    val description: String = "",
    val svgAsset: String = ""
)

@Serializable
data class FlagItem(
    val id: String,
    val name: String,
    val aliases: List<String> = emptyList(),
    val continent: String,
    val capital: String = "",
    val category: String = "Sovereign State",
    val ratio: String = "2:3",
    val pattern: String = "",
    val trickyGroup: String = "",
    val shortSummary: String = "",
    val detailedDescription: String = "",
    val symbolism: String = "",
    val lookAlikeNote: String = "",
    val svgAsset: String = "",
    val variant: FlagVariant? = null
)

@Serializable
data class FlagHistory(
    val lastSeen: Long = 0L,
    val correct: Int = 0,
    val wrong: Int = 0
) {
    val total: Int get() = correct + wrong
    val accuracy: Double
        get() = if (total == 0) 0.0 else (correct.toDouble() / total.toDouble()) * 100.0
}

@Serializable
data class QuizStats(
    val correctIds: List<String> = emptyList(),
    val lookAlikeCorrect: Int = 0,
    val fiveStarRounds: Int = 0,
    val continentPerfects: List<String> = emptyList(),
    val bestEndless: Int = 0
)

enum class AppThemeMode(val id: String, val label: String) {
    SYSTEM("system", "System (Dynamic)"),
    DARK("dark", "Dark"),
    LIGHT("light", "Light"),
    HIGH_CONTRAST("high-contrast", "High Contrast");

    companion object {
        fun fromId(id: String): AppThemeMode =
            entries.find { it.id == id } ?: DARK
    }
}

@Serializable
data class AppSettings(
    val theme: String = "dark",
    val concise: Boolean = false,
    val audio: Boolean = true,
    val showSvgInQuiz: Boolean = false,
    val autoAdvanceCorrect: Boolean = true,
    val haptics: Boolean = true
)

@Serializable
data class WaveState(
    val mastered: List<String> = emptyList(),
    val manualMastered: List<String> = emptyList(),
    val missed: List<String> = emptyList(),
    val bookmarks: List<String> = emptyList(),
    val notes: Map<String, String> = emptyMap(),
    val history: Map<String, FlagHistory> = emptyMap(),
    val achievements: List<String> = emptyList(),
    val quizStats: QuizStats = QuizStats(),
    val totalAnswered: Int = 0,
    val totalCorrect: Int = 0,
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val settings: AppSettings = AppSettings()
) {
    val accuracyPercent: Int
        get() = if (totalAnswered == 0) 0 else ((totalCorrect * 100.0) / totalAnswered).toInt()
}

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String
)

val ACHIEVEMENTS_LIST = listOf(
    AchievementDef("first-10", "First Steps", "Answer 10 questions correctly in quizzes"),
    AchievementDef("five-star", "Five-Star Round", "Score 100% on a standard quiz round of 5 or more flags"),
    AchievementDef("streak-15", "Hot Streak", "Reach a streak of 15 correct answers in a row"),
    AchievementDef("lookalike-10", "Sharp Eye", "Get 10 tricky look-alike flag questions right"),
    AchievementDef("continent-100", "Regional Master", "Master 100% of all flags in any continent"),
    AchievementDef("world-100", "World Explorer", "Master every flag in Wave")
)

val COMPARE_PRESETS = listOf(
    Triple("chad", "romania", "Chad vs Romania"),
    Triple("indonesia", "monaco", "Indonesia vs Monaco"),
    Triple("ireland", "cote-divoire", "Ireland vs Côte d'Ivoire"),
    Triple("mali", "guinea", "Mali vs Guinea"),
    Triple("costa-rica", "thailand", "Costa Rica vs Thailand"),
    Triple("australia", "new-zealand", "Australia vs New Zealand")
)

enum class QuizMode(val id: String, val label: String, val subtitle: String) {
    MC("mc", "Multiple Choice", "Identify the flag from its description"),
    REVERSE("reverse", "Reverse: Pick Description", "Match a country name to the right description"),
    ODD("odd", "Odd One Out", "Spot the flag that does not match the others"),
    ENDLESS("endless", "Endless Streak", "Keep answering until your first mistake"),
    LIE("lie", "Spot the Error (Lie Detector)", "Catch the false claim about a flag"),
    CHAIN("chain", "Flag Chain (Linked Traits)", "Pick the next flag linked by a shared trait"),
    TYPE("type", "Type Country Name", "Recall and type the name directly")
}

enum class QuizScope(val id: String, val label: String) {
    ALL("All", "All Flags"),
    SOVEREIGN("Sovereign", "Sovereign States"),
    TERRITORY("Territory", "Territories"),
    AFRICA("Africa", "Africa"),
    ASIA("Asia", "Asia"),
    EUROPE("Europe", "Europe"),
    NORTH_AMERICA("North America", "North America"),
    SOUTH_AMERICA("South America", "South America"),
    OCEANIA("Oceania", "Oceania"),
    SMART("Smart", "Smart Review (Weakest First)"),
    TRICKY("Tricky", "Tricky Look-Alikes"),
    MISSED("Missed", "Missed Flags Only"),
    UNMASTERED("Unmastered", "Unmastered Flags Only"),
    BOOKMARKED("Bookmarked", "Bookmarked Only"),
    FAM_NORDIC("Family:Nordic Cross", "Family: Nordic Cross"),
    FAM_PAN_ARAB("Family:Pan-Arab", "Family: Pan-Arab"),
    FAM_PAN_AFRICAN("Family:Pan-African", "Family: Pan-African"),
    FAM_GRAN_COLOMBIA("Family:Gran Colombia", "Family: Gran Colombia"),
    FAM_BYR("Family:Blue-Yellow-Red", "Family: Blue-Yellow-Red"),
    FAM_SLAVIC("Family:Slavic Tricolor", "Family: Slavic Tricolor")
}

enum class StudySortMode(val label: String) {
    BY_CONTINENT("By Continent (Collapsed)"),
    ALPHABETICAL("Alphabetical (A–Z)")
}

data class QuizOption(
    val id: String,
    val label: String,
    val sublabel: String = "",
    val flagId: String? = null
)

data class QuizQuestion(
    val flag: FlagItem,
    val mode: QuizMode,
    val prompt: String,
    val concisePrompt: String = prompt,
    val options: List<QuizOption> = emptyList(),
    val correctOptionId: String = "",
    val explanation: String = "",
    val hint1: String = "",
    val hint2: String = "",
    val showLieStatement: Boolean = false,
    val lieCategory: String = "",
    val chainPreviousFlag: FlagItem? = null,
    val chainLinkReason: String? = null
)

data class QuizResult(
    val mode: QuizMode,
    val scopeLabel: String,
    val totalQuestions: Int,
    val correctCount: Int,
    val missedFlagIds: List<String>,
    val elapsedSeconds: Long,
    val bestStreakInRound: Int
) {
    val accuracyPercent: Int
        get() = if (totalQuestions == 0) 0 else ((correctCount * 100.0) / totalQuestions).toInt()
    val isPerfect: Boolean
        get() = totalQuestions > 0 && correctCount == totalQuestions
    val stars: Int
        get() = when {
            accuracyPercent == 100 -> 5
            accuracyPercent >= 85 -> 4
            accuracyPercent >= 70 -> 3
            accuracyPercent >= 50 -> 2
            accuracyPercent > 0 -> 1
            else -> 0
        }
}
