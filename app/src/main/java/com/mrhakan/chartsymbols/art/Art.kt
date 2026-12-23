package com.mrhakan.chartsymbols.art

/**
 * Colours are named after what they mean on a chart, not after a hex value.
 * The screen decides how each ink looks in the day, dusk and night palettes.
 */
enum class Ink {
    // Paper chart
    BLACK, MAGENTA, MAGENTA_TINT, CONTOUR,
    PAPER, SHALLOW, SHOAL, FORESHORE, LAND, BUILT,
    RED, GREEN, YELLOW,
    /** Night sky behind a light, dark in every palette. */
    DARK,

    // ECDIS (S-52) presentation
    E_BLACK, E_GREY, E_FAINT, E_WHITE,
    E_DEEP, E_SHALLOW, E_DRIES, E_LAND, E_LAND_LINE,
    E_MAGENTA, E_MAGENTA_FAINT,
    E_RED, E_GREEN, E_YELLOW
}

enum class Cap { BUTT, ROUND }

/** Affine transform: x' = a*x + c*y + e, y' = b*x + d*y + f. */
data class Xf(
    val a: Float = 1f, val b: Float = 0f,
    val c: Float = 0f, val d: Float = 1f,
    val e: Float = 0f, val f: Float = 0f
) {
    /** The transform that applies [inner] first and this one afterwards. */
    fun then(inner: Xf) = Xf(
        a = a * inner.a + c * inner.b,
        b = b * inner.a + d * inner.b,
        c = a * inner.c + c * inner.d,
        d = b * inner.c + d * inner.d,
        e = a * inner.e + c * inner.f + e,
        f = b * inner.e + d * inner.f + f
    )

    val isIdentity get() = this == IDENTITY

    companion object {
        val IDENTITY = Xf()

        fun of(x: Float, y: Float, scale: Float, degrees: Float, skew: Float): Xf {
            val r = Math.toRadians(degrees.toDouble())
            val cos = kotlin.math.cos(r).toFloat() * scale
            val sin = kotlin.math.sin(r).toFloat() * scale
            // Skew first (x += skew * -y), then rotate and scale, then move.
            return Xf(cos, sin, -sin - skew * cos, cos - skew * sin, x, y)
        }
    }
}

sealed interface Op {
    val xf: Xf
}

/** A shape in SVG path syntax. */
data class PathOp(
    val d: String,
    val stroke: Ink?,
    val fill: Ink?,
    val width: Float,
    val dash: List<Float>,
    val cap: Cap,
    override val xf: Xf
) : Op

enum class Anchor { START, MIDDLE, END }

/** Lettering. Italic is meaningful on charts: it is used for water and anything afloat. */
data class TextOp(
    val text: String,
    val x: Float,
    val y: Float,
    val size: Float,
    val ink: Ink,
    val italic: Boolean,
    val bold: Boolean,
    val anchor: Anchor,
    override val xf: Xf
) : Op

/**
 * A symbol drawn in a 100 x 100 box, y pointing down.
 *
 * [ground] fills the whole frame. [backdrop] is the setting (coastline, tints, contours);
 * it may run outside the box so wide frames are filled. [ops] is the symbol itself, which
 * can also be placed alone on the practice chart.
 */
data class Art(val ground: Ink, val backdrop: List<Op>, val ops: List<Op>) {
    /** Every piece of lettering in the symbol, used by search ("Wk", "Obstn", "Fl(3)"). */
    val lettering: List<String> get() = ops.filterIsInstance<TextOp>().map { it.text }
}
