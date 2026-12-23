package com.mrhakan.chartsymbols.art

import com.mrhakan.chartsymbols.art.Ink.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@DslMarker
annotation class ArtDsl

private fun n(v: Float): String {
    val r = Math.round(v * 100f) / 100f
    return if (r == r.toInt().toFloat()) r.toInt().toString() else r.toString()
}

/** Drawing vocabulary: first plain shapes, then the recurring parts of chart symbols. */
@ArtDsl
class ArtBuilder {
    internal val ops = mutableListOf<Op>()
    internal val backdrop = mutableListOf<Op>()
    private var target = ops
    private var xf = Xf.IDENTITY

    /** Draws the setting rather than the symbol. */
    fun behind(block: ArtBuilder.() -> Unit) {
        val previous = target
        target = backdrop
        block()
        target = previous
    }

    fun at(x: Float, y: Float, scale: Float = 1f, rot: Float = 0f, skew: Float = 0f, block: ArtBuilder.() -> Unit) {
        val previous = xf
        xf = previous.then(Xf.of(x, y, scale, rot, skew))
        block()
        xf = previous
    }

    /** Adds a finished shape from another drawing at the current position. */
    fun embed(op: PathOp) {
        target += op.copy(xf = xf.then(op.xf))
    }

    // ---- shapes -----------------------------------------------------------------------------

    fun path(d: String, stroke: Ink? = BLACK, fill: Ink? = null, w: Float = 2f, dash: List<Float> = SOLID, cap: Cap = Cap.BUTT) {
        target += PathOp(d, stroke, fill, w, dash, cap, xf)
    }

    fun fill(d: String, ink: Ink = BLACK) = path(d, stroke = null, fill = ink)

    fun line(x1: Float, y1: Float, x2: Float, y2: Float, ink: Ink = BLACK, w: Float = 2f, dash: List<Float> = SOLID, cap: Cap = Cap.BUTT) =
        path("M${n(x1)} ${n(y1)}L${n(x2)} ${n(y2)}", ink, null, w, dash, cap)

    fun ellipse(cx: Float, cy: Float, rx: Float, ry: Float, stroke: Ink? = BLACK, fill: Ink? = null, w: Float = 2f, dash: List<Float> = SOLID, cap: Cap = Cap.BUTT) =
        path("M${n(cx - rx)} ${n(cy)}a${n(rx)} ${n(ry)} 0 1 1 ${n(2 * rx)} 0a${n(rx)} ${n(ry)} 0 1 1 ${n(-2 * rx)} 0Z", stroke, fill, w, dash, cap)

    fun circle(cx: Float, cy: Float, r: Float, stroke: Ink? = BLACK, fill: Ink? = null, w: Float = 2f, dash: List<Float> = SOLID) =
        ellipse(cx, cy, r, r, stroke, fill, w, dash)

    fun dot(cx: Float, cy: Float, r: Float = 2f, ink: Ink = BLACK) = circle(cx, cy, r, null, ink)

    fun rect(x: Float, y: Float, w: Float, h: Float, stroke: Ink? = BLACK, fill: Ink? = null, width: Float = 2f, dash: List<Float> = SOLID) =
        path("M${n(x)} ${n(y)}h${n(w)}v${n(h)}h${n(-w)}Z", stroke, fill, width, dash)

    fun text(
        s: String, x: Float, y: Float, size: Float = 15f, ink: Ink = BLACK,
        italic: Boolean = false, bold: Boolean = false, anchor: Anchor = Anchor.MIDDLE
    ) {
        target += TextOp(s, x, y, size, ink, italic, bold, anchor, xf)
    }

    /** Sloping lettering, for water features and anything afloat. */
    fun water(s: String, x: Float, y: Float, size: Float = 15f, ink: Ink = BLACK, bold: Boolean = false, anchor: Anchor = Anchor.MIDDLE) =
        text(s, x, y, size, ink, italic = true, bold = bold, anchor = anchor)

    // ---- soundings --------------------------------------------------------------------------

