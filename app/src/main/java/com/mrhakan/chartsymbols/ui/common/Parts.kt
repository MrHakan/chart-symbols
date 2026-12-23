package com.mrhakan.chartsymbols.ui.common

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mrhakan.chartsymbols.art.Ink
import com.mrhakan.chartsymbols.catalog.Lamp
import com.mrhakan.chartsymbols.catalog.Rhythm
import com.mrhakan.chartsymbols.catalog.Section
import com.mrhakan.chartsymbols.catalog.Symbol
import com.mrhakan.chartsymbols.ui.LocalStrings
import com.mrhakan.chartsymbols.ui.theme.Chart

/**
 * The border of a paper chart: an outer and an inner neat line with a graduated scale between them,
 * alternating black and white.
 */
@Composable
fun ChartFrame(modifier: Modifier = Modifier, band: Dp = 7.dp, content: @Composable BoxScope.() -> Unit) {
    val ink = Chart.colors.ink; val paper = Chart.colors.paper
    Box(modifier) {
        Canvas(Modifier.matchParentSize()) {
            val b = band.toPx(); val line = 1.dp.toPx()
            drawRect(paper)
            fun graduate(length: Float, segment: (Float, Float) -> Unit) {
                val count = maxOf(4, Math.round((length - 2 * b) / 26.dp.toPx()))
                val step = (length - 2 * b) / count
                for (i in 0 until count step 2) segment(b + i * step, step)
            }
            val inset = b * 0.32f; val thick = b * 0.36f
            graduate(size.width) { at, len ->
                drawRect(ink, Offset(at, inset), Size(len, thick)); drawRect(ink, Offset(at, size.height - inset - thick), Size(len, thick))
            }
            graduate(size.height) { at, len ->
                drawRect(ink, Offset(inset, at), Size(thick, len)); drawRect(ink, Offset(size.width - inset - thick, at), Size(thick, len))
            }
            drawRect(ink, Offset(line / 2, line / 2), Size(size.width - line, size.height - line), style = Stroke(line))
            drawRect(ink, Offset(b - line, b - line), Size(size.width - 2 * (b - line), size.height - 2 * (b - line)), style = Stroke(line))
        }
        Box(Modifier.padding(band), content = content)
    }
}

/** Progress drawn as the linear scale of a chart. */
@Composable
fun ScaleBar(fraction: Float, modifier: Modifier = Modifier, segments: Int = 10, height: Dp = 8.dp, animate: Boolean = true) {
    val target = fraction.coerceIn(0f, 1f)
    val shown by animateFloatAsState(target, tween(if (animate) 350 else 0), label = "scale")
    val ink = Chart.colors.ink; val rule = Chart.colors.rule; val paper = Chart.colors.paper; val accent = Chart.colors.accent
    Canvas(modifier.fillMaxWidth().height(height).semantics { progressBarRangeInfo = ProgressBarRangeInfo(target, 0f..1f) }) {
        val line = 1.dp.toPx(); val step = size.width / segments
        drawRect(paper)
        for (i in 0 until segments step 2) drawRect(rule, Offset(i * step, 0f), Size(step, size.height))
        drawRect(accent, Offset.Zero, Size(size.width * shown, size.height))
        drawRect(ink, Offset(line / 2, line / 2), Size(size.width - line, size.height - line), style = Stroke(line))
    }
}

/** Symbol in a chart frame, the large view used on cards. */
@Composable
fun SymbolPlate(symbol: Symbol, modifier: Modifier = Modifier, described: Boolean = true) {
    val s = LocalStrings.current
    ChartFrame(modifier.fillMaxWidth().aspectRatio(1.45f)) {
        ArtCanvas(symbol.art, Modifier.fillMaxSize(), inset = 9f, description = if (described) symbol.name(s.lang) else s.whatIsThis)
        if (symbol.rhythm != null) LampView(symbol.rhythm, Modifier.align(Alignment.BottomEnd).padding(10.dp).size(30.dp))
    }
}

