package com.mrhakan.chartsymbols.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mrhakan.chartsymbols.art.Art
import com.mrhakan.chartsymbols.catalog.Deck
import com.mrhakan.chartsymbols.catalog.Symbol
import com.mrhakan.chartsymbols.catalog.SymbolCatalog
import com.mrhakan.chartsymbols.study.Ask
import com.mrhakan.chartsymbols.study.Progress
import com.mrhakan.chartsymbols.study.Question
import com.mrhakan.chartsymbols.study.QuizRun
import com.mrhakan.chartsymbols.study.Sprint
import com.mrhakan.chartsymbols.ui.LocalStrings
import com.mrhakan.chartsymbols.ui.Scope
import com.mrhakan.chartsymbols.ui.common.ArtCanvas
import com.mrhakan.chartsymbols.ui.common.ChartFrame
import com.mrhakan.chartsymbols.ui.common.Choice
import com.mrhakan.chartsymbols.ui.common.PrimaryButton
import com.mrhakan.chartsymbols.ui.common.ScaleBar
import com.mrhakan.chartsymbols.ui.common.SecondaryButton
import com.mrhakan.chartsymbols.ui.common.SubBar
import com.mrhakan.chartsymbols.ui.common.SymbolName
import com.mrhakan.chartsymbols.ui.common.SymbolPlate
import com.mrhakan.chartsymbols.ui.common.SymbolRow
import com.mrhakan.chartsymbols.ui.theme.Chart
import kotlinx.coroutines.delay

@Composable
fun PracticeScreen(
    progress: Progress, scope: Scope, poolSize: (Scope) -> Int, onScope: (Scope) -> Unit,
    onTest: () -> Unit, onSprint: () -> Unit, onHunt: () -> Unit, modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val size = poolSize(scope)
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.widthIn(max = 640.dp).padding(horizontal = 16.dp, vertical = 18.dp)) {
            Text(s.practice, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium, color = Chart.colors.ink)
            Spacer(Modifier.height(18.dp))
            Text(s.scope, style = MaterialTheme.typography.titleSmall, color = Chart.colors.quiet)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Choice(s.scopeAll, scope == Scope.All, { onScope(Scope.All) })
                Choice(s.scopeSheet, scope == Scope.Sheet, { onScope(Scope.Sheet) })
                Choice(s.scopeWeak, scope == Scope.Weak, { onScope(Scope.Weak) })
                Choice(s.scopeStarred, scope == Scope.Starred, { onScope(Scope.Starred) })
                Deck.entries.forEach { d -> Choice(d.title(s.lang), scope == Scope.List(d), { onScope(Scope.List(d)) }) }
            }
            Spacer(Modifier.height(16.dp))
            if (size == 0) {
                Text(
                    if (scope == Scope.Starred) s.scopeEmptyStarred else s.scopeEmptyWeak,
                    Modifier.fillMaxWidth().background(Chart.colors.paper, MaterialTheme.shapes.small).padding(16.dp), style = MaterialTheme.typography.bodyMedium, color = Chart.colors.ink
                )
                Spacer(Modifier.height(16.dp))
            }
            Mode(SymbolCatalog.get("cardinal-north").art, s.testMode, s.testSub, size > 0, onTest)
            Mode(SymbolCatalog.get("light-flashing").art, s.sprint, s.sprintSub(progress.bestSprint), size > 0, onSprint)
            Mode(SymbolCatalog.get("wreck-dangerous").art, s.hunt, s.huntSub(progress.bestHunt), true, onHunt)
        }
    }
}

@Composable
private fun Mode(art: Art, title: String, text: String, enabled: Boolean, onClick: () -> Unit) {
    val alpha = if (enabled) 1f else 0.45f
    HorizontalDivider(color = Chart.colors.rule)
    Row(
        Modifier.fillMaxWidth().clickable(enabled = enabled, role = Role.Button, onClick = onClick).padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically
    ) {
        ArtCanvas(art, Modifier.size(width = 92.dp, height = 78.dp).border(1.dp, Chart.colors.ink.copy(alpha = alpha)), inset = 6f)
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = Chart.colors.ink.copy(alpha = alpha))
            Text(text, style = MaterialTheme.typography.bodyMedium, color = Chart.colors.quiet.copy(alpha = alpha))
        }
    }
}

