package com.mrhakan.chartsymbols.chart

import com.mrhakan.chartsymbols.catalog.SymbolCatalog
import com.mrhakan.chartsymbols.study.CardState
import com.mrhakan.chartsymbols.study.Schedule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChartsTest {
    private fun area(shape: Shape) = shape.fills.sumOf { p ->
        var a = 0.0
        for (i in p.indices step 2) { val j = (i + 2) % p.size; a += p[i].toDouble() * p[j + 1] - p[j].toDouble() * p[i + 1] }
        kotlin.math.abs(a) / 2
    }

    private fun all(stage: Int) = SymbolCatalog.all.associate { it.id to CardState(stage) }

    @Test
    fun theSeaGrowsAndDeepensAsCardsAreLearned() {
        val total = KnowledgeChart.WIDTH * KnowledgeChart.HEIGHT.toDouble()
        val nothing = KnowledgeChart.survey(emptyMap())
        val met = KnowledgeChart.survey(all(0)); val half = KnowledgeChart.survey(all(3)); val full = KnowledgeChart.survey(all(Schedule.TOP_STAGE))
        assertTrue("There is a coast on day one", area(nothing.foreshore) in total * 0.05..total * 0.3)
        assertTrue(area(met.foreshore) > total * 0.95); assertTrue(area(met.deep) < total * 0.3)
        assertTrue(area(half.shallow) > area(met.shallow)); assertTrue(area(full.deep) > total * 0.95)
    }

    @Test
    fun oneCardChangesOnlyItsSurroundings() {
        val before = KnowledgeChart.survey(emptyMap()); val after = KnowledgeChart.survey(mapOf("wreck-dangerous" to CardState(6)))
        val grown = area(after.foreshore) - area(before.foreshore)
        assertTrue("$grown", grown > 0.5 && grown < 12)
    }

    @Test
    fun everySymbolHasItsOwnPositionAndCanBeTapped() {
        assertEquals(SymbolCatalog.all.size, KnowledgeChart.stations.size)
        for (s in KnowledgeChart.stations) {
            assertTrue(s.x in 0f..KnowledgeChart.WIDTH && s.y in 0f..KnowledgeChart.ROWS.toFloat())
            assertEquals(s.symbol.id, KnowledgeChart.nearest(s.x, s.y).symbol.id)
        }
    }

    @Test
    fun placeNamesSlopeOnceTheAreaIsMostlySea() {
        val seabed = SymbolCatalog.bySection.getValue(com.mrhakan.chartsymbols.catalog.Section.J)
        fun name(cards: Map<String, CardState>) = KnowledgeChart.survey(cards).names.first { it.section == com.mrhakan.chartsymbols.catalog.Section.J }
        assertTrue(!name(emptyMap()).afloat); assertTrue(name(seabed.associate { it.id to CardState(1) }).afloat)
    }

    @Test
    fun everyTargetOnThePracticeChartCanBeHit() {
        assertTrue(PracticeChart.targets.size >= 50)
        assertEquals(PracticeChart.targets.size, PracticeChart.targets.map { it.symbol.id }.toSet().size)
        for (t in PracticeChart.targets) {
            for ((x, y) in t.points) assertTrue("${t.symbol.id} lies off the chart", x in 0f..PracticeChart.WIDTH && y in 0f..PracticeChart.HEIGHT)
            assertNotNull("${t.symbol.id} is covered by its neighbours", t.points.firstOrNull { (x, y) -> PracticeChart.hit(x, y, 0f)?.symbol?.id == t.symbol.id })
        }
        assertEquals(null, PracticeChart.hit(300f, 60f, 5f))
    }
}