    /** A depth with its decimals set lower, as printed on metric charts. Centred on x, baseline y. */
    fun sounding(whole: String, dec: String = "", x: Float, y: Float, size: Float = 18f, ink: Ink = BLACK, underline: Boolean = false, bold: Boolean = false) {
        val w1 = whole.length * size * 0.56f
        val w2 = dec.length * size * 0.42f
        val left = x - (w1 + w2) / 2f
        text(whole, left, y, size, ink, italic = true, bold = bold, anchor = Anchor.START)
        if (dec.isNotEmpty()) text(dec, left + w1, y + size * 0.2f, size * 0.72f, ink, italic = true, bold = bold, anchor = Anchor.START)
        if (underline) line(left, y + size * 0.14f, left + w1, y + size * 0.14f, ink, size * 0.075f)
    }

    // ---- dangers ----------------------------------------------------------------------------

    fun dangerRing(cx: Float, cy: Float, rx: Float, ry: Float = rx, tint: Ink? = SHALLOW, ink: Ink = BLACK) =
        ellipse(cx, cy, rx, ry, ink, tint, 2.1f, DOTS, Cap.ROUND)

    fun plus(cx: Float, cy: Float, r: Float, w: Float = 2.6f, ink: Ink = BLACK) {
        line(cx - r, cy, cx + r, cy, ink, w)
        line(cx, cy - r, cx, cy + r, ink, w)
    }

    fun asterisk(cx: Float, cy: Float, r: Float, w: Float = 2.6f, ink: Ink = BLACK) {
        for (deg in listOf(90, 30, 150)) {
            val a = deg * PI / 180
            val dx = (cos(a) * r).toFloat(); val dy = (sin(a) * r).toFloat()
            line(cx - dx, cy - dy, cx + dx, cy + dy, ink, w)
        }
    }

    /** Bracket under a depth that was swept by wire drag. */
    fun sweptBar(cx: Float, y: Float, half: Float, ink: Ink = BLACK, w: Float = 2.4f) =
        path("M${n(cx - half)} ${n(y - 5f)}V${n(y)}H${n(cx + half)}V${n(y - 5f)}", ink, null, w)

    /** Hull line with three masts; the ring around it is drawn separately. */
    fun wreckMasts(cx: Float, cy: Float, s: Float = 1f, ink: Ink = BLACK) = at(cx, cy, s) {
        line(-19f, 0f, 19f, 0f, ink, 3f)
        line(0f, -12f, 0f, 12f, ink, 3f)
        line(-9.5f, -7.5f, -9.5f, 7.5f, ink, 3f)
        line(9.5f, -7.5f, 9.5f, 7.5f, ink, 3f)
    }

    // ---- aids to navigation -----------------------------------------------------------------

    /** Light flare. [deg] is the direction it points to: 0 right, 90 down. */
    fun flare(x: Float, y: Float, deg: Float, len: Float = 34f, ink: Ink = MAGENTA) = at(x, y, len / 34f, deg) {
        fill("M3 0L26.5 -5.6A6 6 0 1 1 26.5 5.6Z", ink)
    }

    fun star(cx: Float, cy: Float, r: Float, fill: Ink? = PAPER, ink: Ink = BLACK, w: Float = 1.6f) {
        val pts = (0 until 10).map { i ->
            val a = -PI / 2 + i * PI / 5
            val rr = if (i % 2 == 0) r else r * 0.42f
            "${n(cx + (cos(a) * rr).toFloat())} ${n(cy + (sin(a) * rr).toFloat())}"
        }
        path("M" + pts.joinToString("L") + "Z", ink, fill, w)
    }

    /** Fixed point with an exact position. */
    fun fixedPoint(cx: Float, cy: Float, r: Float = 5f, ink: Ink = BLACK) {
        circle(cx, cy, r, ink, null, 1.8f)
        dot(cx, cy, r * 0.28f, ink)
    }

    enum class Buoy { CONE, CAN, SPHERE, PILLAR, SPAR, BARREL, SUPER }
    enum class Mark { CONE_UP, CONE_DOWN, BALL, RING, BOX, BOX_FULL, CONE_OPEN, X, CROSS }

    /** Water line and position circle shared by all buoys and beacons. */
    fun base(half: Float = 14f, ink: Ink = BLACK, w: Float = 2.2f) {
        line(-half, 0f, -3f, 0f, ink, w)
        line(3f, 0f, half, 0f, ink, w)
        circle(0f, 0f, 3f, ink, PAPER, w * 0.85f)
    }

