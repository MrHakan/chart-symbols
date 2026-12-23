package com.mrhakan.chartsymbols.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.mrhakan.chartsymbols.catalog.Deck
import com.mrhakan.chartsymbols.catalog.Section
import com.mrhakan.chartsymbols.catalog.Symbol
import com.mrhakan.chartsymbols.catalog.SymbolCatalog
import com.mrhakan.chartsymbols.study.LookAlikes
import com.mrhakan.chartsymbols.study.Progress
import com.mrhakan.chartsymbols.study.Schedule
import com.mrhakan.chartsymbols.ui.LocalStrings
import com.mrhakan.chartsymbols.ui.common.ArtCanvas
import com.mrhakan.chartsymbols.ui.common.Choice
import com.mrhakan.chartsymbols.ui.common.PrimaryButton
import com.mrhakan.chartsymbols.ui.common.SecondaryButton
import com.mrhakan.chartsymbols.ui.common.StarButton
import com.mrhakan.chartsymbols.ui.common.SubBar
import com.mrhakan.chartsymbols.ui.common.SymbolName
import com.mrhakan.chartsymbols.ui.common.SymbolPlate
import com.mrhakan.chartsymbols.ui.theme.Chart
import kotlinx.coroutines.launch

private enum class Filter { ALL, STARRED, WEAK, UNSEEN }

@Composable
fun SymbolsScreen(progress: Progress, onSymbol: (String) -> Unit, modifier: Modifier = Modifier) {
    val s = LocalStrings.current
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(Filter.ALL) }
    val shown = remember(query, filter, progress) {
        val found = SymbolCatalog.search(query)
        when (filter) {
            Filter.ALL -> found
            Filter.STARRED -> found.filter { it.id in progress.starred }
            Filter.WEAK -> Schedule.weak(progress).toSet().let { weak -> found.filter { it in weak } }
            Filter.UNSEEN -> found.filter { it.id !in progress.cards }
        }
    }
    val grouped = remember(shown, query) { if (query.isBlank()) shown.groupBy { it.section } else null }
    val grid = rememberLazyGridState()
    val coroutines = rememberCoroutineScope()

    Column(modifier.fillMaxSize()) {
        SearchField(query, { query = it }, Modifier.padding(start = 14.dp, end = 14.dp, top = 12.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Choice(s.filterAll, filter == Filter.ALL, { filter = Filter.ALL }); Choice(s.filterStarred, filter == Filter.STARRED, { filter = Filter.STARRED })
            Choice(s.filterWeak, filter == Filter.WEAK, { filter = Filter.WEAK }); Choice(s.filterUnseen, filter == Filter.UNSEEN, { filter = Filter.UNSEEN })
        }
        if (grouped != null && shown.isNotEmpty()) {
            // Section letters of INT 1, as on the thumb index of the printed book.
            Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp)) {
                grouped.keys.forEach { section ->
                    Box(
                        Modifier.clickable {
                            val at = grouped.entries.takeWhile { it.key != section }.sumOf { it.value.size + 1 }
                            coroutines.launch { grid.scrollToItem(at) }
                        }.heightIn(min = 44.dp).padding(horizontal = 11.dp).semantics { contentDescription = section.title(s.lang) },
                        contentAlignment = Alignment.Center
                    ) { Text(if (section == Section.ECDIS) "ECDIS" else section.letter, style = MaterialTheme.typography.titleMedium, color = Chart.colors.accent) }
                }
            }
        }
        HorizontalDivider(color = Chart.colors.rule)
        if (shown.isEmpty()) { NothingFound(query, filter) { query = ""; filter = Filter.ALL }; return@Column }
        LazyVerticalGrid(
            GridCells.Adaptive(106.dp), Modifier.fillMaxSize(), grid, contentPadding = androidx.compose.foundation.layout.PaddingValues(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (grouped == null) items(shown, key = { it.id }) { Tile(it, progress, onSymbol) }
            else grouped.forEach { (section, symbols) ->
                item(key = section.name, span = { GridItemSpan(maxLineSpan) }) {
                    Row(Modifier.padding(top = 8.dp).semantics { heading() }, verticalAlignment = Alignment.Bottom) {
                        if (section != Section.ECDIS) Text(section.letter, Modifier.padding(end = 10.dp), style = MaterialTheme.typography.headlineMedium, color = Chart.colors.accent)
                        Text(section.title(s.lang), Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall, color = Chart.colors.ink)
                        Text("${symbols.size}", style = MaterialTheme.typography.bodySmall, color = Chart.colors.quiet)
                    }
                }
                items(symbols, key = { it.id }) { Tile(it, progress, onSymbol) }
            }
        }
    }
}

@Composable
private fun Tile(symbol: Symbol, progress: Progress, onSymbol: (String) -> Unit) {
    Column(Modifier.clickable { onSymbol(symbol.id) }) {
        Box(Modifier.fillMaxWidth().aspectRatio(1.18f).border(1.dp, Chart.colors.rule)) {
            ArtCanvas(symbol.art, Modifier.matchParentSize(), inset = 8f)
            if (symbol.id in progress.starred) Icon(Icons.Filled.Star, null, Modifier.align(Alignment.TopEnd).padding(4.dp).height(16.dp), tint = Chart.colors.accent)
        }
        Spacer(Modifier.height(5.dp))
        SymbolName(symbol, MaterialTheme.typography.titleSmall, maxLines = 3)
        if (symbol.ref.isNotEmpty()) Text(symbol.ref, style = MaterialTheme.typography.bodySmall, color = Chart.colors.quiet)
    }
}

