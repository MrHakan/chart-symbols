package com.mrhakan.chartsymbols.chart

import com.mrhakan.chartsymbols.art.Art
import com.mrhakan.chartsymbols.art.ArtBuilder
import com.mrhakan.chartsymbols.art.ArtBuilder.Limit
import com.mrhakan.chartsymbols.art.Ink.*
import com.mrhakan.chartsymbols.art.Op
import com.mrhakan.chartsymbols.art.PathOp
import com.mrhakan.chartsymbols.art.TextOp
import com.mrhakan.chartsymbols.art.Xf
import com.mrhakan.chartsymbols.art.art
import com.mrhakan.chartsymbols.catalog.Symbol
import com.mrhakan.chartsymbols.catalog.SymbolCatalog
import kotlin.math.hypot

/** A symbol that can be found on the practice chart. Lines and areas have several touch points. */
data class Target(val symbol: Symbol, val points: List<Pair<Float, Float>>, val radius: Float) {
    val x get() = points.first().first
    val y get() = points.first().second
    fun distance(px: Float, py: Float) = points.minOf { (x, y) -> hypot(x - px, y - py) }
}

/**
 * An invented bay where the symbols stand where they would in real life: lateral buoys along the
 * channel, a pilot station off the entrance, a cable running out to sea with an anchoring ban over it.
 */
object PracticeChart {
    const val WIDTH = 1000f
    const val HEIGHT = 1500f

    private class Placement(val id: String, val x: Float, val y: Float, val scale: Float, val radius: Float)

    private fun p(id: String, x: Float, y: Float, scale: Float = 0.62f, radius: Float = 34f) = Placement(id, x, y, scale, radius)

    private val placements = listOf(
        // On land
        p("minaret", 468f, 165f), p("water-tower", 660f, 75f), p("radio-mast", 110f, 330f), p("chimney", 790f, 165f),
        p("wind-turbine", 215f, 190f), p("church", 830f, 262f, 0.5f), p("flagstaff", 610f, 180f, 0.5f), p("coast-guard", 285f, 300f, 0.55f),
        p("rescue-station", 662f, 200f, 0.45f, 30f), p("tower", 965f, 130f), p("monument", 60f, 180f, 0.55f), p("cairn", 60f, 540f, 0.45f),
        // Harbour and channel
        p("marina", 384f, 312f, 0.5f, 30f), p("mooring-buoy", 480f, 372f, 0.5f, 24f), p("berth-number", 648f, 330f, 0.42f, 22f),
        p("lateral-port-a", 484f, 486f, 0.66f, 30f), p("lateral-starboard-a", 632f, 486f, 0.66f, 30f), p("safe-water", 555f, 770f, 0.76f),
        // Dangers
        p("rock-awash", 408f, 668f, 0.52f), p("rock-dangerous-unknown", 318f, 688f, 0.52f), p("rock-covers", 440f, 580f, 0.6f), p("rock-underwater", 742f, 448f, 0.5f, 26f),
        p("wreck-dangerous", 790f, 585f, 0.62f), p("wreck-hull", 865f, 520f, 0.58f), p("wreck-not-dangerous", 300f, 1050f, 0.55f), p("wreck-swept", 445f, 905f, 0.6f),
        p("obstruction-unknown", 700f, 600f, 0.58f), p("obstruction-known", 330f, 800f, 0.58f), p("foul-ground", 560f, 1010f, 0.45f), p("rock-not-dangerous", 632f, 1455f, 0.5f),
        p("isolated-danger", 945f, 690f, 0.7f), p("cardinal-west", 225f, 672f, 0.7f), p("cardinal-south", 400f, 768f, 0.7f),
        p("breakers", 890f, 436f, 0.58f), p("fish-haven", 640f, 880f, 0.55f), p("drying-height", 352f, 432f, 0.46f, 22f),
        // Aids, services, areas
        p("pilot-boarding", 700f, 775f, 0.62f), p("virtual-ais", 110f, 1400f, 0.62f), p("racon", 855f, 1075f, 0.55f), p("reporting-point", 440f, 1090f, 0.66f),
        p("tidal-diamond", 852f, 655f, 0.4f, 24f), p("special-mark", 905f, 610f, 0.62f), p("overfalls", 500f, 690f, 0.45f, 26f), p("eddies", 930f, 1010f, 0.45f, 28f),
        p("flood-stream", 330f, 880f, 0.62f, 30f), p("sand", 780f, 505f, 0.42f, 22f), p("mud", 655f, 555f, 0.42f, 22f), p("sand-over-mud", 90f, 1085f, 0.42f, 24f),
        p("kelp", 372f, 592f, 0.5f, 26f), p("no-bottom", 520f, 1420f, 0.5f), p("wreck-safe-clearance", 740f, 1440f, 0.62f)
    )

