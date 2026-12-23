package com.mrhakan.chartsymbols.study

import com.mrhakan.chartsymbols.catalog.Section
import com.mrhakan.chartsymbols.catalog.SymbolCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class StudyTest {
    private val today = 20_000L
    private val sheet = SymbolCatalog.studySheet

    // ---- schedule -----------------------------------------------------------------------------

    @Test
    fun knowingACardSpacesItOut() {
        var c: CardState? = null
        val waits = (1..7).map { c = Schedule.next(c, Grade.GOOD, today); (c!!.due - today).toInt() }
        assertEquals(listOf(1, 3, 7, 16, 35, 90, 90), waits)
        assertEquals(7, c!!.right)
    }

    @Test
    fun missingACardBringsItBackTodayAndShallower() {
        val c = Schedule.next(CardState(stage = 5, due = today, right = 5), Grade.AGAIN, today)
        assertEquals(3, c.stage); assertEquals(today, c.due); assertEquals(1, c.wrong)
        assertEquals(0, Schedule.next(CardState(stage = 1), Grade.AGAIN, today).stage)
    }

    @Test
    fun hardKeepsTheStageAndNeverWaitsZeroDays() {
        for (stage in 0..Schedule.TOP_STAGE) {
            val c = Schedule.next(CardState(stage = stage), Grade.HARD, today)
            assertEquals(stage, c.stage); assertTrue(c.due > today)
            assertTrue(Schedule.waitDays(CardState(stage), Grade.HARD) <= Schedule.waitDays(CardState(stage), Grade.GOOD))
            assertTrue(Schedule.waitDays(CardState(stage), Grade.GOOD) <= Schedule.waitDays(CardState(stage), Grade.EASY))
        }
    }

    @Test
    fun testsPullBackButDoNotPushAhead() {
        val notDue = CardState(stage = 3, due = today + 5)
        assertEquals(notDue.due, Schedule.afterTest(notDue, true, today)!!.due)
        assertEquals(3, Schedule.afterTest(notDue, true, today)!!.stage)
        assertEquals(4, Schedule.afterTest(notDue.copy(due = today), true, today)!!.stage)
        assertEquals(today, Schedule.afterTest(notDue, false, today)!!.due)
        assertNull("Guessing an unknown symbol does not make it known", Schedule.afterTest(null, true, today))
        assertEquals(1, Schedule.afterTest(null, false, today)!!.wrong)
    }

    @Test
    fun newCardsStartWithTheStudySheetAndStopAtTheDailyNumber() {
        val p = Progress(settings = Settings(newPerDay = 5))
        assertEquals(sheet.take(5), Schedule.newToday(p, today))
        assertEquals(2, Schedule.newToday(p.copy(met = mapOf(today to 3)), today).size)
        assertEquals(0, Schedule.newToday(p.copy(met = mapOf(today to 9)), today).size)
        assertEquals(5, Schedule.newToday(p.copy(met = mapOf(today - 1 to 5)), today).size)
        assertEquals(Section.ECDIS, Schedule.newToday(p.copy(settings = Settings(newCards = NewCards.ECDIS)), today).first().section)
        assertEquals(SymbolCatalog.all.toSet(), Schedule.unseen(p).toSet())
    }

    @Test
    fun streakCountsBackFromTodayOrYesterday() {
        val log = DayLog(1, 1)
        assertEquals(0, Progress().streak(today))
        assertEquals(3, Progress(days = mapOf(today to log, today - 1 to log, today - 2 to log, today - 4 to log)).streak(today))
        assertEquals(2, Progress(days = mapOf(today - 1 to log, today - 2 to log)).streak(today))
        assertEquals(0, Progress(days = mapOf(today - 2 to log)).streak(today))
    }

    @Test
    fun weakCardsAreTheOnesOftenMissed() {
        val p = Progress(mapOf("sand" to CardState(1, right = 1, wrong = 3), "mud" to CardState(1, right = 9, wrong = 1), "clay" to CardState(5, right = 1, wrong = 1), "silt" to CardState(1, right = 2, wrong = 1)))
        assertEquals(listOf("sand", "silt"), Schedule.weak(p).map { it.id })
    }

    // ---- session ------------------------------------------------------------------------------

    @Test
    fun everyNewCardIsMetBeforeItIsAsked() {
        val new = sheet.take(10); val due = sheet.drop(20).take(7)
        val s = Session.build(due, new)
        assertEquals(27, s.total)
        for (n in new) {
            val met = s.queue.indexOf(Turn.Meet(n)); val asked = s.queue.indexOf(Turn.Recall(n))
            assertTrue(met in 0 until asked)
        }
        assertEquals((due + new).toSet(), s.queue.filterIsInstance<Turn.Recall>().map { it.symbol }.toSet())
        assertTrue(Session.build(emptyList(), emptyList()).finished)
    }

    @Test
    fun missedCardsComeBackAfterAFewOthersUntilKnown() {
        var s = Session.build(sheet.take(8), emptyList())
        val first = s.current!!
        s = s.graded(Grade.AGAIN)
        assertEquals(Session.GAP, s.queue.indexOf(first)); assertEquals(0, s.done)
        while (!s.finished) s = s.graded(Grade.GOOD)
        assertEquals(8, s.done)
        val alone = Session.build(sheet.take(1), emptyList()).graded(Grade.AGAIN)
        assertFalse(alone.finished)
    }

    // ---- tests --------------------------------------------------------------------------------

    @Test
    fun everySymbolCanBeAskedFairly() {
        val random = Random(1)
        for (symbol in SymbolCatalog.all) for (ask in Ask.entries) {
            val q = Quiz.question(symbol, SymbolCatalog.all, ask, random)
            assertEquals(Quiz.OPTIONS, q.options.toSet().size)
            assertTrue(symbol in q.options)
            assertEquals("Paper and ECDIS must not be mixed: ${symbol.id}", 1, q.options.map { it.section == Section.ECDIS }.toSet().size)
        }
    }

    @Test
    fun optionsAreLookAlikesFirst() {
        val q = Quiz.question(SymbolCatalog.get("cardinal-north"), SymbolCatalog.all, Ask.NAME, Random(2))
        assertEquals(setOf("cardinal-north", "cardinal-east", "cardinal-south", "cardinal-west"), q.options.map { it.id }.toSet())
        assertTrue(LookAlikes.allIds.all { SymbolCatalog.find(it) != null })
    }

    @Test
    fun shortPoolsStillWork() {
        val one = Quiz.build(listOf(SymbolCatalog.get("sand")), random = Random(3))
        assertEquals(1, one.size); assertEquals(4, one.single().options.size)
        assertTrue(Quiz.build(emptyList()).isEmpty())
        val sprint = Sprint.start(listOf(SymbolCatalog.get("sand")), Random(1)).next(listOf(SymbolCatalog.get("sand")), Random(1))
        assertEquals("sand", sprint.question.answer.id)
    }

    @Test
    fun quizRunCountsAndCollectsMistakes() {
        var run = QuizRun(Quiz.build(sheet, random = Random(5)))
        assertEquals(run, run.next())
        val wrong = run.current
        run = run.answered(wrong.options.first { it.id != wrong.answer.id }).next()
        while (!run.finished) run = run.answered(run.current.answer).next()
        assertEquals(9, run.right); assertEquals(listOf(wrong.answer), run.mistakes)
    }

    @Test
    fun huntScoresFirstTapsAndRevealsAfterThreeMisses() {
        var h = Hunt.start(Random(6))
        assertEquals(Hunt.LENGTH, h.targets.map { it.symbol.id }.toSet().size)
        h = h.tapped(h.target.symbol.id)
        assertTrue(h.found); assertEquals(1, h.score)
        h = h.next()
        val other = h.targets.last().symbol.id
        h = h.tapped(null); assertEquals(0, h.misses)
        repeat(Hunt.MAX_MISSES) { h = h.tapped(other) }
        assertTrue(h.found && h.revealed); assertEquals(1, h.score)
        h = h.next(); h = h.tapped(other).tapped(h.target.symbol.id)
        assertTrue(h.found && !h.revealed); assertEquals("Only first taps score", 1, h.score)
    }
}
