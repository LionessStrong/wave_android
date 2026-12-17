package com.poetmari.wave.data

import java.text.Normalizer
import kotlin.random.Random

object QuizEngine {

    private val colorSwapMap = mapOf(
        "red" to "blue",
        "blue" to "green",
        "green" to "yellow",
        "yellow" to "orange",
        "gold" to "silver",
        "white" to "black",
        "black" to "white",
        "orange" to "purple",
        "saffron" to "blue",
        "crimson" to "teal"
    )

    fun normalizeText(input: String): String {
        val decomposed = Normalizer.normalize(input.trim().lowercase(), Normalizer.Form.NFD)
        return decomposed
            .replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
            .replace("[^a-z0-9 ]".toRegex(), " ")
            .replace("\\s+".toRegex(), " ")
            .trim()
    }

    fun matchesTypeAnswer(flag: FlagItem, userInput: String): Boolean {
        val clean = normalizeText(userInput)
        if (clean.isEmpty()) return false
        if (clean == normalizeText(flag.name)) return true
        return flag.aliases.any { normalizeText(it) == clean }
    }

    fun matchesColorFilter(flag: FlagItem, filter: String): Boolean {
        if (filter == "All") return true
        val txt = (flag.shortSummary + " " + flag.detailedDescription).lowercase()
        val hasRed = "red" in txt || "crimson" in txt || "scarlet" in txt
        val hasWhite = "white" in txt
        val hasBlue = "blue" in txt || "azure" in txt || "navy" in txt
        val hasGreen = "green" in txt
        val hasYellow = "yellow" in txt || "gold" in txt || "amber" in txt
        val hasBlack = "black" in txt
        val count = listOf(hasRed, hasWhite, hasBlue, hasGreen, hasYellow, hasBlack).count { it }
        return when (filter) {
            "two-colors" -> count == 2
            "rwb" -> hasRed && hasWhite && hasBlue
            "gyr" -> hasGreen && hasYellow && hasRed
            "bw" -> hasBlue && hasWhite && count <= 3
            "rw" -> hasRed && hasWhite && count == 2
            "has-black" -> hasBlack
            else -> true
        }
    }

    fun matchesSymbolFilter(flag: FlagItem, filter: String): Boolean {
        if (filter == "All") return true
        val txt = (flag.shortSummary + " " + flag.detailedDescription + " " + flag.symbolism).lowercase()
        return when (filter) {
            "stars" -> "star" in txt
            "crescent" -> "crescent" in txt
            "cross" -> "cross" in txt || "saltire" in txt
            "sun" -> "sun" in txt
            "animal" -> listOf("eagle", "lion", "bird", "dragon", "horse", "jaguar", "dolphin", "snake", "condor", "animal", "wolf", "bear", "kangaroo", "kiwi").any { it in txt }
            "shield" -> listOf("shield", "coat of arms", "emblem", "crest", "seal").any { it in txt }
            "plant" -> listOf("leaf", "tree", "cedar", "maple", "branch", "wreath", "flower", "palm", "lotus", "fern").any { it in txt }
            "no-rwb" -> {
                val r = "red" in txt || "crimson" in txt
                val w = "white" in txt
                val b = "blue" in txt || "navy" in txt
                !(r && w && b)
            }
            else -> true
        }
    }

    fun matchesFamily(flag: FlagItem, family: String): Boolean {
        val txt = (flag.shortSummary + " " + flag.detailedDescription + " " + flag.trickyGroup + " " + flag.pattern).lowercase()
        return when (family) {
            "Nordic Cross" -> flag.pattern.equals("Nordic Cross", ignoreCase = true) || "nordic cross" in txt
            "Pan-Arab" -> "pan-arab" in txt || (
                flag.continent in listOf("Asia", "Africa") &&
                    listOf("red", "white", "black", "green").count { it in txt } >= 3
                )
            "Pan-African" -> "pan-african" in txt || (
                flag.continent == "Africa" &&
                    listOf("green", "yellow", "gold", "red").count { it in txt } >= 3
                )
            "Gran Colombia" -> flag.id in listOf("colombia", "ecuador", "venezuela") || "gran colombia" in txt
            "Blue-Yellow-Red" -> flag.id in listOf("romania", "chad", "andorra", "moldova", "armenia", "colombia", "ecuador", "venezuela") ||
                ("blue" in txt && ("yellow" in txt || "gold" in txt) && "red" in txt && "tricolor" in flag.pattern.lowercase())
            "Slavic Tricolor" -> flag.id in listOf("russia", "serbia", "slovakia", "slovenia", "croatia", "czechia", "czech-republic", "bulgaria", "poland") ||
                "pan-slavic" in txt
            else -> true
        }
    }