    private fun line(id: String, radius: Float, vararg xy: Float) = Target(SymbolCatalog.get(id), xy.toList().chunked(2).map { it[0] to it[1] }, radius)

    /** Lines and areas drawn into the base chart. */
    private val drawn = listOf(
        line("leading-line", 24f, 555f, 420f, 555f, 520f, 555f, 620f, 555f, 330f),
        line("submarine-cable", 24f, 118f, 700f, 128f, 780f, 140f, 860f, 152f, 960f, 164f, 1060f),
        line("pipeline", 24f, 868f, 686f, 850f, 730f, 815f, 814f, 790f, 874f, 962f, 460f),
        line("anchoring-prohibited", 40f, 215f, 850f),
        line("anchorage-area", 44f, 740f, 690f),
        line("platform-safety-zone", 48f, 755f, 930f),
        line("traffic-separation", 60f, 250f, 1250f, 450f, 1250f, 650f, 1250f, 850f, 1250f),
        line("precautionary-area", 44f, 880f, 1190f),
        line("quay", 24f, 640f, 285f, 665f, 285f), line("pier", 24f, 452f, 292f), line("breakwater", 26f, 470f, 400f, 640f, 410f),
        line("light", 34f, 300f, 560f), line("sector-light", 40f, 905f, 885f), line("depth-contours", 22f, 500f, 789f, 200f, 1137f, 975f, 607f, 60f, 1006f, 700f, 1068f),
        line("compass-rose", 62f, 335f, 1428f), line("marine-farm", 36f, 800f, 375f), line("fixed-bridge", 34f, 905f, 330f), line("cliffs", 26f, 185f, 575f, 240f, 580f)
    )

    val targets: List<Target> = placements.map { Target(SymbolCatalog.get(it.id), listOf(it.x to it.y), it.radius) } + drawn

    /** The target under a finger, if any. */
    fun hit(x: Float, y: Float, slack: Float): Target? =
        targets.map { it to it.distance(x, y) - it.radius }.filter { it.second <= slack }.minByOrNull { (t, d) -> d + t.radius * 0.6f }?.first

    val art: Art by lazy {
        val base = art(PAPER) { sea(); land(); harbour(); traffic(); areas(); lettering(); soundings() }
        Art(PAPER, emptyList(), base.ops + placements.flatMap { place(SymbolCatalog.get(it.id).art, it) })
    }

    /** Copies the symbol without its setting, centred on the placement. */
    private fun place(a: Art, at: Placement): List<Op> {
        val move = Xf.of(at.x, at.y, at.scale, 0f, 0f).then(Xf(e = -50f, f = -50f))
        return a.ops.map { op ->
            when (op) {
                is PathOp -> op.copy(xf = move.then(op.xf))
                is TextOp -> op.copy(xf = move.then(op.xf))
            }
        }
    }

    private const val COAST = "M0 620C60 600 100 625 150 590C190 565 230 590 280 580C330 570 345 520 322 490C305 465 300 430 330 400C350 380 345 350 370 345" +
        "L420 345L420 280L600 280L600 300L690 300L690 262C720 258 745 285 770 300C800 320 850 315 880 330L880 -10"
    private const val EAST = "M930 -10L930 335C940 380 965 395 1000 400"

    private fun ArtBuilder.sea() {
        // Everything inside the 10 m contour is shallow, except the harbour basin and the dredged channel.
        fill("M0 -10H1000V600C960 620 930 590 880 610C830 640 800 560 740 560C680 560 640 640 612 700C615 760 520 800 430 810C330 820 270 790 200 780C120 770 60 790 0 780Z", SHALLOW)
        fill("M420 270H690V412H605V712C590 745 520 745 505 712V412H420Z", PAPER)
        fill("M840 840C870 800 960 800 985 860C1000 910 960 960 900 955C845 950 815 890 840 840Z", SHALLOW)
        val blue = CONTOUR
        path("M0 780C60 790 120 770 200 780C270 790 330 820 430 810C520 800 615 760 612 700C640 640 680 560 740 560C800 560 830 640 880 610C930 590 960 620 1000 600", blue, null, 2.4f)
        path("M0 1010C100 1000 240 1030 340 960C440 900 560 930 640 830C720 740 800 760 1000 740", blue, null, 2.4f)
        path("M0 1150C160 1130 320 1160 460 1100C640 1030 760 1120 1000 1050", blue, null, 2.4f)
        path("M840 840C870 800 960 800 985 860C1000 910 960 960 900 955C845 950 815 890 840 840Z", blue, null, 2.4f)
        for ((x, y, s) in listOf(Triple(500f, 789f, "10"), Triple(60f, 1006f, "20"), Triple(200f, 1137f, "30"), Triple(975f, 607f, "10"), Triple(700f, 1068f, "30"))) {
            rect(x - 15f, y - 10f, 30f, 20f, null, PAPER); text(s, x, y + 6f, 17f, blue)
        }
    }

