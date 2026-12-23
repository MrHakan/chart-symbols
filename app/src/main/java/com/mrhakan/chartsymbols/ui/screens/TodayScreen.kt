package com.mrhakan.chartsymbols.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mrhakan.chartsymbols.art.Ink
import com.mrhakan.chartsymbols.catalog.Deck
import com.mrhakan.chartsymbols.catalog.Lang
import com.mrhakan.chartsymbols.catalog.Section
import com.mrhakan.chartsymbols.catalog.SymbolCatalog
import com.mrhakan.chartsymbols.chart.KnowledgeChart
import com.mrhakan.chartsymbols.chart.Shape
import com.mrhakan.chartsymbols.chart.soundingOf
import com.mrhakan.chartsymbols.study.CardState
import com.mrhakan.chartsymbols.study.Progress
import com.mrhakan.chartsymbols.study.Schedule
import com.mrhakan.chartsymbols.ui.LocalStrings
import com.mrhakan.chartsymbols.ui.common.ChartFrame
import com.mrhakan.chartsymbols.ui.common.PrimaryButton
import com.mrhakan.chartsymbols.ui.common.ScaleBar
import com.mrhakan.chartsymbols.ui.common.SecondaryButton
import com.mrhakan.chartsymbols.ui.theme.ArchivoWide
import com.mrhakan.chartsymbols.ui.theme.Chart
import com.mrhakan.chartsymbols.ui.theme.LocalLettering
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun TodayScreen(
    progress: Progress, today: Long,
    onStudy: (extra: Boolean) -> Unit, onDeck: (Deck) -> Unit, onSymbol: (String) -> Unit, onSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val due = remember(progress, today) { Schedule.due(progress, today).size }
    val new = remember(progress, today) { Schedule.newToday(progress, today).size }
    val unseen = remember(progress) { Schedule.unseen(progress).size }

    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.widthIn(max = 640.dp).padding(horizontal = 14.dp).padding(top = 10.dp, bottom = 24.dp)) {
            KnowledgeMap(progress.cards, onSymbol, onSettings)

            Spacer(Modifier.height(18.dp))
            if (due + new > 0) {
                Text(s.dueAndNew(due, new), Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium, color = Chart.colors.ink)
                Streak(progress, today)
                Spacer(Modifier.height(14.dp))
                PrimaryButton(s.start, { onStudy(false) }, Modifier.fillMaxWidth())
            } else {
                val nextDue = progress.cards.values.filter { it.due > today }.minOfOrNull { it.due }?.let { (it - today).toInt() }
                Text(s.allDone, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium, color = Chart.colors.ink)
                Text(s.allDoneSub(nextDue), style = MaterialTheme.typography.bodyMedium, color = Chart.colors.quiet)
                Streak(progress, today)
                if (unseen > 0) { Spacer(Modifier.height(14.dp)); SecondaryButton(s.studyAhead, { onStudy(true) }, Modifier.fillMaxWidth()) }
            }

            Spacer(Modifier.height(30.dp))
            Text(s.sheetTitle, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall, color = Chart.colors.ink)
            Text(s.sheetSub, style = MaterialTheme.typography.bodyMedium, color = Chart.colors.quiet)
            Spacer(Modifier.height(6.dp))
            Deck.entries.forEach { deck ->
                val symbols = SymbolCatalog.deck(deck)
                val learned = Schedule.learned(progress, symbols)
                HorizontalDivider(color = Chart.colors.rule)
                Column(Modifier.fillMaxWidth().clickable { onDeck(deck) }.padding(vertical = 13.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(deck.title(s.lang), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, color = Chart.colors.ink)
                        Spacer(Modifier.width(12.dp))
                        Text(s.learnedOf(learned, symbols.size), style = MaterialTheme.typography.bodySmall, color = Chart.colors.quiet)
                    }
                    Spacer(Modifier.height(8.dp))
                    ScaleBar(learned.toFloat() / symbols.size, segments = symbols.size, height = 7.dp)
                }
            }
            HorizontalDivider(color = Chart.colors.rule)
        }
    }
}

@Composable
private fun Streak(progress: Progress, today: Long) {
    val s = LocalStrings.current
    val days = progress.streak(today)
    Text(if (days > 0) s.streak(days) else s.streakNone, style = MaterialTheme.typography.bodyMedium, color = Chart.colors.quiet)
}

private class DrawnShape(val fill: Path, val line: Path)

private fun Shape.toPaths(): DrawnShape {
    val fill = Path(); val line = Path()
    for (p in fills) {
        fill.moveTo(p[0], p[1]); var i = 2
        while (i < p.size) { fill.lineTo(p[i], p[i + 1]); i += 2 }
        fill.close()
    }
    var i = 0
    while (i + 3 < lines.size) { line.moveTo(lines[i], lines[i + 1]); line.lineTo(lines[i + 2], lines[i + 3]); i += 4 }
    return DrawnShape(fill, line)
}

private class DrawnChart(val foreshore: DrawnShape, val shoal: DrawnShape, val shallow: DrawnShape, val deep: DrawnShape, val chart: KnowledgeChart)

