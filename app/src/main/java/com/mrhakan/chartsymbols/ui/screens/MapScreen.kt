package com.mrhakan.chartsymbols.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mrhakan.chartsymbols.art.Ink
import com.mrhakan.chartsymbols.catalog.SymbolCatalog
import com.mrhakan.chartsymbols.chart.PracticeChart
import com.mrhakan.chartsymbols.chart.Target
import com.mrhakan.chartsymbols.study.Hunt
import com.mrhakan.chartsymbols.ui.LocalStrings
import com.mrhakan.chartsymbols.ui.common.ChartFrame
import com.mrhakan.chartsymbols.ui.common.PrimaryButton
import com.mrhakan.chartsymbols.ui.common.SecondaryButton
import com.mrhakan.chartsymbols.ui.common.SymbolName
import com.mrhakan.chartsymbols.ui.common.drawOps
import com.mrhakan.chartsymbols.ui.theme.Chart
import com.mrhakan.chartsymbols.ui.theme.LocalLettering
import kotlinx.coroutines.delay

/** The practice chart: tap to explore, or find ten named symbols. */
@Composable
fun MapScreen(hunt: Hunt?, onStart: () -> Unit, onTap: (String?) -> Unit, onNext: () -> Unit, onStop: () -> Unit, onSymbol: (String) -> Unit, modifier: Modifier = Modifier) {
    val s = LocalStrings.current
    var picked by rememberSaveable { mutableStateOf<String?>(null) }
    if (hunt != null) BackHandler(onBack = onStop)
    LaunchedEffect(hunt?.index, hunt?.found) { if (hunt != null && hunt.found) { delay(if (hunt.revealed) 2200 else 900); onNext() } }

    val marked: Target? = when {
        hunt != null -> hunt.target.takeIf { hunt.found && !hunt.finished }
        else -> PracticeChart.targets.firstOrNull { it.symbol.id == picked }
    }
    Column(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxWidth().background(Chart.colors.wash).padding(horizontal = 16.dp, vertical = 10.dp).heightIn(min = 76.dp), verticalArrangement = Arrangement.Center) {
            when {
                hunt == null -> Row(verticalAlignment = Alignment.CenterVertically) {
                    val symbol = picked?.let { SymbolCatalog.find(it) }
                    Column(Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite }) {
                        if (symbol == null) Text(s.chartExplore, style = MaterialTheme.typography.titleMedium, color = Chart.colors.ink)
                        else SymbolName(symbol, MaterialTheme.typography.titleLarge, maxLines = 2)
                        if (symbol == null) Text(s.chartNote, style = MaterialTheme.typography.bodySmall, color = Chart.colors.quiet)
                        else TextButton({ onSymbol(symbol.id) }, contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) { Text(s.openCard, color = Chart.colors.accent, style = MaterialTheme.typography.titleSmall) }
                    }
                }
                hunt.finished -> {
                    Text(s.huntResult(hunt.score, hunt.targets.size), style = MaterialTheme.typography.titleLarge, color = Chart.colors.ink)
                }
                else -> Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
                    Row { Text(s.find, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall, color = Chart.colors.accent); Text("${hunt.index + 1} / ${hunt.targets.size}", style = MaterialTheme.typography.titleSmall, color = Chart.colors.quiet) }
                    SymbolName(hunt.target.symbol, MaterialTheme.typography.titleLarge, maxLines = 2)
                    val note = when {
                        hunt.revealed -> s.huntReveal
                        hunt.found -> s.correct
                        hunt.wrong == "" -> s.huntNothing
                        hunt.wrong != null -> s.huntWrong(SymbolCatalog.get(hunt.wrong).name(s.lang))
                        else -> null
                    }
                    if (note != null) Text(note, style = MaterialTheme.typography.bodyMedium, color = if (hunt.found && !hunt.revealed) Chart.colors.right else Chart.colors.wrong)
                }
            }
        }
        ChartFrame(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 6.dp)) {
            ChartView(marked, alarm = hunt?.revealed == true) { target -> if (hunt == null) picked = target?.symbol?.id else if (!hunt.finished) onTap(target?.symbol?.id) }
        }
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (hunt == null) PrimaryButton(s.startHunt, { picked = null; onStart() }, Modifier.weight(1f))
            else {
                SecondaryButton(if (hunt.finished) s.close else s.stopHunt, onStop, Modifier.weight(1f))
                if (hunt.finished) PrimaryButton(s.again2, onStart, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ChartView(marked: Target?, alarm: Boolean, onTap: (Target?) -> Unit) {
    val colors = Chart.colors
    val lettering = LocalLettering.current
    val s = LocalStrings.current
    val tap by rememberUpdatedState(onTap)
    BoxWithConstraints(Modifier.fillMaxSize().clipToBounds()) {
        val density = LocalDensity.current
        val w = with(density) { maxWidth.toPx() }; val h = with(density) { maxHeight.toPx() }
        // Start with the chart filling the width; zooming out shows all of it.
        val fit = minOf(w / PracticeChart.WIDTH, h / PracticeChart.HEIGHT)
        val fill = maxOf(w / PracticeChart.WIDTH, h / PracticeChart.HEIGHT)
        var scale by rememberSaveable(fit) { mutableFloatStateOf(fill) }
        var x by rememberSaveable(fit) { mutableFloatStateOf((w - PracticeChart.WIDTH * fill) / 2) }
        var y by rememberSaveable(fit) { mutableFloatStateOf(0f) }

        fun place(nx: Float, ny: Float, ns: Float) {
            scale = ns
            val cw = PracticeChart.WIDTH * ns; val ch = PracticeChart.HEIGHT * ns
            x = if (cw <= w) (w - cw) / 2 else nx.coerceIn(w - cw, 0f)
            y = if (ch <= h) (h - ch) / 2 else ny.coerceIn(h - ch, 0f)
        }
        // Bring a found or revealed symbol into view.
        LaunchedEffect(marked) {
            val t = marked ?: return@LaunchedEffect
            val px = t.x * scale + x; val py = t.y * scale + y
            val m = 60f * density.density
            if (px < m || px > w - m || py < m || py > h - m) place(w / 2 - t.x * scale, h / 2 - t.y * scale, scale)
        }
        Canvas(
            Modifier.fillMaxSize()
                .semantics { contentDescription = s.chartNote }
                .pointerInput(fit) {
                    detectTransformGestures { centroid, pan, zoom, _ ->
                        val ns = (scale * zoom).coerceIn(fit, fill * 4.5f)
                        val k = ns / scale
                        place(centroid.x - (centroid.x - x) * k + pan.x, centroid.y - (centroid.y - y) * k + pan.y, ns)
                    }
                }
                .pointerInput(fit) {
                    detectTapGestures(
                        onDoubleTap = { p ->
                            val ns = if (scale < fill * 1.9f) fill * 2.2f else fill
                            val k = ns / scale
                            place(p.x - (p.x - x) * k, p.y - (p.y - y) * k, ns)
                        },
                        onTap = { p -> tap(PracticeChart.hit((p.x - x) / scale, (p.y - y) / scale, slack = 14f * density.density / scale)) }
                    )
                }
        ) {}
        Canvas(
            Modifier.fillMaxSize().graphicsLayer { scaleX = scale / fit; scaleY = scale / fit; translationX = x; translationY = y; transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0f) }
        ) {
            withTransform({ scale(fit, fit, Offset.Zero) }) { drawOps(PracticeChart.art.ops, colors, lettering) }
        }
        if (marked != null) {
            val pulse by rememberInfiniteTransition(label = "mark").animateFloat(0f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "mark")
            Canvas(Modifier.fillMaxSize()) {
                val c = Offset(marked.x * scale + x, marked.y * scale + y)
                val r = marked.radius * scale + 6.dp.toPx() + pulse * 5.dp.toPx()
                drawCircle(colors[Ink.PAPER].copy(alpha = 0.7f), r, c, style = Stroke(6.dp.toPx()))
                drawCircle(if (alarm) colors.wrong else colors.accent, r, c, style = Stroke(3.dp.toPx()))
            }
        }
    }
}