/** One question: a symbol with four names, or a name with four symbols. */
@Composable
private fun QuestionView(question: Question, chosen: Symbol?, onChoose: (Symbol) -> Unit) {
    val s = LocalStrings.current
    if (question.ask == Ask.NAME) {
        SymbolPlate(question.answer, described = chosen != null)
        Spacer(Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            question.options.forEach { option ->
                val state = answerState(option, question, chosen)
                Row(
                    Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).background(Chart.colors.paper).border(if (state.marked) 2.dp else 1.dp, state.color, MaterialTheme.shapes.medium)
                        .clickable(enabled = chosen == null, role = Role.Button) { onChoose(option) }.heightIn(min = 54.dp).padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SymbolName(option, MaterialTheme.typography.titleMedium, Modifier.weight(1f))
                    AnswerMark(state)
                }
            }
        }
    } else {
        SymbolName(question.answer, MaterialTheme.typography.headlineMedium, Modifier.semantics { heading() })
        Text(s.pickSymbol, style = MaterialTheme.typography.bodyMedium, color = Chart.colors.quiet)
        Spacer(Modifier.height(14.dp))
        question.options.chunked(2).forEach { pair ->
            Row(Modifier.padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { option ->
                    val state = answerState(option, question, chosen)
                    val number = question.options.indexOf(option) + 1
                    Box(
                        Modifier.weight(1f).aspectRatio(1.15f).clip(MaterialTheme.shapes.medium).border(if (state.marked) 3.dp else 1.dp, state.color, MaterialTheme.shapes.medium)
                            .clickable(enabled = chosen == null, role = Role.Button) { onChoose(option) }
                    ) {
                        ArtCanvas(option.art, Modifier.matchParentSize(), inset = 8f, description = if (chosen == null) "$number" else option.name(s.lang))
                        if (state.marked) Box(Modifier.align(Alignment.TopEnd).padding(6.dp).background(Chart.colors.paper, RoundedCornerShape(4.dp)).padding(2.dp)) { AnswerMark(state) }
                    }
                }
            }
        }
    }
}

private class AnswerState(val color: androidx.compose.ui.graphics.Color, val right: Boolean, val wrong: Boolean) { val marked get() = right || wrong }

@Composable
private fun answerState(option: Symbol, question: Question, chosen: Symbol?): AnswerState {
    val right = chosen != null && option.id == question.answer.id
    val wrong = chosen != null && option.id == chosen.id && !right
    return AnswerState(if (right) Chart.colors.right else if (wrong) Chart.colors.wrong else Chart.colors.rule, right, wrong)
}

@Composable
private fun AnswerMark(state: AnswerState) {
    if (state.marked) Icon(if (state.right) Icons.Outlined.Check else Icons.Outlined.Close, null, tint = state.color, modifier = Modifier.size(22.dp))
}

@Composable
fun QuizScreen(run: QuizRun, onChoose: (Symbol) -> Unit, onNext: () -> Unit, onRetry: () -> Unit, onAgain: () -> Unit, onSymbol: (String) -> Unit, onExit: () -> Unit) {
    val s = LocalStrings.current
    BackHandler(onBack = onExit)
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        SubBar(s.testMode, onExit, close = true) {
            if (!run.finished) Text("${run.index + 1} / ${run.questions.size}", Modifier.padding(end = 16.dp), style = MaterialTheme.typography.titleSmall, color = Chart.colors.quiet)
        }
        if (run.finished) { Result(if (run.mistakes.isEmpty()) s.resultAll else s.result(run.right, run.questions.size), null, run.mistakes, onRetry, onAgain, onSymbol, onExit); return@Column }
        ScaleBar((run.index + if (run.chosen != null) 1 else 0).toFloat() / run.questions.size, Modifier.padding(horizontal = 16.dp), segments = run.questions.size)
        Column(Modifier.weight(1f).widthIn(max = 640.dp).verticalScroll(rememberScrollState()).padding(16.dp)) {
            QuestionView(run.current, run.chosen, onChoose)
            if (run.chosen != null) {
                val answer = run.current.answer
                val ok = run.chosen.id == answer.id
                Spacer(Modifier.height(14.dp))
                Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
                    Text(if (ok) s.correct else s.wrongWas(answer.name(s.lang)), style = MaterialTheme.typography.titleMedium, color = if (ok) Chart.colors.right else Chart.colors.wrong)
                    Text(answer.copy(s.lang).tip, style = MaterialTheme.typography.bodyMedium, color = Chart.colors.ink)
                }
            }
        }
        if (run.chosen != null) PrimaryButton(if (run.last) s.seeResult else s.next, onNext, Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp))
    }
}