    fun filterPool(
        allFlags: List<FlagItem>,
        state: WaveState,
        scope: QuizScope
    ): List<FlagItem> {
        val masteredSet = state.mastered.toSet()
        val missedSet = state.missed.toSet()
        val bookmarkSet = state.bookmarks.toSet()
        val raw = when (scope) {
            QuizScope.ALL -> allFlags
            QuizScope.SOVEREIGN -> allFlags.filter { it.category == "Sovereign State" }
            QuizScope.TERRITORY -> allFlags.filter { it.category == "Territory" }
            QuizScope.AFRICA, QuizScope.ASIA, QuizScope.EUROPE,
            QuizScope.NORTH_AMERICA, QuizScope.SOUTH_AMERICA, QuizScope.OCEANIA ->
                allFlags.filter { it.continent == scope.id }
            QuizScope.SMART -> {
                allFlags.sortedByDescending { flag ->
                    val h = state.history[flag.id]
                    val wrongWeight = (h?.wrong ?: 0) * 10
                    val unmasteredWeight = if (flag.id !in masteredSet) 5 else 0
                    val neverSeenWeight = if (h == null) 3 else 0
                    val accPenalty = if (h != null && h.total > 0) (100 - h.accuracy).toInt() / 10 else 5
                    wrongWeight + unmasteredWeight + neverSeenWeight + accPenalty
                }.take(30)
            }
            QuizScope.TRICKY -> allFlags.filter { it.trickyGroup.isNotBlank() }
            QuizScope.MISSED -> allFlags.filter { it.id in missedSet }
            QuizScope.UNMASTERED -> allFlags.filter { it.id !in masteredSet }
            QuizScope.BOOKMARKED -> allFlags.filter { it.id in bookmarkSet }
            QuizScope.FAM_NORDIC -> allFlags.filter { matchesFamily(it, "Nordic Cross") }
            QuizScope.FAM_PAN_ARAB -> allFlags.filter { matchesFamily(it, "Pan-Arab") }
            QuizScope.FAM_PAN_AFRICAN -> allFlags.filter { matchesFamily(it, "Pan-African") }
            QuizScope.FAM_GRAN_COLOMBIA -> allFlags.filter { matchesFamily(it, "Gran Colombia") }
            QuizScope.FAM_BYR -> allFlags.filter { matchesFamily(it, "Blue-Yellow-Red") }
            QuizScope.FAM_SLAVIC -> allFlags.filter { matchesFamily(it, "Slavic Tricolor") }
        }
        return raw.ifEmpty { emptyList() }
    }

    fun findChainLinkReason(a: FlagItem, b: FlagItem): String? {
        if (a.id == b.id) return null
        if (a.trickyGroup.isNotBlank() && a.trickyGroup == b.trickyGroup) {
            return "Same tricky look-alike family (${a.trickyGroup})"
        }
        if (a.pattern.isNotBlank() && a.pattern == b.pattern) {
            return "Same design pattern (${a.pattern})"
        }
        val aTxt = (a.shortSummary + " " + a.detailedDescription).lowercase()
        val bTxt = (b.shortSummary + " " + b.detailedDescription).lowercase()
        val sharedSymbols = listOf("star", "crescent", "cross", "sun", "shield", "eagle", "lion")
            .filter { it in aTxt && it in bTxt }
        if (sharedSymbols.isNotEmpty()) {
            return "Shared symbol (${sharedSymbols.first()})"
        }
        if (a.continent == b.continent) {
            return "Same continent (${a.continent})"
        }
        return null
    }

