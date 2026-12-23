package com.mrhakan.chartsymbols.ui

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mrhakan.chartsymbols.art.Art
import com.mrhakan.chartsymbols.art.ArtBuilder.Buoy
import com.mrhakan.chartsymbols.art.Ink
import com.mrhakan.chartsymbols.art.art
import com.mrhakan.chartsymbols.catalog.Deck
import com.mrhakan.chartsymbols.catalog.SymbolCatalog
import com.mrhakan.chartsymbols.study.LanguageChoice
import com.mrhakan.chartsymbols.study.Progress
import com.mrhakan.chartsymbols.ui.common.GlyphIcon
import com.mrhakan.chartsymbols.ui.screens.DeckScreen
import com.mrhakan.chartsymbols.ui.screens.DetailScreen
import com.mrhakan.chartsymbols.ui.screens.MapScreen
import com.mrhakan.chartsymbols.ui.screens.PracticeScreen
import com.mrhakan.chartsymbols.ui.screens.QuizScreen
import com.mrhakan.chartsymbols.ui.screens.SettingsScreen
import com.mrhakan.chartsymbols.ui.screens.SprintScreen
import com.mrhakan.chartsymbols.ui.screens.StudyScreen
import com.mrhakan.chartsymbols.ui.screens.SymbolsScreen
import com.mrhakan.chartsymbols.ui.screens.TodayScreen
import com.mrhakan.chartsymbols.ui.theme.Chart
import com.mrhakan.chartsymbols.ui.theme.ChartTheme

private enum class Tab(val route: String, val label: (Strings) -> String, val glyph: Art) {
    TODAY("today", { it.today }, art { path("M8 74C24 62 36 82 52 70S80 60 94 72M8 90C24 78 36 98 52 86S80 76 94 88", Ink.BLACK, null, 7f); star(52f, 32f, 25f, Ink.BLACK, w = 4f) }),
    PRACTICE("practice", { it.practice }, art { buoy(Buoy.CONE, 48f, 84f, 2.6f) }),
    CHART("chart", { it.chart }, art { circle(50f, 50f, 38f, Ink.BLACK, null, 7f); circle(50f, 50f, 7f, null, Ink.BLACK); for (r in listOf(0f, 90f, 180f, 270f)) at(50f, 50f, 1f, r) { line(24f, 0f, 48f, 0f, Ink.BLACK, 7f) } }),
    SYMBOLS("symbols", { it.symbols }, art { line(6f, 50f, 94f, 50f, Ink.BLACK, 8f); line(50f, 18f, 50f, 82f, Ink.BLACK, 8f); line(27f, 30f, 27f, 70f, Ink.BLACK, 8f); line(73f, 30f, 73f, 70f, Ink.BLACK, 8f) })
}

@Composable
fun ChartSymbolsApp(model: AppViewModel) {
    val saved by model.progress.collectAsStateWithLifecycle()
    // Nothing is drawn until the saved progress is there, so the chart never flashes empty.
    val progress = saved ?: return
    val turkish = when (progress.settings.language) {
        LanguageChoice.TR -> true
        LanguageChoice.EN -> false
        LanguageChoice.SYSTEM -> LocalConfiguration.current.locales[0].language == "tr"
    }
    CompositionLocalProvider(LocalStrings provides if (turkish) TurkishStrings else EnglishStrings) {
        ChartTheme(progress.settings.palette) { Screens(model, progress) }
    }
}