    private fun ArtBuilder.land() {
        // Drying foreshore inside the cape
        path("M322 490C372 484 404 440 408 400C410 366 392 348 370 345C345 350 350 380 330 400C300 430 305 465 322 490Z", BLACK, FORESHORE, 1.6f)
        fill("$COAST L880 -10H-10V620Z", LAND); path(COAST, BLACK, null, 3f)
        fill("$EAST V-10Z", LAND); path(EAST, BLACK, null, 3f)
        // Bridge over the river mouth
        rect(860f, 322f, 90f, 16f, null, LAND); line(850f, 322f, 960f, 322f, BLACK, 2.4f); line(850f, 338f, 960f, 338f, BLACK, 2.4f)
        clearance("20", 905f, 362f, 20f)
        // Island
        path("M868 868C880 845 930 842 948 868C962 895 940 925 905 924C872 922 855 895 868 868Z", BLACK, LAND, 3f)
        star(905f, 885f, 12f); flare(905f, 885f, -60f, 44f); text("Fl.WRG.4s15m12M", 905f, 950f, 16f)
        for (a in listOf(200f, 225f, 250f, 275f)) at(905f, 885f, 1f, a) { line(16f, 0f, 120f, 0f, BLACK, 1.3f, listOf(7f, 5f)) }
        at(905f, 885f, 1f, 212f) { text("G", 104f, 6f, 15f) }; at(905f, 885f, 1f, 237f) { text("W", 104f, 6f, 15f) }; at(905f, 885f, 1f, 262f) { text("R", 104f, 6f, 15f) }
        // Cliffs west of the cape
        for (i in 0..13) path("M${152 + i * 9} ${583 - (if (i in 3..9) 0 else 6)}l${if (i % 2 == 0) 3 else -2} -20", BLACK, null, 1.8f)
        // Lighthouse on the cape
        star(300f, 556f, 14f); flare(300f, 556f, 12f, 46f); text("Fl(3)15s46m18M", 214f, 548f, 16f)
    }

    private fun ArtBuilder.harbour() {
        // Built-up area behind the quays
        fill("M430 60H620V130H690V240H430Z", BUILT)
        path("M420 280V345M420 280H600V300H690", BLACK, null, 3f)
        line(604f, 300f, 690f, 300f, BLACK, 6f)
        rect(446f, 280f, 12f, 48f, BLACK, LAND, 2f)
        path("M420 345L432 400H492V412H422L408 345Z", BLACK, LAND, 2.2f)
        path("M690 300L684 402H616V414H696L706 300Z", BLACK, LAND, 2.2f)
        // Dredged channel and leading line
        line(505f, 412f, 505f, 690f, BLACK, 2f, listOf(12f, 6f)); line(605f, 412f, 605f, 690f, BLACK, 2f, listOf(12f, 6f))
        water("11.5 m", 581f, 640f, 14f)
        line(555f, 214f, 555f, 330f, BLACK, 2.2f, listOf(8f, 5f)); line(555f, 330f, 555f, 720f, BLACK, 2.2f)
        for (y in listOf(222f, 262f)) { line(555f, y, 555f, y - 18f, BLACK, 7f); line(545f, y, 565f, y, BLACK, 2f) }
        at(549f, 545f, 1f, -90f) { text("000°", 0f, 0f, 17f) }
        // Marine farm in the eastern bight
        limit(765f, 345f, 836f, 345f, 836f, 405f, 765f, 405f, ink = BLACK, w = 2f, unit = 13f)
        at(800f, 375f, 1.25f) { path("M-17 -7V-13H17V-7M-17 7V13H17V7", BLACK, null, 1.8f); fish(0f, 0f, 0.72f, BLACK) }
    }