    /**
     * Buoy with its position circle at [x], [y]. Buoys lean because they float;
     * beacons stand upright. [topmarks] go from the bottom one up.
     */
    fun buoy(
        shape: Buoy, x: Float, y: Float, s: Float = 1f, full: Boolean = false,
        topmarks: List<Mark> = emptyList(), stripes: Boolean = false, ink: Ink = BLACK
    ) = at(x, y, s) {
        val body = if (full) ink else null
        val w = 2.4f
        var top = 0f
        at(0f, 0f, skew = LEAN) {
            when (shape) {
                Buoy.CONE -> { path("M-11 0C-10 -12 -5 -20 0 -24C5 -20 10 -12 11 0", ink, body, w); top = -24f }
                Buoy.CAN -> { path("M-11 0V-17H11V0", ink, body, w); top = -17f }
                Buoy.PILLAR -> {
                    path("M-13 0C-6 -6 -4.5 -18 -4 -34H4C4.5 -18 6 -6 13 0", ink, body, w)
                    if (stripes) line(0f, -4f, 0f, -34f, ink, 1.8f)
                    top = -34f
                }
                Buoy.SPAR -> { line(0f, -3f, 0f, -36f, ink, 5.4f); top = -36f }
                else -> Unit
            }
        }
        when (shape) {
            Buoy.SPHERE -> {
                path("M-9 0A12.5 12.5 0 1 1 9 0", ink, body, w)
                if (stripes) line(0f, -3f, 0f, -21f, ink, 1.8f)
                top = -21f
            }
            Buoy.BARREL -> {
                path("M-13 0A13 14 0 0 1 13 0", ink, body, w)
                line(-1f, -3f, -7f, -12f, if (full) PAPER else ink, w * 0.9f)
                top = -14f
            }
            Buoy.SUPER -> { path("M-19 0L-14 -13H14L19 0", ink, body, w); top = -13f }
            else -> Unit
        }
        base(if (shape == Buoy.SUPER) 25f else 17f, ink)
        at(0f, 0f, skew = LEAN) { stack(topmarks, top - 2f, ink, LEAN) }
    }

    /** Fixed beacon: upright, unlike a buoy. */
    fun beacon(x: Float, y: Float, s: Float = 1f, topmarks: List<Mark> = emptyList(), ink: Ink = BLACK) = at(x, y, s) {
        line(0f, -3f, 0f, -30f, ink, 7f)
        base(13f, ink)
        stack(topmarks, -32f, ink, 0f)
    }

    /** Topmarks lean with the buoy; balls stay round, so the lean is undone for them. */
    private fun stack(marks: List<Mark>, from: Float, ink: Ink, lean: Float) {
        var y = from
        for (m in marks) {
            when (m) {
                Mark.CONE_UP -> fill("M-5.5 ${n(y)}H5.5L0 ${n(y - 10f)}Z", ink)
                Mark.CONE_OPEN -> path("M-5 ${n(y - 1f)}H5L0 ${n(y - 10f)}Z", ink, PAPER, 1.8f)
                Mark.CONE_DOWN -> fill("M-5.5 ${n(y - 10f)}H5.5L0 ${n(y)}Z", ink)
                Mark.BALL -> at(0f, y - 5f, skew = -lean) { dot(0f, 0f, 5f, ink) }
                Mark.RING -> at(0f, y - 5f, skew = -lean) { circle(0f, 0f, 4.4f, ink, PAPER, 1.8f) }
                Mark.BOX -> rect(-4f, y - 11f, 8f, 10f, ink, PAPER, 1.8f)
                Mark.BOX_FULL -> rect(-4f, y - 11f, 8f, 10f, ink, ink, 1.8f)
                Mark.X -> {
                    line(-5f, y - 11f, 5f, y - 1f, ink, 2.4f)
                    line(5f, y - 11f, -5f, y - 1f, ink, 2.4f)
                }
                Mark.CROSS -> {
                    line(0f, y - 13f, 0f, y, ink, 2.4f)
                    line(-5.5f, y - 7.5f, 5.5f, y - 7.5f, ink, 2.4f)
                }
            }
            y -= 11.5f
        }
    }