@Composable
private fun Screens(model: AppViewModel, progress: Progress) {
    val nav = rememberNavController()
    val route = nav.currentBackStackEntryAsState().value?.destination?.route
    val tab = Tab.entries.firstOrNull { it.route == route }
    val haptics = LocalHapticFeedback.current
    fun feedback(right: Boolean) { if (progress.settings.haptics) haptics.performHapticFeedback(if (right) HapticFeedbackType.TextHandleMove else HapticFeedbackType.LongPress) }
    fun open(id: String) = nav.navigate("symbol/$id") { launchSingleTop = true }

    Scaffold(
        containerColor = Chart.colors.wash, contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = { if (tab != null) TabBar(tab) { if (it != tab) nav.toTab(it.route) } }
    ) { padding ->
        NavHost(
            nav, Tab.TODAY.route, Modifier.padding(padding),
            enterTransition = { EnterTransition.None }, exitTransition = { ExitTransition.None }, popEnterTransition = { EnterTransition.None }, popExitTransition = { ExitTransition.None }
        ) {
            composable(Tab.TODAY.route) {
                TodayScreen(progress, model.today, { model.startStudy(it); nav.navigate("study") }, { nav.navigate("deck/${it.name}") }, ::open, { nav.navigate("settings") })
            }
            composable(Tab.PRACTICE.route) {
                PracticeScreen(
                    progress, model.scope, { model.pool(it).size }, { model.scope = it },
                    onTest = { model.startQuiz(); nav.navigate("quiz") }, onSprint = { model.startSprint(); nav.navigate("sprint") }, onHunt = { model.startHunt(); nav.toTab(Tab.CHART.route) }
                )
            }
            composable(Tab.CHART.route) {
                MapScreen(model.hunt, model::startHunt, { id -> val run = model.hunt; if (run != null && !run.found) { val hit = model.huntTap(id); if (id != null) feedback(hit) } }, model::nextHunt, model::endHunt, ::open)
            }
            composable(Tab.SYMBOLS.route) { SymbolsScreen(progress, ::open) }
            composable("study") {
                val session = model.session ?: return@composable Leave(nav, "study")
                StudyScreen(session, { progress.cards[it.id] }, model::met, model::grade) { nav.popBackStack(); model.endStudy() }
            }
            composable("quiz") {
                val run = model.quiz ?: return@composable Leave(nav, "quiz")
                QuizScreen(run, { feedback(model.answerQuiz(it)) }, model::nextQuestion, model::retryMistakes, model::againQuiz, ::open) { nav.popBackStack(); model.endQuiz() }
            }
            composable("sprint") {
                val run = model.sprint ?: return@composable Leave(nav, "sprint")
                SprintScreen(run, progress.bestSprint, { feedback(model.answerSprint(it)) }, model::nextSprint, model::finishSprint, { nav.popBackStack(); model.againSprint(); nav.navigate("sprint") }, ::open) { nav.popBackStack(); model.endSprint() }
            }
            composable("settings") { SettingsScreen(progress.settings, model::settings, model::reset) { nav.popBackStack() } }
            composable("symbol/{id}") { entry ->
                val symbol = SymbolCatalog.find(entry.arguments?.getString("id").orEmpty()) ?: return@composable Leave(nav, "symbol/{id}")
                DetailScreen(symbol, progress, model.today, { model.toggleStar(symbol.id) }, { nav.navigate("symbol/$it") }) { nav.popBackStack() }
            }
            composable("deck/{name}") { entry ->
                val deck = Deck.entries.firstOrNull { it.name == entry.arguments?.getString("name") } ?: return@composable Leave(nav, "deck/{name}")
                DeckScreen(deck, progress, { model.studyList(deck); nav.navigate("study") }, { model.startQuiz(SymbolCatalog.deck(deck)); nav.navigate("quiz") }, ::open) { nav.popBackStack() }
            }
        }
    }
}

/** A round does not survive the process being killed; go back instead of showing an empty screen. */
@Composable
private fun Leave(nav: NavHostController, route: String) = LaunchedEffect(Unit) { nav.popBackStack(route, inclusive = true) }

private fun NavHostController.toTab(route: String) = navigate(route) {
    popUpTo(graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
}

@Composable
private fun TabBar(current: Tab, onSelect: (Tab) -> Unit) {
    val s = LocalStrings.current
    Column(Modifier.fillMaxWidth().background(Chart.colors.paper).navigationBarsPadding()) {
        HorizontalDivider(color = Chart.colors.ink)
        Row {
            Tab.entries.forEach { tab ->
                val on = tab == current
                val tint = if (on) Chart.colors.accent else Chart.colors.quiet
                Column(
                    Modifier.weight(1f).clickable(role = Role.Tab) { onSelect(tab) }.semantics { selected = on }.padding(vertical = 9.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    GlyphIcon(tab.glyph, tint, Modifier.size(24.dp))
                    Spacer(Modifier.height(4.dp))
                    Text(tab.label(s), style = MaterialTheme.typography.labelSmall, color = tint, maxLines = 1)
                }
            }
        }
    }
}