    private fun ArtBuilder.traffic() {
        fill("M0 1236H790V1264H0Z", MAGENTA_TINT)
        fill("M970 1236H1000V1264H970Z", MAGENTA_TINT)
        for (x in listOf(120f, 330f, 560f)) { at(x, 1190f, 1.4f) { flowArrow(0f, 0f, 180f, 56f) }; at(x + 70f, 1310f, 1.4f) { flowArrow(0f, 0f, 0f, 56f) } }
        line(0f, 1150f, 790f, 1150f, MAGENTA, 2.2f, listOf(15f, 7f)); line(0f, 1350f, 790f, 1350f, MAGENTA, 2.2f, listOf(15f, 7f))
        limit(790f, 1130f, 970f, 1130f, 970f, 1360f, 790f, 1360f, w = 2.2f, unit = 20f)
        warningTriangle(880f, 1190f, 1.7f); at(880f, 1300f, 1.3f) { flowArrow(0f, 0f, -90f, 60f, recommended = true) }
    }

    private fun ArtBuilder.areas() {
        // Cable to seaward, with anchoring prohibited over it
        zigzag(100f, 600f, 230f, 1500f, w = 2.2f, period = 13f, amp = 4f)
        limit(60f, 730f, 262f, 730f, 262f, 970f, 60f, 970f, style = Limit.RESTRICTED, w = 2.2f, unit = 20f, tick = 7f)
        anchor(215f, 850f, 1.25f); crossedOut(215f, 852f, 19f, w = 2.4f)
        // Pipeline from the platform to the eastern shore
        pipeline(775f, 910f, 988f, 396f, unit = 26f)
        val pts = FloatArray(56) { i -> val a = 2 * Math.PI * (i / 2) / 28; if (i % 2 == 0) (755 + 50 * kotlin.math.cos(a)).toFloat() else (930 + 50 * kotlin.math.sin(a)).toFloat() }
        limit(*pts, style = Limit.RESTRICTED, unit = 11.2f, tick = 5f, w = 2.2f)
        rect(744f, 924f, 20f, 20f, BLACK, PAPER, 2.4f); dot(754f, 934f, 2.4f); flare(754f, 922f, -90f, 34f)
        // Anchorage
        limit(662f, 640f, 818f, 640f, 818f, 722f, 662f, 722f, w = 2.2f, unit = 17f); anchor(740f, 682f, 1.4f)
        // Compass rose
        at(335f, 1428f, 0.82f) {
            val rose = SymbolCatalog.get("compass-rose").art
            at(-85f, -85f, 1.7f) { rose.ops.forEach { op -> if (op is PathOp) embed(op) } }
        }
    }

    private fun ArtBuilder.lettering() {
        text("KARGA BURNU", 185f, 470f, 21f, bold = true); text("KESTANELİK", 526f, 104f, 24f, bold = true)
        text("Tavşan Adası", 905f, 911f, 12f)
        water("K a r g a   Y a k l a ş m a s ı", 360f, 1000f, 25f, CONTOUR)
    }

    private fun ArtBuilder.soundings() {
        val spots = listOf(
            Triple(440f, 640f, "4" to "2"), Triple(655f, 440f, "3" to "8"), Triple(730f, 505f, "6" to "4"), Triple(820f, 462f, "2" to "9"), Triple(850f, 570f, "7" to "1"),
            Triple(960f, 555f, "5" to "3"), Triple(615f, 740f, "11" to ""), Triple(60f, 660f, "3" to "6"), Triple(45f, 740f, "7" to "5"), Triple(290f, 745f, "6" to "8"),
            Triple(465f, 760f, "9" to "4"), Triple(505f, 840f, "14" to ""), Triple(630f, 800f, "13" to ""), Triple(800f, 788f, "22" to ""), Triple(975f, 780f, "24" to ""),
            Triple(30f, 860f, "12" to ""), Triple(400f, 850f, "13" to ""), Triple(545f, 955f, "23" to ""), Triple(675f, 930f, "22" to ""), Triple(340f, 930f, "18" to ""),
            Triple(30f, 960f, "16" to ""), Triple(470f, 980f, "24" to ""), Triple(640f, 1050f, "29" to ""), Triple(770f, 1040f, "28" to ""), Triple(35f, 1062f, "23" to ""),
            Triple(330f, 1130f, "28" to ""), Triple(560f, 1100f, "33" to ""), Triple(980f, 1110f, "36" to ""), Triple(730f, 1122f, "38" to ""), Triple(45f, 1300f, "41" to ""),
            Triple(130f, 1475f, "52" to ""), Triple(440f, 1395f, "57" to ""), Triple(640f, 1400f, "61" to ""), Triple(870f, 1420f, "58" to ""), Triple(960f, 1460f, "66" to ""), Triple(450f, 1478f, "71" to "")
        )
        for ((x, y, d) in spots) sounding(d.first, d.second, x, y, 19f)
    }
}
