package com.mrhakan.chartsymbols.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.github.takahirom.roborazzi.captureRoboImage
import com.mrhakan.chartsymbols.catalog.Deck
import com.mrhakan.chartsymbols.catalog.SymbolCatalog
import com.mrhakan.chartsymbols.store.MemoryProgressStore
import com.mrhakan.chartsymbols.study.CardState
import com.mrhakan.chartsymbols.study.DayLog
import com.mrhakan.chartsymbols.study.LanguageChoice
import com.mrhakan.chartsymbols.study.Palette
import com.mrhakan.chartsymbols.study.Progress
import com.mrhakan.chartsymbols.study.Schedule
import com.mrhakan.chartsymbols.study.Settings
import com.mrhakan.chartsymbols.study.Turn
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.random.Random

/** Walks through the app and saves what each screen looks like to build/screens. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w393dp-h852dp-420dpi")
class ScreensTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private val today = 20_000L
    private lateinit var model: AppViewModel

    private fun open(progress: Progress) {
        // Animations off, as when the user removes them in the system settings: the lamps stand still.
        android.provider.Settings.Global.putFloat(rule.activity.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        model = AppViewModel(MemoryProgressStore(progress)) { today }
        rule.setContent { ChartSymbolsApp(model) }
        rule.waitUntil(5_000) { model.progress.value != null }
        settle()
    }

    /** The knowledge chart is computed on a background thread. */
    private fun settle() { repeat(12) { Thread.sleep(15); rule.waitForIdle() } }

    private fun shoot(name: String) { settle(); rule.onRoot().captureRoboImage("build/screens/$name.png") }

    private fun half(palette: Palette = Palette.DAY, language: LanguageChoice = LanguageChoice.TR): Progress {
        val random = Random(4)
        val sheet = SymbolCatalog.studySheet.map { it.id }.toSet()
        val cards = SymbolCatalog.all.mapIndexedNotNull { i, s ->
            val chance = if (s.id in sheet) 0.95 else if (i in 95..150) 0.75 else 0.2
            if (random.nextDouble() > chance) null
            else s.id to CardState(stage = random.nextInt(if (s.id in sheet) 7 else 4), due = today + random.nextInt(-1, 20), right = random.nextInt(6), wrong = random.nextInt(4), last = today - 1)
        }.toMap()
        return Progress(cards, starred = setOf("wreck-dangerous", "cardinal-east"), days = (1L..6L).associate { today - it to DayLog(30, 24) }, bestSprint = 23, bestHunt = 7, settings = Settings(language, palette))
    }

    @Test fun todayFirstDay() { open(Progress(settings = Settings(LanguageChoice.TR, Palette.DAY))); shoot("today-first") }
    @Test fun todayHalfway() { open(half()); shoot("today-half") }
    @Test fun todayDusk() { open(half(Palette.DUSK)); shoot("today-dusk") }
    @Test fun todayNight() { open(half(Palette.NIGHT, LanguageChoice.EN)); shoot("today-night") }

    @Test
    fun studyingMeetsAsksAndSaves() {
        open(Progress(settings = Settings(LanguageChoice.TR, Palette.DAY)))
        rule.onNodeWithText(TurkishStrings.start).performScrollTo().performClick()
        shoot("study-meet")
        repeat(4) { rule.onNodeWithText(TurkishStrings.understood).performClick(); rule.waitForIdle() }
        shoot("study-ask")
        rule.onNodeWithText(TurkishStrings.showAnswer).performClick()
        shoot("study-answer")
        val first = model.session!!.current!!.symbol.id
        rule.onNodeWithText(TurkishStrings.good).performClick()
        rule.waitForIdle()
        assertEquals(1, model.progress.value!!.cards.getValue(first).stage)
        assertEquals(4, model.progress.value!!.met[today])
        // Leaving keeps what was learned.
        rule.onNodeWithContentDescription(TurkishStrings.close).performClick()
        rule.waitForIdle()
        assertTrue(model.session == null)
        assertEquals(4, model.progress.value!!.cards.size)
        rule.onNodeWithText(TurkishStrings.sheetTitle).assertExists()
    }

    /** A small phone with large text: everything has to stay reachable. */
    @Test
    @Config(qualifiers = "w340dp-h620dp-xhdpi", fontScale = 1.4f)
    fun smallScreenLargeText() {
        open(half())
        shoot("small-today")
        rule.onNodeWithText(TurkishStrings.start).performScrollTo().performClick()
        settle()
        while (model.session!!.current is Turn.Meet) { rule.onNodeWithText(TurkishStrings.understood).performClick(); rule.waitForIdle() }
        rule.onNodeWithText(TurkishStrings.showAnswer).performClick()
        shoot("small-study")
        rule.onNodeWithText(TurkishStrings.again).performClick()
        rule.onNodeWithContentDescription(TurkishStrings.close).performClick()
        rule.onNodeWithText(TurkishStrings.practice).performClick()
        rule.onNodeWithText(TurkishStrings.testMode).performScrollTo().performClick()
        shoot("small-quiz")
        rule.onNodeWithContentDescription(TurkishStrings.close).performClick()
        rule.onNodeWithText(TurkishStrings.chart).performClick()
        rule.onNodeWithText(TurkishStrings.startHunt).performClick()
        shoot("small-hunt")
    }

    @Test
    fun testingShowsAnswerAndMistakes() {
        open(half())
        rule.onNodeWithText(TurkishStrings.practice).performClick()
        shoot("practice")
        rule.onNodeWithText(TurkishStrings.testMode).performClick()
        val q = model.quiz!!.current
        rule.runOnIdle { model.answerQuiz(q.options.first { it.id != q.answer.id }) }
        shoot("quiz-name")
        rule.onNodeWithText(TurkishStrings.next).performClick()
        rule.runOnIdle { model.answerQuiz(model.quiz!!.current.answer) }
        shoot("quiz-symbol")
        while (!model.quiz!!.finished) rule.runOnIdle { if (model.quiz!!.chosen == null) model.answerQuiz(model.quiz!!.current.options.first()); model.nextQuestion() }
        shoot("quiz-result")
    }

    @Test
    fun anotherRoundStaysInTheSameList() {
        open(half())
        rule.onNodeWithText("Admiralty: sınırlar").performScrollTo().performClick()
        rule.onNodeWithText(TurkishStrings.testMode).performClick()
        val limits = SymbolCatalog.deck(Deck.LIMITS).toSet()
        rule.runOnIdle { while (!model.quiz!!.finished) { model.answerQuiz(model.quiz!!.current.options.first()); model.nextQuestion() } }
        rule.onNodeWithText(TurkishStrings.again2).performClick()
        rule.waitForIdle()
        assertEquals(limits, model.quiz!!.questions.map { it.answer }.toSet())
        rule.onNodeWithContentDescription(TurkishStrings.close).performClick()
        rule.onNodeWithText("Admiralty: sınırlar").assertExists()
    }

    /** Answering well empties the list of weak symbols in the middle of the round. */
    @Test
    fun sprintSurvivesTheWeakListRunningEmpty() {
        open(Progress(mapOf("sand" to CardState(3, due = today, right = 1, wrong = 1)), settings = Settings(LanguageChoice.TR, Palette.DAY)))
        rule.runOnIdle {
            model.scope = Scope.Weak
            assertEquals(listOf("sand"), model.pool(Scope.Weak).map { it.id })
            model.startSprint()
            repeat(5) { model.answerSprint(model.sprint!!.question.answer); model.nextSprint() }
        }
        rule.waitUntil(5_000) { model.pool(Scope.Weak).isEmpty() }
        rule.runOnIdle { model.answerSprint(model.sprint!!.question.answer); model.nextSprint(); assertEquals(6, model.sprint!!.score) }
    }

    @Test
    fun symbolsCanBeSearchedAndOpened() {
        open(half())
        rule.onNodeWithText(TurkishStrings.symbols).performClick()
        shoot("symbols")
        rule.onNodeWithContentDescription(TurkishStrings.search).performTextInput("samandira")
        shoot("symbols-search")
        rule.onNodeWithContentDescription(TurkishStrings.clear).performClick()
        rule.onNodeWithContentDescription(TurkishStrings.search).performTextInput("zzz")
        rule.onNodeWithText(TurkishStrings.noResults("zzz")).assertExists()
    }

    @Test
    fun detail() {
        open(half())
        rule.onNodeWithText(TurkishStrings.symbols).performClick()
        rule.onNodeWithContentDescription(TurkishStrings.search).performTextInput("Q(3)")
        rule.onNode(hasText("Doğu kardinal")).performClick()
        shoot("detail")
    }

    @Test
    fun chartHunt() {
        open(half())
        rule.onNodeWithText(TurkishStrings.chart).performClick()
        shoot("chart")
        rule.onNodeWithText(TurkishStrings.startHunt).performClick()
        val wrong = model.hunt!!.targets.last().symbol
        rule.runOnIdle { model.huntTap(wrong.id) }
        shoot("chart-hunt")
        rule.onNodeWithText(TurkishStrings.huntWrong(wrong.tr.name)).assertExists()
    }

    @Test fun settings() { open(half()); rule.onNode(hasContentDescription(TurkishStrings.settings)).performClick(); shoot("settings") }
    @Test fun deck() { open(half()); rule.onNodeWithText("Admiralty: tehlikeler").performScrollTo().performClick(); shoot("deck") }

    @Test
    fun sprint() {
        open(half(Palette.DUSK, LanguageChoice.EN))
        rule.onNodeWithText(EnglishStrings.practice).performClick()
        settle()
        rule.mainClock.autoAdvance = false
        rule.onNodeWithText(EnglishStrings.sprint).performClick()
        rule.mainClock.advanceTimeBy(9_000)
        rule.onRoot().captureRoboImage("build/screens/sprint.png")
        rule.mainClock.advanceTimeBy(56_000)
        assertTrue(model.sprint!!.finished)
    }
}
