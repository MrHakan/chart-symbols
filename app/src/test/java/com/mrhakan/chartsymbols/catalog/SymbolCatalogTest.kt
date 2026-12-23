package com.mrhakan.chartsymbols.catalog

import com.mrhakan.chartsymbols.art.PathOp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SymbolCatalogTest {
    private val all = SymbolCatalog.all

    @Test
    fun idsAreUnique() = assertEquals(all.size, all.map { it.id }.toSet().size)

    /** A picture shared by two cards would make a test question unanswerable. */
    @Test
    fun noTwoSymbolsHaveTheSameDrawing() {
        val same = all.groupBy { it.art }.values.filter { it.size > 1 }.map { g -> g.map { it.id } }
        assertTrue("Same drawing: $same", same.isEmpty())
    }

    /** Options in a test come from the same group, so names must be unique there, in both languages. */
    @Test
    fun namesAreUniqueWithinPaperAndWithinEcdis() {
        for (group in all.groupBy { it.section == Section.ECDIS }.values) for (lang in Lang.entries) {
            val twice = group.groupBy { it.name(lang) }.filter { it.value.size > 1 }.keys
            assertTrue("$lang: $twice", twice.isEmpty())
        }
    }

    @Test
    fun everyCardIsWrittenOutInBothLanguages() {
        for (s in all) for (text in listOf(s.tr, s.en)) {
            assertTrue("${s.id} name", text.name.isNotBlank())
            assertTrue("${s.id} meaning", text.meaning.length > 15 && text.meaning.last() in ".!”")
            assertTrue("${s.id} tip", text.tip.length > 12)
        }
        // Texts are written per symbol, never filled from a template.
        for (texts in listOf(all.map { it.tr.meaning }, all.map { it.en.meaning }, all.map { it.tr.tip }, all.map { it.en.tip }))
            assertEquals(texts.size, texts.toSet().size)
    }

    /** The lettering is the question for abbreviations, so the name must not repeat it. */
    @Test
    fun seabedNamesDoNotGiveTheAbbreviationAway() {
        for (s in all.filter { it.section == Section.J }) for (code in s.art.lettering.filter { it.length <= 3 && it.any(Char::isLetter) })
            for (lang in Lang.entries) assertTrue("${s.id}: $code", !s.name(lang).contains("($code"))
    }

    @Test
    fun numbersFollowTheSection() {
        for (s in all.filter { it.ref.isNotEmpty() }) assertTrue("${s.id} ${s.ref}", s.ref.startsWith(s.section.letter))
        assertEquals(listOf("mussels"), all.filter { it.ref.isEmpty() && it.section != Section.ECDIS }.map { it.id })
    }

    @Test
    fun studySheetKeepsItsFourLists() {
        assertEquals(listOf(14, 28, 16, 7), Deck.entries.map { it.ids.size })
        for (d in Deck.entries) assertEquals(d.ids.size, d.ids.toSet().size)
        assertEquals(60, SymbolCatalog.studySheet.size)
        assertTrue(SymbolCatalog.decksOf(SymbolCatalog.get("anchorage-area")).containsAll(listOf(Deck.MEANINGS, Deck.LIMITS)))
    }

    @Test
    fun searchFindsNamesCodesAndNumbers() {
        assertEquals("sand", SymbolCatalog.search("S").first().id)
        assertEquals("wreck-dangerous", SymbolCatalog.search("k28").single().id)
        assertTrue(SymbolCatalog.search("obstn").map { it.id }.containsAll(listOf("obstruction-unknown", "obstruction-known", "obstruction-swept")))
        assertTrue(SymbolCatalog.search("şamandıra").isNotEmpty())
        assertEquals(SymbolCatalog.search("şamandıra"), SymbolCatalog.search("SAMANDIRA"))
        assertEquals("cardinal-east", SymbolCatalog.search("Q(3)10s").first().id)
        assertTrue(SymbolCatalog.search("lighthouse zzz").isEmpty())
        assertEquals(all, SymbolCatalog.search("  "))
        assertNull(SymbolCatalog.find("nope"))
    }

    /** INT 1: what floats is written in sloping letters, what is fixed upright. */
    @Test
    fun letteringRule() {
        assertTrue(SymbolCatalog.get("lateral-port-a").sloping)
        assertTrue(SymbolCatalog.get("wreck-dangerous").sloping)
        assertTrue(!SymbolCatalog.get("beacon").sloping)
        assertTrue(!SymbolCatalog.get("minaret").sloping)
    }

    @Test
    fun lightRhythms() {
        val flash = SymbolCatalog.get("light-flashing").rhythm!!
        assertTrue(flash.isLit(0.1f)); assertTrue(!flash.isLit(2f)); assertTrue(flash.isLit(flash.period + 0.1f))
        fun lit(id: String) = SymbolCatalog.get(id).rhythm!!.let { r -> r.lit.sumOf { (it.endInclusive - it.start).toDouble() } / r.period }
        assertTrue(lit("light-occulting") > 0.5); assertEquals(0.5, lit("light-isophase"), 1e-6); assertTrue(lit("light-flashing") < 0.5)
        fun flashes(id: String) = SymbolCatalog.get(id).rhythm!!.lit.size
        assertEquals(listOf(3, 7, 9), listOf("cardinal-east", "cardinal-south", "cardinal-west").map(::flashes))
        for (s in all) s.rhythm?.let { r -> assertTrue(s.id, r.lit.all { it.start >= 0 && it.endInclusive <= r.period }) }
    }

    @Test
    fun pathsAreWellFormed() {
        for (s in all) for (op in s.art.ops + s.art.backdrop) if (op is PathOp) {
            assertTrue("${s.id}: ${op.d}", op.d.startsWith("M") && "NaN" !in op.d && "Infinity" !in op.d && "E" !in op.d)
            assertTrue(s.id, op.stroke != null || op.fill != null)
        }
    }
}