@Composable
fun SprintScreen(run: Sprint, best: Int, onChoose: (Symbol) -> Unit, onNext: () -> Unit, onTimeUp: () -> Unit, onAgain: () -> Unit, onSymbol: (String) -> Unit, onExit: () -> Unit) {
    val s = LocalStrings.current
    BackHandler(onBack = onExit)
    // Time already used survives rotation; the clock stands still while the answer is shown after a mistake.
    var used by rememberSaveable { mutableLongStateOf(0L) }
    val running = !run.finished && (run.chosen == null || run.chosen.id == run.question.answer.id)
    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        var last = withFrameMillis { it }
        while (used < Sprint.SECONDS * 1000L) withFrameMillis { used += (it - last).coerceAtMost(250); last = it }
        onTimeUp()
    }
    LaunchedEffect(run.question, run.chosen) {
        val chosen = run.chosen ?: return@LaunchedEffect
        delay(if (chosen.id == run.question.answer.id) 280 else 1500)
        if (!run.finished) onNext()
    }
    val left = (Sprint.SECONDS - used / 1000).toInt().coerceAtLeast(0)
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        SubBar(if (run.finished) s.sprint else s.secondsLeft(left), onExit, close = true) {
            if (!run.finished) Text("${run.score}", Modifier.padding(end = 18.dp), style = MaterialTheme.typography.headlineMedium, color = Chart.colors.accent)
        }
        if (run.finished) { Result(s.sprintResult(run.score), if (run.record) s.sprintNewBest else s.sprintBest(best), run.mistakes, null, onAgain, onSymbol, onExit); return@Column }
        ScaleBar(1f - used / (Sprint.SECONDS * 1000f), Modifier.padding(horizontal = 16.dp), segments = 12, animate = false)
        Column(Modifier.weight(1f).widthIn(max = 640.dp).verticalScroll(rememberScrollState()).padding(16.dp)) { QuestionView(run.question, run.chosen, onChoose) }
    }
}

@Composable
private fun Result(title: String, note: String?, mistakes: List<Symbol>, onRetry: (() -> Unit)?, onAgain: () -> Unit, onSymbol: (String) -> Unit, onExit: () -> Unit) {
    val s = LocalStrings.current
    Column(Modifier.fillMaxSize().widthIn(max = 640.dp).verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text(title, Modifier.padding(top = 12.dp).semantics { heading() }, style = MaterialTheme.typography.displaySmall, color = Chart.colors.ink)
        if (note != null) Text(note, style = MaterialTheme.typography.titleMedium, color = Chart.colors.accent)
        Spacer(Modifier.height(20.dp))
        if (mistakes.isNotEmpty() && onRetry != null) { PrimaryButton(s.retryMistakes, onRetry, Modifier.fillMaxWidth()); Spacer(Modifier.height(10.dp)); SecondaryButton(s.again2, onAgain, Modifier.fillMaxWidth()) }
        else PrimaryButton(s.again2, onAgain, Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        SecondaryButton(s.finish, onExit, Modifier.fillMaxWidth())
        if (mistakes.isNotEmpty()) {
            Spacer(Modifier.height(26.dp))
            Text(s.mistakes, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall, color = Chart.colors.ink)
            mistakes.forEach { HorizontalDivider(color = Chart.colors.rule); SymbolRow(it, { onSymbol(it.id) }) }
        }
    }
}
