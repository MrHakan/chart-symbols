package com.mrhakan.chartsymbols.chart

import com.mrhakan.chartsymbols.catalog.Section
import com.mrhakan.chartsymbols.catalog.Symbol
import com.mrhakan.chartsymbols.catalog.SymbolCatalog
import com.mrhakan.chartsymbols.study.CardState
import com.mrhakan.chartsymbols.study.Schedule
import kotlin.math.exp

/** Position of a symbol on the knowledge chart, in chart units. */
data class Station(val symbol: Symbol, val x: Float, val y: Float)

/** Closed polygons and open line pieces as flat coordinate arrays. */
class Shape(
    /** Each array is one polygon: x0, y0, x1, y1, ... */
    val fills: List<FloatArray>,
    /** x0, y0, x1, y1 for every line piece. */
    val lines: FloatArray
)

data class PlaceName(val section: Section, val x: Float, val y: Float, val afloat: Boolean)

/**
 * The user's own survey. Every symbol has a fixed position. What has not been met yet is land,
 * and as cards are learned the sea floods in and deepens. Between the positions the surface is
 * interpolated, so coastline and contours are real contours of the learning state.
 */
class KnowledgeChart private constructor(
    val foreshore: Shape, val shoal: Shape, val shallow: Shape, val deep: Shape, val names: List<PlaceName>
) {
    companion object {
        const val COLUMNS = 16
        /** Open sea south of the last row, so there is a coast from the first day. */
        private const val SEA_ROWS = 1.25f
        val ROWS = (SymbolCatalog.all.size + COLUMNS - 1) / COLUMNS
        const val WIDTH = COLUMNS.toFloat()
        val HEIGHT = ROWS + SEA_ROWS

        private const val PER_UNIT = 5
        private const val REACH = 2.4f

        // Surface levels: land below 0, then drying ground, then deeper and deeper water.
        internal const val LAND = -1.1f
        internal const val COAST = 0f
        internal const val LOW_WATER = 0.75f
        internal const val SHOAL_EDGE = 2.4f
        internal const val SHALLOW_EDGE = 3.8f

        /** Rows run alternately left and right so neighbours in the catalogue stay neighbours. */
        val stations: List<Station> = SymbolCatalog.all.mapIndexed { i, symbol ->
            val row = i / COLUMNS
            val along = i % COLUMNS
            val column = if (row % 2 == 0) along else COLUMNS - 1 - along
            Station(symbol, column + 0.5f + jitter(symbol.id, 1) * 0.24f, row + 0.52f + jitter(symbol.id, 2) * 0.15f)
        }

        private fun jitter(id: String, salt: Int): Float = ((id.hashCode() * 31 + salt * 7919).mod(1000)) / 500f - 1f

        internal fun level(state: CardState?): Float = if (state == null) LAND else 0.35f + state.stage * 0.95f

        fun nearest(x: Float, y: Float): Station = stations.minBy { (it.x - x) * (it.x - x) + (it.y - y) * (it.y - y) }

        fun survey(cards: Map<String, CardState>): KnowledgeChart {
            val nx = COLUMNS * PER_UNIT + 1
            val ny = (HEIGHT * PER_UNIT).toInt() + 2
            val field = FloatArray(nx * ny)
            val buckets = Array(ROWS + 1) { mutableListOf<Pair<Station, Float>>() }
            for (s in stations) buckets[s.y.toInt()] += s to level(cards[s.symbol.id])
            for (j in 0 until ny) for (i in 0 until nx) {
                val x = i / PER_UNIT.toFloat(); val y = j / PER_UNIT.toFloat()
                var sum = 0f; var weight = 0f
                for (row in (y - REACH).toInt().coerceAtLeast(0)..(y + REACH).toInt().coerceAtMost(ROWS)) for ((s, v) in buckets[row]) {
                    val d2 = (s.x - x) * (s.x - x) + (s.y - y) * (s.y - y)
                    if (d2 > REACH * REACH) continue
                    val w = exp(-d2 / 0.62f)
                    sum += w * v; weight += w
                }
                // Open sea to the south, with an uneven edge.
                val south = y - ROWS + 0.1f + 0.4f * wave(x)
                val w = exp(-(0.9f - south).coerceAtLeast(0f).let { it * it } / 0.35f)
                sum += w * 5f; weight += w
                field[j * nx + i] = if (weight > 1e-4f) sum / weight else LAND
            }
            fun shape(level: Float) = above(field, nx, ny, level)
            val names = SymbolCatalog.bySection.filter { it.value.size >= 11 }.map { (section, symbols) ->
                val own = stations.filter { it.symbol.section == section }
                val seen = symbols.count { it.id in cards }
                // Between two rows of positions, where the figures leave room.
                PlaceName(section, own.map { it.x }.average().toFloat(), Math.round(own.map { it.y }.average()).toFloat(), afloat = seen * 2 > symbols.size)
            }
            return KnowledgeChart(shape(COAST), shape(LOW_WATER), shape(SHOAL_EDGE), shape(SHALLOW_EDGE), names)
        }

        private fun wave(x: Float) = kotlin.math.sin(x * 0.9f) * 0.6f + kotlin.math.sin(x * 2.3f + 1f) * 0.4f

        /** Marching squares: the part of every grid cell that lies above [level]. */
        internal fun above(field: FloatArray, nx: Int, ny: Int, level: Float): Shape {
            val fills = mutableListOf<FloatArray>()
            val lines = ArrayList<Float>()
            val k = 1f / PER_UNIT
            for (j in 0 until ny - 1) {
                var runStart = -1
                fun flush(end: Int) {
                    if (runStart >= 0) fills += floatArrayOf(runStart * k, j * k, end * k, j * k, end * k, (j + 1) * k, runStart * k, (j + 1) * k)
                    runStart = -1
                }
                for (i in 0 until nx - 1) {
                    val v = floatArrayOf(field[j * nx + i], field[j * nx + i + 1], field[(j + 1) * nx + i + 1], field[(j + 1) * nx + i])
                    val inside = v.count { it >= level }
                    if (inside == 4) { if (runStart < 0) runStart = i; continue }
                    flush(i)
                    if (inside == 0) continue
                    val cx = floatArrayOf(i * k, (i + 1) * k, (i + 1) * k, i * k)
                    val cy = floatArrayOf(j * k, j * k, (j + 1) * k, (j + 1) * k)
                    val poly = ArrayList<Float>(12); val cuts = ArrayList<Float>(8)
                    for (a in 0..3) {
                        val b = (a + 1) % 4
                        if (v[a] >= level) { poly += cx[a]; poly += cy[a] }
                        if ((v[a] >= level) != (v[b] >= level)) {
                            val t = (level - v[a]) / (v[b] - v[a])
                            val x = cx[a] + (cx[b] - cx[a]) * t; val y = cy[a] + (cy[b] - cy[a]) * t
                            poly += x; poly += y; cuts += x; cuts += y
                        }
                    }
                    fills += poly.toFloatArray()
                    lines += cuts
                }
                flush(nx - 1)
            }
            return Shape(fills, lines.toFloatArray())
        }
    }
}

/** Depth printed at a station, or null while the symbol has not been met. */
fun soundingOf(state: CardState?): Int? = state?.let { Schedule.depthOf(it.stage) }