    fun buildLieQuestion(flag: FlagItem, rng: Random = Random): Triple<String, String, String> {
        val desc = flag.detailedDescription.ifBlank { flag.shortSummary }
        val lower = desc.lowercase()
        val categories = listOf("colors", "order", "layout", "symbol").shuffled(rng)

        for (cat in categories) {
            when (cat) {
                "colors" -> {
                    for ((orig, replacement) in colorSwapMap) {
                        val regex = "\\b$orig\\b".toRegex(RegexOption.IGNORE_CASE)
                        if (regex.containsMatchIn(desc)) {
                            val mutated = regex.replaceFirst(desc, replacement)
                            return Triple(mutated, cat, "Color changed from '$orig' to '$replacement'.")
                        }
                    }
                }
                "order" -> {
                    if ("top" in lower && "bottom" in lower) {
                        val mutated = desc
                            .replace("top", "__TMP_TOP__", ignoreCase = true)
                            .replace("bottom", "top", ignoreCase = true)
                            .replace("__TMP_TOP__", "bottom")
                        return Triple(mutated, cat, "Top and bottom positions were swapped.")
                    }
                    if ("left" in lower && "right" in lower) {
                        val mutated = desc
                            .replace("left", "__TMP_LEFT__", ignoreCase = true)
                            .replace("right", "left", ignoreCase = true)
                            .replace("__TMP_LEFT__", "right")
                        return Triple(mutated, cat, "Left and right positions were swapped.")
                    }
                }
                "layout" -> {
                    if ("horizontal" in lower) {
                        val mutated = desc.replace("horizontal", "vertical", ignoreCase = true)
                        return Triple(mutated, cat, "Stripe orientation was changed from horizontal to vertical.")
                    }
                    if ("vertical" in lower) {
                        val mutated = desc.replace("vertical", "horizontal", ignoreCase = true)
                        return Triple(mutated, cat, "Stripe orientation was changed from vertical to horizontal.")
                    }
                }
                "symbol" -> {
                    if ("star" in lower) {
                        val mutated = desc.replace("star", "crescent moon", ignoreCase = true)
                        return Triple(mutated, cat, "Symbol was changed from star to crescent moon.")
                    }
                    if ("crescent" in lower) {
                        val mutated = desc.replace("crescent", "golden sun", ignoreCase = true)
                        return Triple(mutated, cat, "Symbol was changed from crescent to golden sun.")
                    }
                    if ("cross" in lower) {
                        val mutated = desc.replace("cross", "diagonal stripe", ignoreCase = true)
                        return Triple(mutated, cat, "Symbol was changed from cross to diagonal stripe.")
                    }
                }
            }
        }
        return Triple(
            "$desc It also features a large purple triangle along the right edge.",
            "symbol",
            "Added a false purple triangle claim."
        )
    }

