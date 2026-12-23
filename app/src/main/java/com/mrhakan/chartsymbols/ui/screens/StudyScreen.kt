package com.mrhakan.chartsymbols.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.key
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mrhakan.chartsymbols.catalog.Lang
import com.mrhakan.chartsymbols.catalog.Symbol
import com.mrhakan.chartsymbols.study.CardState
import com.mrhakan.chartsymbols.study.Grade
import com.mrhakan.chartsymbols.study.Schedule
import com.mrhakan.chartsymbols.study.Session
import com.mrhakan.chartsymbols.study.Turn
import com.mrhakan.chartsymbols.ui.LocalStrings
import com.mrhakan.chartsymbols.ui.common.PrimaryButton
import com.mrhakan.chartsymbols.ui.common.ScaleBar
import com.mrhakan.chartsymbols.ui.common.SubBar
import com.mrhakan.chartsymbols.ui.common.SymbolName
import com.mrhakan.chartsymbols.ui.common.SymbolPlate
import com.mrhakan.chartsymbols.ui.common.refLabel
import com.mrhakan.chartsymbols.ui.theme.Chart

@Composable
fun StudyScreen(session: Session, stateOf: (Symbol) -> CardState?, onMet: () -> Unit, onGrade: (Grade) -> Unit, onExit: () -> Unit) {
    val s = LocalStrings.current
    BackHandler(onBack = onExit)
    val turn = session.current
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        SubBar(if (turn is Turn.Meet) s.newSymbol else if (turn == null) s.studyDone else s.whatIsThis, onExit, close = true) {
            Text("${session.done} / ${session.total}", Modifier.padding(end = 16.dp), style = MaterialTheme.typography.titleSmall, color = Chart.colors.quiet)
        }
        ScaleBar(if (session.total == 0) 1f else session.done.toFloat() / session.total, Modifier.padding(horizontal = 16.dp), segments = 12)
        if (turn == null) { StudyDone(session.done, onExit); return@Column }

        key(session.done, session.queue.size, turn) {
            var shown by rememberSaveable { mutableStateOf(turn is Turn.Meet) }
            Column(
                Modifier.weight(1f).widthIn(max = 640.dp).verticalScroll(rememberScrollState()).padding(16.dp)
            ) {
                SymbolPlate(turn.symbol, described = shown)
                if (shown) { Spacer(Modifier.height(18.dp)); Explanation(turn.symbol, Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
            }
            Column(Modifier.widthIn(max = 640.dp).fillMaxWidth().background(Chart.colors.wash).padding(horizontal = 16.dp, vertical = 12.dp)) {
                when {
                    turn is Turn.Meet -> PrimaryButton(s.understood, onMet, Modifier.fillMaxWidth())
                    !shown -> PrimaryButton(s.showAnswer, { shown = true }, Modifier.fillMaxWidth())
                    else -> GradeRow(stateOf(turn.symbol), onGrade)
                }
            }
        }
    }
}

/** Name, number, meaning and how to tell the symbol from its look-alikes. */
@Composable
fun Explanation(symbol: Symbol, modifier: Modifier = Modifier) {
    val s = LocalStrings.current
    val text = symbol.copy(s.lang)
    val other = symbol.name(if (s.lang == Lang.TR) Lang.EN else Lang.TR)
    Column(modifier) {
        Text(refLabel(symbol), style = MaterialTheme.typography.titleSmall, color = Chart.colors.accent)
        Spacer(Modifier.height(4.dp))
        SymbolName(symbol, MaterialTheme.typography.headlineMedium, Modifier.semantics { heading() })
        Text(other, style = MaterialTheme.typography.bodyMedium, color = Chart.colors.quiet)
        Spacer(Modifier.height(12.dp))
        Text(text.meaning, style = MaterialTheme.typography.bodyLarge, color = Chart.colors.ink)
        Spacer(Modifier.height(16.dp))
        Column(Modifier.fillMaxWidth().background(Chart.colors.paper, RoundedCornerShape(6.dp)).border(1.dp, Chart.colors.rule, RoundedCornerShape(6.dp)).padding(14.dp)) {
            Text(s.tellApart, style = MaterialTheme.typography.titleSmall, color = Chart.colors.ink)
            Spacer(Modifier.height(3.dp))
            Text(text.tip, style = MaterialTheme.typography.bodyMedium, color = Chart.colors.ink)
        }
    }
}

@Composable
private fun GradeRow(state: CardState?, onGrade: (Grade) -> Unit) {
    val s = LocalStrings.current
    val names = listOf(Grade.AGAIN to s.again, Grade.HARD to s.hard, Grade.GOOD to s.good, Grade.EASY to s.easy)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        // Four in a row when the words fit, two by two with large text or on narrow screens.
        val perRow = if (maxWidth / LocalDensity.current.fontScale < 330.dp) 2 else 4
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            names.chunked(perRow).forEach { row -> GradeButtons(row, state, onGrade) }
        }
    }
}

@Composable
private fun GradeButtons(names: List<Pair<Grade, String>>, state: CardState?, onGrade: (Grade) -> Unit) {
    val s = LocalStrings.current
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for ((grade, name) in names) {
            val main = grade == Grade.GOOD
            val shape = RoundedCornerShape(8.dp)
            val fg = if (main) Chart.colors.onAccent else if (grade == Grade.AGAIN) Chart.colors.wrong else Chart.colors.ink
            Column(
                Modifier.weight(1f).clip(shape).background(if (main) Chart.colors.accent else Chart.colors.paper)
                    .border(1.dp, if (main) Color.Transparent else if (grade == Grade.AGAIN) Chart.colors.wrong else Chart.colors.quiet, shape)
                    .clickable(role = Role.Button) { onGrade(grade) }.heightIn(min = 58.dp).padding(horizontal = 4.dp, vertical = 9.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
            ) {
                Text(name, style = MaterialTheme.typography.titleSmall, color = fg, textAlign = TextAlign.Center, maxLines = 1)
                Text(s.inDays(Schedule.waitDays(state, grade)), style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.85f), textAlign = TextAlign.Center, maxLines = 1)
            }
        }
    }
}

@Composable
private fun StudyDone(count: Int, onExit: () -> Unit) {
    val s = LocalStrings.current
    Column(Modifier.fillMaxSize().widthIn(max = 640.dp).padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text("$count", style = MaterialTheme.typography.displaySmall, color = Chart.colors.accent)
        Text(s.studyDoneSub(count), style = MaterialTheme.typography.headlineSmall, color = Chart.colors.ink)
        Spacer(Modifier.height(24.dp))
        PrimaryButton(s.finish, onExit, Modifier.fillMaxWidth())
    }
}