    // ---- areas, lines and glyphs ------------------------------------------------------------

    enum class Limit { DASH, RESTRICTED }

    /** Boundary along [pts] (x, y pairs). Restricted limits carry ticks that point into the area. */
    fun limit(vararg pts: Float, style: Limit = Limit.DASH, closed: Boolean = true, ink: Ink = MAGENTA, w: Float = 1.9f, unit: Float = 11f, tick: Float = 4f) {
        val p = pts.toList().chunked(2)
        val segments = p.zipWithNext() + if (closed) listOf(p.last() to p.first()) else emptyList()
        val d = StringBuilder()
        for ((s, e) in segments) {
            val dx = e[0] - s[0]; val dy = e[1] - s[1]
            val len = hypot(dx, dy)
            val count = maxOf(1, Math.round(len / unit))
            val step = len / count
            val ux = dx / len; val uy = dy / len
            for (i in 0 until count) {
                val from = i * step + step * 0.14f
                val to = (i + 1) * step - step * 0.14f
                d.append("M${n(s[0] + ux * from)} ${n(s[1] + uy * from)}L${n(s[0] + ux * to)} ${n(s[1] + uy * to)}")
                if (style == Limit.RESTRICTED) {
                    val m = (from + to) / 2f
                    // Clockwise outline: the inside is to the right of the direction of travel.
                    d.append("M${n(s[0] + ux * m)} ${n(s[1] + uy * m)}l${n(-uy * tick)} ${n(ux * tick)}")
                }
            }
        }
        path(d.toString(), ink, null, w)
    }

    fun zigzag(x1: Float, y1: Float, x2: Float, y2: Float, ink: Ink = MAGENTA, w: Float = 1.9f, period: Float = 7f, amp: Float = 2.6f) {
        val len = hypot(x2 - x1, y2 - y1)
        val ux = (x2 - x1) / len; val uy = (y2 - y1) / len
        val half = maxOf(2, Math.round(len / (period / 2f)))
        val d = StringBuilder()
        for (i in 0..half) {
            val t = len * i / half
            val o = if (i % 2 == 0) amp else -amp
            d.append(if (i == 0) "M" else "L").append("${n(x1 + ux * t - uy * o)} ${n(y1 + uy * t + ux * o)}")
        }
        path(d.toString(), ink, null, w)
    }

    /** Pipeline: dashes that each end in a dot. */
    fun pipeline(x1: Float, y1: Float, x2: Float, y2: Float, ink: Ink = MAGENTA, unit: Float = 14f, skip: (Int) -> Boolean = { false }) {
        val len = hypot(x2 - x1, y2 - y1)
        val ux = (x2 - x1) / len; val uy = (y2 - y1) / len
        val count = Math.round(len / unit)
        val step = len / count
        for (i in 0 until count) {
            if (skip(i)) continue
            val a = i * step; val b = a + step * 0.72f
            line(x1 + ux * a, y1 + uy * a, x1 + ux * b, y1 + uy * b, ink, 1.9f)
            dot(x1 + ux * b, y1 + uy * b, 2.1f, ink)
        }
    }

    fun anchor(cx: Float, cy: Float, s: Float = 1f, ink: Ink = MAGENTA, rot: Float = 0f) = at(cx, cy, s, rot) {
        circle(0f, -13.5f, 3f, ink, null, 2f)
        line(0f, -10.5f, 0f, 15f, ink, 2.4f)
        line(-6.5f, -6.5f, 6.5f, -6.5f, ink, 2.4f)
        path("M-12 5C-10.5 12.5 -5 15.5 0 15.5C5 15.5 10.5 12.5 12 5", ink, null, 2.4f)
        fill("M-13.8 9.5L-13 1.5L-7.2 6.6Z", ink)
        fill("M13.8 9.5L13 1.5L7.2 6.6Z", ink)
    }