    fun generateQuestions(
        pool: List<FlagItem>,
        allFlags: List<FlagItem>,
        mode: QuizMode,
        count: Int,
        notes: Map<String, String>,
        rng: Random = Random
    ): List<QuizQuestion> {
        if (pool.isEmpty()) return emptyList()
        val chosen = if (mode == QuizMode.ENDLESS) {
            pool.shuffled(rng)
        } else {
            pool.shuffled(rng).take(count.coerceAtMost(pool.size))
        }

        if (mode == QuizMode.CHAIN) {
            val chainList = mutableListOf<QuizQuestion>()
            var current = chosen.first()
            val used = mutableSetOf(current.id)
            val targetLen = count.coerceAtMost(pool.size).coerceAtLeast(1)
            for (i in 0 until targetLen) {
                val linked = allFlags.filter { it.id !in used && findChainLinkReason(current, it) != null }
                val nextCorrect = linked.randomOrNull(rng) ?: allFlags.filter { it.id !in used }.randomOrNull(rng) ?: break
                val reason = findChainLinkReason(current, nextCorrect) ?: "Shares geography or design heritage"
                val distractors = allFlags
                    .filter { it.id != nextCorrect.id && it.id != current.id && findChainLinkReason(current, it) == null }
                    .shuffled(rng)
                    .take(3)
                val finalDistractors = if (distractors.size < 3) {
                    (distractors + allFlags.filter { it.id != nextCorrect.id && it.id != current.id && it !in distractors }.shuffled(rng)).take(3)
                } else distractors

                val opts = (listOf(nextCorrect) + finalDistractors).shuffled(rng).map {
                    QuizOption(id = it.id, label = it.name, sublabel = "${it.continent} • ${it.pattern}", flagId = it.id)
                }
                val tip = notes[nextCorrect.id].orEmpty()
                chainList.add(
                    QuizQuestion(
                        flag = nextCorrect,
                        mode = mode,
                        prompt = "Starting from ${current.name} (${current.pattern}, ${current.continent}), pick the next flag linked by a shared trait.",
                        concisePrompt = "Link from ${current.name}: pick the connected flag.",
                        options = opts,
                        correctOptionId = nextCorrect.id,
                        explanation = "${current.name} → ${nextCorrect.name}: $reason.",
                        hint1 = "Look for: $reason.",
                        hint2 = tip.ifBlank { "It is in ${nextCorrect.continent} with capital ${nextCorrect.capital}." },
                        chainPreviousFlag = current,
                        chainLinkReason = reason
                    )
                )
                used.add(nextCorrect.id)
                current = nextCorrect
            }
            return chainList
        }

        return chosen.map { flag ->
            val tip = notes[flag.id].orEmpty()
            val hint1 = "Continent: ${flag.continent} • Pattern: ${flag.pattern} • Ratio: ${flag.ratio}"
            val hint2 = tip.ifBlank { "Capital: ${flag.capital.ifBlank { "N/A" }} • ${flag.shortSummary}" }

            when (mode) {
                QuizMode.MC, QuizMode.ENDLESS -> {
                    val distractors = allFlags
                        .filter { it.id != flag.id }
                        .sortedByDescending { if (it.trickyGroup.isNotBlank() && it.trickyGroup == flag.trickyGroup) 2 else if (it.pattern == flag.pattern) 1 else 0 }
                        .take(12)
                        .shuffled(rng)
                        .take(3)
                    val opts = (listOf(flag) + distractors).shuffled(rng).map {
                        QuizOption(id = it.id, label = it.name, sublabel = it.continent, flagId = it.id)
                    }
                    QuizQuestion(
                        flag = flag,
                        mode = mode,
                        prompt = flag.detailedDescription.ifBlank { flag.shortSummary },
                        concisePrompt = flag.shortSummary.ifBlank { flag.detailedDescription },
                        options = opts,
                        correctOptionId = flag.id,
                        explanation = "${flag.name} (${flag.continent}): ${flag.lookAlikeNote.ifBlank { flag.shortSummary }}",
                        hint1 = hint1,
                        hint2 = hint2
                    )
                }

                QuizMode.REVERSE -> {
                    val distractors = allFlags
                        .filter { it.id != flag.id }
                        .shuffled(rng)
                        .take(3)
                    val opts = (listOf(flag) + distractors).shuffled(rng).map {
                        QuizOption(id = it.id, label = it.shortSummary.ifBlank { it.detailedDescription }, sublabel = it.pattern, flagId = it.id)
                    }
                    QuizQuestion(
                        flag = flag,
                        mode = mode,
                        prompt = "Which description matches the flag of ${flag.name}?",
                        concisePrompt = "Pick the description for ${flag.name}.",
                        options = opts,
                        correctOptionId = flag.id,
                        explanation = "${flag.name}: ${flag.detailedDescription}",
                        hint1 = hint1,
                        hint2 = hint2
                    )
                }

                QuizMode.ODD -> {
                    val peers = allFlags
                        .filter { it.id != flag.id && it.pattern == flag.pattern }
                        .shuffled(rng)
                        .take(3)
                    val fallbackPeers = if (peers.size < 3) {
                        (peers + allFlags.filter { it.id != flag.id && it.continent != flag.continent && it !in peers }.shuffled(rng)).take(3)
                    } else peers
                    val oddFlag = allFlags
                        .filter { it.id != flag.id && it.pattern != flag.pattern && it !in fallbackPeers }
                        .randomOrNull(rng) ?: flag
                    val opts = (fallbackPeers + oddFlag).shuffled(rng).map {
                        QuizOption(id = it.id, label = it.name, sublabel = "${it.pattern} • ${it.continent}", flagId = it.id)
                    }
                    val patternName = fallbackPeers.firstOrNull()?.pattern ?: flag.pattern
                    QuizQuestion(
                        flag = oddFlag,
                        mode = mode,
                        prompt = "Three of these flags share the '$patternName' design pattern. Pick the odd one out.",
                        concisePrompt = "Spot the flag that isn't '$patternName'.",
                        options = opts,
                        correctOptionId = oddFlag.id,
                        explanation = "${oddFlag.name} uses '${oddFlag.pattern}', while the other three use '$patternName'.",
                        hint1 = "Check each flag's layout/pattern.",
                        hint2 = "Odd flag is in ${oddFlag.continent}."
                    )
                }

                QuizMode.LIE -> {
                    val isLie = rng.nextBoolean()
                    val (statement, cat, reason) = if (isLie) {
                        buildLieQuestion(flag, rng)
                    } else {
                        Triple(flag.detailedDescription.ifBlank { flag.shortSummary }, "none", "Every detail matches the actual flag of ${flag.name}.")
                    }
                    val opts = listOf(
                        QuizOption(id = "true", label = "True (Accurate)", sublabel = "Matches ${flag.name}'s flag"),
                        QuizOption(id = "lie", label = "False (Spot the Error)", sublabel = "Contains an altered detail")
                    )
                    QuizQuestion(
                        flag = flag,
                        mode = mode,
                        prompt = "Claim about ${flag.name}: $statement",
                        concisePrompt = "True or False for ${flag.name}: $statement",
                        options = opts,
                        correctOptionId = if (isLie) "lie" else "true",
                        explanation = if (isLie) "FALSE ($cat): $reason" else "TRUE: $reason",
                        hint1 = hint1,
                        hint2 = hint2,
                        showLieStatement = true,
                        lieCategory = if (isLie) cat else "Accurate"
                    )
                }

                QuizMode.TYPE -> {
                    QuizQuestion(
                        flag = flag,
                        mode = mode,
                        prompt = flag.detailedDescription.ifBlank { flag.shortSummary },
                        concisePrompt = flag.shortSummary.ifBlank { flag.detailedDescription },
                        explanation = "Answer: ${flag.name} (${flag.continent}, Capital: ${flag.capital}).",
                        hint1 = hint1,
                        hint2 = hint2
                    )
                }

                QuizMode.CHAIN -> error("Handled above")
            }
        }
    }