/** The home screen's chart: a survey of what the user knows. Tapping a position opens its symbol. */
@Composable
fun KnowledgeMap(cards: Map<String, CardState>, onSymbol: (String) -> Unit, onSettings: () -> Unit, modifier: Modifier = Modifier) {
    val s = LocalStrings.current
    val colors = Chart.colors
    val lettering = LocalLettering.current
    var drawn by remember { mutableStateOf<DrawnChart?>(null) }
    LaunchedEffect(cards) {
        drawn = withContext(Dispatchers.Default) {
            KnowledgeChart.survey(cards).let { DrawnChart(it.foreshore.toPaths(), it.shoal.toPaths(), it.shallow.toPaths(), it.deep.toPaths(), it) }
        }
    }
    val summary = if (cards.isEmpty()) s.knowledgeEmpty(SymbolCatalog.all.size) else s.knowledgeSub(cards.size, SymbolCatalog.all.size)
    ChartFrame(modifier.fillMaxWidth()) {
        Column {
            Box(Modifier.fillMaxWidth().aspectRatio(KnowledgeChart.WIDTH / KnowledgeChart.HEIGHT)) {
                Canvas(
                    Modifier.fillMaxSize().semantics { contentDescription = "${s.knowledgeTitle}. $summary" }.pointerInput(Unit) {
                        detectTapGestures { p ->
                            val unit = size.width / KnowledgeChart.WIDTH
                            if (p.y / unit < KnowledgeChart.ROWS + 0.3f) onSymbol(KnowledgeChart.nearest(p.x / unit, p.y / unit).symbol.id)
                        }
                    }
                ) {
                    drawRect(colors[Ink.PAPER])
                    // Kept off the lower edge, which is open sea and joins the title block.
                    drawRect(colors[Ink.LAND], size = size.copy(height = size.height - 2.dp.toPx()))
                    val d = drawn ?: return@Canvas
                    val unit = size.width / KnowledgeChart.WIDTH
                    withTransform({ scale(unit, unit, Offset.Zero) }) {
                        drawPath(d.foreshore.fill, colors[Ink.FORESHORE]); drawPath(d.shoal.fill, colors[Ink.SHOAL])
                        drawPath(d.shallow.fill, colors[Ink.SHALLOW]); drawPath(d.deep.fill, colors[Ink.PAPER])
                        val thin = Stroke(0.7.dp.toPx() / unit, cap = StrokeCap.Round); val blue = Stroke(0.9.dp.toPx() / unit, cap = StrokeCap.Round)
                        drawPath(d.shoal.line, colors[Ink.BLACK].copy(alpha = 0.45f), style = thin)
                        drawPath(d.shallow.line, colors[Ink.CONTOUR], style = blue); drawPath(d.deep.line, colors[Ink.CONTOUR], style = blue)
                        drawPath(d.foreshore.line, colors[Ink.BLACK], style = Stroke(1.5.dp.toPx() / unit, cap = StrokeCap.Round))
                    }
                    // Lettering is set in pixels: glyph spacing is rounded at tiny sizes, which would run digits together.
                    drawIntoCanvas { canvas ->
                        val native = canvas.nativeCanvas
                        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG or android.graphics.Paint.SUBPIXEL_TEXT_FLAG).apply { textAlign = android.graphics.Paint.Align.CENTER }
                        paint.letterSpacing = 0.16f; paint.textSize = 0.56f * unit
                        for (name in d.chart.names) {
                            // Land names upright, water names sloping: the lettering changes as an area is learned.
                            paint.typeface = if (name.afloat) lettering.slopingBold else lettering.uprightBold
                            paint.color = (if (name.afloat) colors[Ink.CONTOUR] else colors[Ink.BLACK].copy(alpha = 0.55f)).toArgb()
                            val text = shortName(name.section, s.lang == Lang.TR)
                            val half = paint.measureText(text) / 2 + 0.3f * unit
                            native.drawText(text, (name.x * unit).coerceIn(half, size.width - half), (name.y + 0.2f) * unit, paint)
                        }
                        paint.letterSpacing = 0f; paint.typeface = lettering.sloping; paint.textSize = 0.58f * unit
                        for (st in KnowledgeChart.stations) {
                            val depth = soundingOf(cards[st.symbol.id])
                            if (depth == null) drawCircle(colors[Ink.BLACK].copy(alpha = 0.22f), 0.055f * unit, Offset(st.x * unit, st.y * unit))
                            else { paint.color = colors[Ink.BLACK].toArgb(); native.drawText(depth.toString(), st.x * unit, (st.y + 0.21f) * unit, paint) }
                        }
                    }
                }
            }
            // Title block, in the open sea at the foot of the chart
            Row(Modifier.fillMaxWidth().padding(start = 12.dp, end = 2.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(s.knowledgeTitle, style = MaterialTheme.typography.titleSmall.copy(fontFamily = ArchivoWide), color = colors.ink)
                    Text(summary, style = MaterialTheme.typography.bodySmall, color = colors.ink)
                }
                IconButton(onSettings) { Icon(Icons.Outlined.Settings, s.settings, tint = colors.ink) }
            }
        }
    }
}

private fun shortName(section: Section, turkish: Boolean): String = when (section) {
    Section.E -> if (turkish) "KARA İŞARETLERİ" else "LANDMARKS"
    Section.F -> if (turkish) "LİMANLAR" else "PORTS"
    Section.J -> if (turkish) "DENİZ TABANI" else "SEABED"
    Section.K -> if (turkish) "TEHLİKELER" else "DANGERS"
    Section.L -> if (turkish) "AÇIK DENİZ" else "OFFSHORE"
    Section.M -> if (turkish) "ROTALAR" else "ROUTES"
    Section.N -> if (turkish) "ALANLAR" else "AREAS"
    Section.P -> if (turkish) "FENERLER" else "LIGHTS"
    Section.Q -> if (turkish) "ŞAMANDIRALAR" else "BUOYS"
    Section.ECDIS -> "ECDIS"
    else -> section.letter
}