/** A lamp that shows the light character in real time. */
@Composable
fun LampView(rhythm: Rhythm, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val animated = remember {
        android.provider.Settings.Global.getFloat(context.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
    }
    var seconds by remember(rhythm) { mutableFloatStateOf(0f) }
    if (animated) LaunchedEffect(rhythm) {
        val start = withFrameNanos { it }
        while (true) withFrameNanos { seconds = ((it - start) / 1_000_000_000.0 % rhythm.period).toFloat() }
    }
    val lit = rhythm.isLit(seconds)
    val label = "${LocalStrings.current.lampOn}: ${rhythm.label}"
    val lamp = when (rhythm.lamp) {
        Lamp.WHITE -> Color(0xFFFFF3C4); Lamp.RED -> Color(0xFFFF4B4B); Lamp.GREEN -> Color(0xFF3BE07F); Lamp.YELLOW -> Color(0xFFFFC21A)
    }
    val night = Chart.colors[Ink.DARK]; val quiet = Chart.colors.quiet
    Canvas(modifier.semantics { contentDescription = label }) {
        val r = size.minDimension / 2
        drawCircle(night, r)
        if (lit) { drawCircle(lamp.copy(alpha = 0.28f), r * 0.86f); drawCircle(lamp, r * 0.5f) } else drawCircle(quiet.copy(alpha = 0.5f), r * 0.5f, style = Stroke(r * 0.08f))
    }
}

/** Symbol name, set in sloping type when the thing itself is water or afloat. */
@Composable
fun SymbolName(symbol: Symbol, style: TextStyle, modifier: Modifier = Modifier, color: Color = Chart.colors.ink, maxLines: Int = Int.MAX_VALUE, textAlign: TextAlign? = null) {
    Text(
        symbol.name(LocalStrings.current.lang), modifier, color = color, maxLines = maxLines, overflow = TextOverflow.Ellipsis, textAlign = textAlign,
        style = if (symbol.sloping) style.copy(fontStyle = FontStyle.Italic) else style
    )
}

/** "INT 1 K28", "ECDIS" or a note that the abbreviation is national. */
@Composable
fun refLabel(symbol: Symbol): String = when {
    symbol.section == Section.ECDIS -> "ECDIS (S-52)"
    symbol.ref.isEmpty() -> LocalStrings.current.national
    else -> "INT 1  ${symbol.ref}"
}

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) = Button(
    onClick, modifier.heightIn(min = 52.dp), enabled, shape = RoundedCornerShape(8.dp), contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    colors = ButtonDefaults.buttonColors(containerColor = Chart.colors.accent, contentColor = Chart.colors.onAccent)
) { Text(text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center) }

@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) = OutlinedButton(
    onClick, modifier.heightIn(min = 52.dp), shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, Chart.colors.quiet), contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    colors = ButtonDefaults.outlinedButtonColors(contentColor = Chart.colors.ink)
) { Text(text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center) }

@Composable
fun StarButton(starred: Boolean, onToggle: () -> Unit) {
    val s = LocalStrings.current
    IconButton(onToggle) {
        Icon(if (starred) Icons.Filled.Star else Icons.Outlined.StarBorder, if (starred) s.unstar else s.star, tint = if (starred) Chart.colors.accent else Chart.colors.quiet)
    }
}

/** Plain top bar for screens opened on top of the main four. */
@Composable
fun SubBar(title: String, onBack: () -> Unit, modifier: Modifier = Modifier, close: Boolean = false, actions: @Composable RowScope.() -> Unit = {}) {
    val s = LocalStrings.current
    Row(modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onBack) { Icon(if (close) Icons.Outlined.Close else Icons.AutoMirrored.Outlined.ArrowBack, if (close) s.close else s.back, tint = Chart.colors.ink) }
        Text(title, Modifier.weight(1f).padding(horizontal = 4.dp).semantics { heading() }, style = MaterialTheme.typography.titleLarge, color = Chart.colors.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
        actions()
    }
}

@Composable
fun Choice(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier.clip(shape).background(if (selected) Chart.colors.ink else Chart.colors.paper).border(1.dp, if (selected) Chart.colors.ink else Chart.colors.rule, shape)
            .clickable(role = Role.RadioButton, onClick = onClick).semantics { this.selected(selected) }.heightIn(min = 44.dp).padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) { Text(text, style = MaterialTheme.typography.titleSmall, color = if (selected) Chart.colors.paper else Chart.colors.ink, textAlign = TextAlign.Center) }
}

private fun androidx.compose.ui.semantics.SemanticsPropertyReceiver.selected(value: Boolean) { set(androidx.compose.ui.semantics.SemanticsProperties.Selected, value) }

/** Small symbol row used for mistakes and look-alikes. */
@Composable
fun SymbolRow(symbol: Symbol, onClick: () -> Unit, modifier: Modifier = Modifier, trailing: @Composable (() -> Unit)? = null) {
    Row(
        modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ArtCanvas(symbol.art, Modifier.size(width = 76.dp, height = 58.dp).border(1.dp, Chart.colors.rule), inset = 6f)
        Column(Modifier.weight(1f)) {
            SymbolName(symbol, MaterialTheme.typography.titleMedium, maxLines = 2)
            Text(refLabel(symbol), style = MaterialTheme.typography.bodySmall, color = Chart.colors.quiet)
        }
        trailing?.invoke()
    }
}

