package com.mrhakan.chartsymbols.ui.common

import android.graphics.Matrix as NativeMatrix
import android.graphics.Paint
import android.util.LruCache
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.mrhakan.chartsymbols.art.Anchor
import com.mrhakan.chartsymbols.art.Art
import com.mrhakan.chartsymbols.art.Cap
import com.mrhakan.chartsymbols.art.Op
import com.mrhakan.chartsymbols.art.PathOp
import com.mrhakan.chartsymbols.art.TextOp
import com.mrhakan.chartsymbols.art.Xf
import com.mrhakan.chartsymbols.ui.theme.ChartColors
import com.mrhakan.chartsymbols.ui.theme.Lettering
import com.mrhakan.chartsymbols.ui.theme.LocalChartColors
import com.mrhakan.chartsymbols.ui.theme.LocalLettering

private val parsed = LruCache<String, Path>(3000)

private fun pathOf(d: String): Path = parsed[d] ?: PathParser().parsePathString(d).toPath().also { parsed.put(d, it) }

private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG)

private fun Xf.toMatrix() = Matrix().also { m ->
    m[0, 0] = a; m[0, 1] = b; m[1, 0] = c; m[1, 1] = d; m[3, 0] = e; m[3, 1] = f
}

/** Draws symbol operations in their own units at the current transform. */
fun DrawScope.drawOps(ops: List<Op>, colors: ChartColors, lettering: Lettering, tint: Color? = null) {
    for (op in ops) when (op) {
        is PathOp -> withTransform({ if (!op.xf.isIdentity) transform(op.xf.toMatrix()) }) {
            val path = pathOf(op.d)
            op.fill?.let { drawPath(path, tint ?: colors[it]) }
            op.stroke?.let {
                drawPath(
                    path, tint ?: colors[it],
                    style = Stroke(
                        width = op.width,
                        cap = if (op.cap == Cap.ROUND) StrokeCap.Round else StrokeCap.Butt,
                        join = StrokeJoin.Round,
                        pathEffect = if (op.dash.isEmpty()) null else PathEffect.dashPathEffect(op.dash.toFloatArray())
                    )
                )
            }
        }
        is TextOp -> drawIntoCanvas { canvas ->
            textPaint.typeface = when {
                op.italic && op.bold -> lettering.slopingBold
                op.italic -> lettering.sloping
                op.bold -> lettering.uprightBold
                else -> lettering.upright
            }
            textPaint.textSize = op.size
            textPaint.color = (tint ?: colors[op.ink]).toArgb()
            textPaint.textAlign = when (op.anchor) {
                Anchor.START -> Paint.Align.LEFT
                Anchor.MIDDLE -> Paint.Align.CENTER
                Anchor.END -> Paint.Align.RIGHT
            }
            val native = canvas.nativeCanvas
            val saved = native.save()
            if (!op.xf.isIdentity) native.concat(NativeMatrix().apply { setValues(floatArrayOf(op.xf.a, op.xf.c, op.xf.e, op.xf.b, op.xf.d, op.xf.f, 0f, 0f, 1f)) })
            native.drawText(op.text, op.x, op.y, textPaint)
            native.restoreToCount(saved)
        }
    }
}

/**
 * A symbol in its setting. The 100 x 100 drawing is centred in the available space with a margin of
 * [inset] units; the setting runs out to the edges.
 */
@Composable
fun ArtCanvas(art: Art, modifier: Modifier = Modifier, inset: Float = 8f, description: String? = null) {
    val colors = LocalChartColors.current
    val lettering = LocalLettering.current
    Canvas(if (description == null) modifier else modifier.semantics { contentDescription = description }) {
        drawRect(colors[art.ground])
        val unit = minOf(size.width, size.height) / (100f + 2 * inset)
        clipRect {
            withTransform({
                translate((size.width - 100f * unit) / 2f, (size.height - 100f * unit) / 2f)
                scale(unit, unit, androidx.compose.ui.geometry.Offset.Zero)
            }) {
                drawOps(art.backdrop, colors, lettering)
                drawOps(art.ops, colors, lettering)
            }
        }
    }
}

/** A drawing in one colour, used for navigation icons. */
@Composable
fun GlyphIcon(art: Art, tint: Color, modifier: Modifier = Modifier) {
    val colors = LocalChartColors.current
    val lettering = LocalLettering.current
    Canvas(modifier) {
        val unit = minOf(size.width, size.height) / 100f
        withTransform({ scale(unit, unit, androidx.compose.ui.geometry.Offset.Zero) }) { drawOps(art.ops, colors, lettering, tint) }
    }
}