    fun fish(cx: Float, cy: Float, s: Float = 1f, ink: Ink = MAGENTA, fill: Ink? = null) = at(cx, cy, s) {
        path("M-19 -5.5C-10 1 -4 7 6 6.5C13 6 17 2.5 19 0C17 -2.5 13 -6 6 -6.5C-4 -7 -10 -1 -19 5.5", ink, fill, 2f)
        dot(12f, -1.4f, 1.2f, if (fill == null) ink else PAPER)
    }

    fun crossedOut(cx: Float, cy: Float, half: Float, ink: Ink = MAGENTA, w: Float = 2f) {
        line(cx - half, cy - half, cx + half, cy + half, ink, w)
        line(cx - half, cy + half, cx + half, cy - half, ink, w)
    }

    /** Outlined direction arrow used by routeing measures, drawn from the origin along +x. */
    fun flowArrow(x: Float, y: Float, deg: Float, len: Float = 40f, recommended: Boolean = false, ink: Ink = MAGENTA) = at(x, y, 1f, deg) {
        val h = len / 2f
        if (!recommended) {
            path("M${n(-h)} -2.6H${n(h - 9f)}V-6.5L${n(h)} 0L${n(h - 9f)} 6.5V2.6H${n(-h)}Z", ink, PAPER, 1.6f)
        } else {
            var a = -h
            while (a < h - 12f) {
                val b = minOf(a + 8f, h - 10f)
                line(a, -2.6f, b, -2.6f, ink, 1.6f); line(a, 2.6f, b, 2.6f, ink, 1.6f)
                a += 11f
            }
            path("M${n(h - 9f)} -6.5L${n(h)} 0L${n(h - 9f)} 6.5Z", ink, PAPER, 1.6f)
        }
    }

    /** Radar reflector / radar conspicuous mark: an arc with rays. */
    fun radarRays(cx: Float, cy: Float, s: Float = 1f, ink: Ink = BLACK) = at(cx, cy, s) {
        path("M-15 5C-9 -3 9 -3 15 5", ink, null, 2.6f)
        for ((x, y, dx) in listOf(Triple(-12f, 2f, -4f), Triple(-4.5f, -0.6f, -1.5f), Triple(4.5f, -0.6f, 1.5f), Triple(12f, 2f, 4f))) {
            line(x, y, x + dx, y - 7f, ink, 2.6f)
        }
    }

    /** Magenta ring with a central position, the frame of radio and radar aids. */
    fun radioRing(cx: Float, cy: Float, r: Float = 17f, center: Ink = BLACK) {
        circle(cx, cy, r, MAGENTA, null, 2.2f)
        fixedPoint(cx, cy, 4f, center)
    }

    fun arrowHead(x: Float, y: Float, deg: Float, size: Float = 7f, ink: Ink = BLACK, w: Float = 1.9f) = at(x, y, 1f, deg) {
        path("M${n(-size)} ${n(-size * 0.6f)}L0 0L${n(-size)} ${n(size * 0.6f)}", ink, null, w)
    }

    fun warningTriangle(cx: Float, cy: Float, s: Float = 1f, ink: Ink = MAGENTA) = at(cx, cy, s) {
        path("M0 -14L15 12H-15Z", ink, null, 2.6f)
        line(0f, -5f, 0f, 4f, ink, 2.6f)
        dot(0f, 8f, 1.6f, ink)
    }

    fun noEntry(cx: Float, cy: Float, r: Float = 9f, ink: Ink = MAGENTA) {
        dot(cx, cy, r, ink)
        line(cx - r * 0.62f, cy, cx + r * 0.62f, cy, PAPER, r * 0.42f)
    }

    fun mine(cx: Float, cy: Float, s: Float = 1f, ink: Ink = MAGENTA) = at(cx, cy, s) {
        circle(0f, 2f, 5f, ink, null, 2.2f)
        line(0f, -4f, 0f, -11f, ink, 2.2f)
        line(-4f, -2f, -8f, -8f, ink, 2.2f)
        line(4f, -2f, 8f, -8f, ink, 2.2f)
    }

    fun windTurbine(cx: Float, cy: Float, s: Float = 1f, ink: Ink = BLACK, lean: Float = 0f) = at(cx, cy, s, lean) {
        line(0f, 0f, 0f, -20f, ink, 2f)
        line(-6f, 0f, 6f, 0f, ink, 2f)
        for (deg in listOf(0, 120, 240)) {
            val a = (deg - 10) * PI / 180
            line(0f, -20f, (cos(a) * 13).toFloat(), -20f + (sin(a) * 13).toFloat(), ink, 2f)
        }
    }