    fun sharedTraits(a: FlagItem, b: FlagItem): List<String> {
        val traits = mutableListOf<String>()
        if (a.continent == b.continent) traits.add("Same continent (${a.continent})")
        if (a.pattern.isNotBlank() && a.pattern == b.pattern) traits.add("Same pattern (${a.pattern})")
        if (a.ratio.isNotBlank() && a.ratio == b.ratio) traits.add("Same ratio (${a.ratio})")
        if (a.trickyGroup.isNotBlank() && a.trickyGroup == b.trickyGroup) traits.add("Look-alike group (${a.trickyGroup})")
        if (a.category == b.category) traits.add("Same category (${a.category})")

        val aTxt = (a.shortSummary + " " + a.detailedDescription).lowercase()
        val bTxt = (b.shortSummary + " " + b.detailedDescription).lowercase()
        val commonColors = listOf("red", "white", "blue", "green", "yellow", "gold", "black")
            .filter { it in aTxt && it in bTxt }
        if (commonColors.isNotEmpty()) {
            traits.add("Shared colors: ${commonColors.joinToString(", ")}")
        }
        val commonSymbols = listOf("star", "crescent", "cross", "sun", "shield", "eagle", "lion")
            .filter { it in aTxt && it in bTxt }
        if (commonSymbols.isNotEmpty()) {
            traits.add("Shared symbols: ${commonSymbols.joinToString(", ")}")
        }
        return traits
    }
}
