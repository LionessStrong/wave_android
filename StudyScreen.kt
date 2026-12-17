package com.poetmari.wave.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.poetmari.wave.data.FlagItem
import com.poetmari.wave.data.QuizEngine
import com.poetmari.wave.data.StudySortMode
import com.poetmari.wave.data.WaveState
import com.poetmari.wave.ui.components.FlagSvgImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyScreen(
    allFlags: List<FlagItem>,
    state: WaveState,
    onBack: () -> Unit,
    onSelectFlag: (String) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var sortMode by remember { mutableStateOf(StudySortMode.BY_CONTINENT) }
    var continentFilter by remember { mutableStateOf("All") }
    var typeFilter by remember { mutableStateOf("All") }
    var colorFilter by remember { mutableStateOf("All") }
    var symbolFilter by remember { mutableStateOf("All") }
    var patternFilter by remember { mutableStateOf("All") }
    var trickyOnly by remember { mutableStateOf(false) }
    var bookmarkedOnly by remember { mutableStateOf(false) }
    var showFilters by remember { mutableStateOf(false) }

    val expandedContinents = remember { mutableStateMapOf<String, Boolean>() }

    val continents = remember(allFlags) { listOf("All") + allFlags.map { it.continent }.distinct().sorted() }
    val patterns = remember(allFlags) { listOf("All") + allFlags.map { it.pattern }.filter { it.isNotBlank() }.distinct().sorted() }
    val masteredSet = state.mastered.toSet()
    val bookmarkSet = state.bookmarks.toSet()

    val filtered = remember(
        allFlags, search, continentFilter, typeFilter, colorFilter, symbolFilter,
        patternFilter, trickyOnly, bookmarkedOnly, state.bookmarks
    ) {
        val q = search.trim().lowercase()
        allFlags.filter { flag ->
            val matchQuery = q.isEmpty() ||
                flag.name.lowercase().contains(q) ||
                flag.capital.lowercase().contains(q) ||
                flag.continent.lowercase().contains(q) ||
                flag.detailedDescription.lowercase().contains(q) ||
                flag.symbolism.lowercase().contains(q)
            val matchCont = continentFilter == "All" || flag.continent == continentFilter
            val matchType = typeFilter == "All" || flag.category == typeFilter
            val matchColor = QuizEngine.matchesColorFilter(flag, colorFilter)
            val matchSym = QuizEngine.matchesSymbolFilter(flag, symbolFilter)
            val matchPat = patternFilter == "All" || flag.pattern == patternFilter
            val matchTricky = !trickyOnly || flag.trickyGroup.isNotBlank()
            val matchBm = !bookmarkedOnly || flag.id in bookmarkSet
            matchQuery && matchCont && matchType && matchColor && matchSym && matchPat && matchTricky && matchBm
        }.sortedBy { it.name }
    }

    val grouped = remember(filtered) {
        filtered.groupBy { it.continent }.toSortedMap()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Study (${filtered.size} / ${allFlags.size})",
                        modifier = Modifier.semantics { heading() }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    FilterChip(
                        selected = showFilters,
                        onClick = { showFilters = !showFilters },
                        label = { Text(if (showFilters) "Hide Filters" else "Filters") },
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
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                placeholder = { Text("Search name, capital, color, or symbol") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = sortMode == StudySortMode.BY_CONTINENT,
                    onClick = { sortMode = StudySortMode.BY_CONTINENT },
                    label = { Text("By Continent") }
                )
                FilterChip(
                    selected = sortMode == StudySortMode.ALPHABETICAL,
                    onClick = { sortMode = StudySortMode.ALPHABETICAL },
                    label = { Text("A–Z") }
                )
                FilterChip(
                    selected = trickyOnly,
                    onClick = { trickyOnly = !trickyOnly },
                    label = { Text("Tricky Look-Alikes") }
                )
                FilterChip(
                    selected = bookmarkedOnly,
                    onClick = { bookmarkedOnly = !bookmarkedOnly },
                    label = { Text("Bookmarked") }
                )
            }

            if (showFilters) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CompactDropdown("Continent", continentFilter, continents, Modifier.weight(1f)) { continentFilter = it }
                        CompactDropdown("Type", typeFilter, listOf("All", "Sovereign State", "Territory"), Modifier.weight(1f)) { typeFilter = it }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CompactDropdown("Pattern", patternFilter, patterns, Modifier.weight(1f)) { patternFilter = it }
                        CompactDropdown(
                            "Palette",
                            colorFilter,
                            listOf("All", "two-colors", "rwb", "gyr", "bw", "rw", "has-black"),
                            Modifier.weight(1f)
                        ) { colorFilter = it }
                    }
                    CompactDropdown(
                        "Symbol / Feature",
                        symbolFilter,
                        listOf("All", "stars", "crescent", "cross", "sun", "animal", "shield", "plant", "no-rwb"),
                        Modifier.fillMaxWidth()
                    ) { symbolFilter = it }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (sortMode == StudySortMode.ALPHABETICAL) {
                    items(filtered, key = { it.id }) { flag ->
                        FlagListRow(
                            flag = flag,
                            isMastered = flag.id in masteredSet,
                            isBookmarked = flag.id in bookmarkSet,
                            onClick = { onSelectFlag(flag.id) }
                        )
                    }
                } else {
                    grouped.forEach { (continent, list) ->
                        val isExpanded = expandedContinents[continent] ?: false
                        item(key = "hdr_$continent") {
                            val masteredInCont = list.count { it.id in masteredSet }
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expandedContinents[continent] = !isExpanded }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = "$continent (${list.size})",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.semantics { heading() }
                                        )
                                        Text(
                                            text = "$masteredInCont mastered",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = if (isExpanded) "Collapse $continent" else "Expand $continent"
                                    )
                                }
                            }
                        }
                        if (isExpanded) {
                            items(list, key = { it.id }) { flag ->
                                FlagListRow(
                                    flag = flag,
                                    isMastered = flag.id in masteredSet,
                                    isBookmarked = flag.id in bookmarkSet,
                                    onClick = { onSelectFlag(flag.id) }
                                )
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun FlagListRow(
    flag: FlagItem,
    isMastered: Boolean,
    isBookmarked: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FlagSvgImage(
                svgAsset = flag.svgAsset,
                contentDescription = "Flag of ${flag.name}",
                cornerRadius = 6.dp,
                modifier = Modifier.width(68.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = flag.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${flag.capital.ifBlank { flag.continent }} • ${flag.pattern}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (flag.category == "Territory") {
                    Text(
                        text = "Territory",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            if (isBookmarked) {
                Icon(
                    imageVector = Icons.Rounded.Bookmark,
                    contentDescription = "Bookmarked",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(end = 6.dp)
                )
            }
            if (isMastered) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Mastered",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompactDropdown(
    label: String,
    selected: String,
    options: List<String>,
    modifier: Modifier = Modifier,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            singleLine = true,
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