@Composable
private fun SearchField(value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val s = LocalStrings.current
    val focus = LocalFocusManager.current
    Row(
        modifier.fillMaxWidth().heightIn(min = 50.dp).background(Chart.colors.paper, MaterialTheme.shapes.medium).border(1.dp, Chart.colors.quiet, MaterialTheme.shapes.medium).padding(start = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Outlined.Search, null, tint = Chart.colors.quiet)
        Box(Modifier.weight(1f).padding(horizontal = 10.dp)) {
            if (value.isEmpty()) Text(s.search, style = MaterialTheme.typography.bodyMedium, color = Chart.colors.quiet, maxLines = 1)
            BasicTextField(
                value, onChange, Modifier.fillMaxWidth().semantics { contentDescription = s.search }, singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Chart.colors.ink), cursorBrush = SolidColor(Chart.colors.accent),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search), keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() })
            )
        }
        if (value.isNotEmpty()) IconButton({ onChange("") }) { Icon(Icons.Outlined.Close, s.clear, tint = Chart.colors.quiet) }
    }
}

@Composable
private fun NothingFound(query: String, filter: Filter, onReset: () -> Unit) {
    val s = LocalStrings.current
    Column(Modifier.fillMaxWidth().padding(24.dp)) {
        if (query.isNotBlank()) {
            Text(s.noResults(query), style = MaterialTheme.typography.headlineSmall, color = Chart.colors.ink)
            Text(s.noResultsSub, style = MaterialTheme.typography.bodyMedium, color = Chart.colors.quiet)
        } else Text(
            when (filter) { Filter.STARRED -> s.noStarred; Filter.WEAK -> s.noWeak; else -> s.noUnseen },
            style = MaterialTheme.typography.bodyLarge, color = Chart.colors.ink
        )
        Spacer(Modifier.height(16.dp))
        SecondaryButton(s.showAll, onReset)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetailScreen(symbol: Symbol, progress: Progress, today: Long, onStar: () -> Unit, onSymbol: (String) -> Unit, onBack: () -> Unit) {
    val s = LocalStrings.current
    val state = progress.cards[symbol.id]
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        SubBar(symbol.section.title(s.lang), onBack) { StarButton(symbol.id in progress.starred, onStar) }
        Column(Modifier.widthIn(max = 640.dp).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 28.dp)) {
            SymbolPlate(symbol)
            Spacer(Modifier.height(18.dp))
            Explanation(symbol)
            Spacer(Modifier.height(18.dp))
            if (state == null) Text(s.neverSeen, style = MaterialTheme.typography.bodyMedium, color = Chart.colors.quiet)
            else {
                Text(s.depthKnown(Schedule.depthOf(state.stage)), style = MaterialTheme.typography.titleMedium, color = Chart.colors.ink)
                Text(s.nextReview((state.due - today).toInt()), style = MaterialTheme.typography.bodyMedium, color = Chart.colors.quiet)
                if (state.right + state.wrong > 0) Text(s.statRight(state.right, state.wrong), style = MaterialTheme.typography.bodyMedium, color = Chart.colors.quiet)
            }
            SymbolCatalog.decksOf(symbol).takeIf { it.isNotEmpty() }?.let { decks ->
                Spacer(Modifier.height(10.dp))
                Text("${s.onSheet}: ${decks.joinToString(", ") { it.title(s.lang) }}", style = MaterialTheme.typography.bodyMedium, color = Chart.colors.quiet)
            }
            val related = LookAlikes.of(symbol)
            if (related.isNotEmpty()) {
                Spacer(Modifier.height(26.dp))
                Text(s.confusedWith, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall, color = Chart.colors.ink)
                Spacer(Modifier.height(10.dp))
                related.chunked(3).forEach { row ->
                    Row(Modifier.padding(bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { Box(Modifier.weight(1f)) { Tile(it, progress, onSymbol) } }
                        repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

/** One of the four memorisation lists. */
@Composable
fun DeckScreen(deck: Deck, progress: Progress, onStudy: () -> Unit, onTest: () -> Unit, onSymbol: (String) -> Unit, onBack: () -> Unit) {
    val s = LocalStrings.current
    val symbols = SymbolCatalog.deck(deck)
    Column(Modifier.fillMaxSize()) {
        SubBar(deck.title(s.lang), onBack)
        LazyVerticalGrid(
            GridCells.Adaptive(106.dp), Modifier.weight(1f), contentPadding = androidx.compose.foundation.layout.PaddingValues(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) { Text(s.learnedOf(Schedule.learned(progress, symbols), symbols.size), style = MaterialTheme.typography.bodyMedium, color = Chart.colors.quiet) }
            items(symbols, key = { it.id }) { Tile(it, progress, onSymbol) }
        }
        Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SecondaryButton(s.testMode, onTest, Modifier.weight(1f)); PrimaryButton(s.start, onStudy, Modifier.weight(1.4f))
        }
    }
}