    /** Vertical clearance: the figure between two bars. */
    fun clearance(s: String, cx: Float, cy: Float, size: Float = 13f, ink: Ink = BLACK) {
        text(s, cx, cy + size * 0.36f, size, ink)
        val h = size * 0.62f; val w = size * 0.55f * maxOf(1, s.length) * 0.62f + 1.5f
        line(cx - w, cy - h, cx + w, cy - h, ink, 1.6f); line(cx - w, cy + h, cx + w, cy + h, ink, 1.6f)
        line(cx, cy - h, cx, cy - h + 2f, ink, 1.6f); line(cx, cy + h, cx, cy + h - 2f, ink, 1.6f)
    }

    // ---- settings ---------------------------------------------------------------------------

    /** Land in the upper part, shallow water below, with a drawn coastline. */
    fun coastAbove(y: Float = 40f, stroke: Ink? = BLACK, dash: List<Float> = SOLID, w: Float = 2f) {
        val c = "M-70 ${n(y - 6)}C-45 ${n(y + 10)} -20 ${n(y - 4)} 5 ${n(y + 3)}C25 ${n(y + 9)} 40 ${n(y + 10)} 55 ${n(y + 2)}C75 ${n(y - 8)} 95 ${n(y + 8)} 120 ${n(y)}C140 ${n(y - 6)} 155 ${n(y + 4)} 170 ${n(y)}"
        fill("$c V-80H-70Z", LAND)
        if (stroke != null) path(c, stroke, null, w, dash)
    }

    /** Land on the left, water on the right. */
    fun coastLeft(x: Float = 30f, foreshore: Boolean = false) {
        val c = "M${n(x - 4)} -60C${n(x + 7)} -20 ${n(x - 6)} 15 ${n(x + 2)} 45C${n(x + 9)} 75 ${n(x - 4)} 110 ${n(x + 3)} 160"
        if (foreshore) {
            val f = "M${n(x + 16)} -60C${n(x + 26)} -20 ${n(x + 12)} 15 ${n(x + 24)} 45C${n(x + 30)} 75 ${n(x + 16)} 110 ${n(x + 24)} 160"
            fill("$f H-80V-60Z", FORESHORE)
            path(f, BLACK, null, 1.2f)
        }
        fill("$c H-80V-60Z", LAND)
        path(c, BLACK, null, 2f)
    }

    /** A river running top to bottom between two banks. */
    fun river(left: Float = 28f, right: Float = 72f) {
        val l = "M${n(left)} -40C${n(left + 5)} 5 ${n(left - 4)} 50 ${n(left + 2)} 140"
        val r = "M${n(right)} -40C${n(right - 3)} 5 ${n(right + 4)} 55 ${n(right - 1)} 140"
        fill("$l H-80V-40Z", LAND); path(l, BLACK, null, 1.8f)
        fill("$r H180V-40Z", LAND); path(r, BLACK, null, 1.8f)
    }

    fun contour(d: String, label: String? = null, lx: Float = 0f, ly: Float = 0f, rot: Float = 0f, ink: Ink = CONTOUR) {
        path(d, ink, null, 1.6f)
        if (label != null) at(lx, ly, 1f, rot) {
            rect(-label.length * 4f - 2f, -6f, label.length * 8f + 4f, 12f, null, PAPER)
            text(label, 0f, 4f, 11.5f, ink)
        }
    }

    companion object {
        /** How far floating marks lean. */
        private const val LEAN = 0.24f
        val SOLID = emptyList<Float>()
        val DOTS = listOf(0.01f, 4.3f)
        val DASH = listOf(8f, 4f)
        val LONG_DASH = listOf(13f, 5f)
        val SHORT_DASH = listOf(5f, 3f)
    }
}

fun art(ground: Ink = PAPER, block: ArtBuilder.() -> Unit): Art {
    val b = ArtBuilder().apply(block)
    return Art(ground, b.backdrop.toList(), b.ops.toList())
}
