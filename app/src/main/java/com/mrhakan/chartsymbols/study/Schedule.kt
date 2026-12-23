package com.mrhakan.chartsymbols.study

import com.mrhakan.chartsymbols.catalog.Section
import com.mrhakan.chartsymbols.catalog.Symbol
import com.mrhakan.chartsymbols.catalog.SymbolCatalog

enum class Grade { AGAIN, HARD, GOOD, EASY }

/**
 * Spaced repetition. Each correct answer moves a card one stage deeper and doubles, roughly,
 * the time until it is asked again. A miss brings it back into shallow water.
 */
object Schedule {
    /** Days until the next review, by stage. */
    val INTERVALS = intArrayOf(0, 1, 3, 7, 16, 35, 90)
    val TOP_STAGE = INTERVALS.lastIndex

    /** A card at this stage or deeper counts as learned. */
    const val LEARNED_STAGE = 4

    /** Depth shown on the knowledge chart, in metres. */
    private val DEPTHS = intArrayOf(1, 3, 6, 12, 22, 45, 90)

    fun depthOf(stage: Int) = DEPTHS[stage.coerceIn(0, TOP_STAGE)]

    fun next(state: CardState?, grade: Grade, today: Long): CardState {
        val s = state ?: CardState()
        val stage = when (grade) {
            Grade.AGAIN -> (s.stage - 2).coerceAtLeast(0)
            Grade.HARD -> s.stage
            Grade.GOOD -> s.stage + 1
            Grade.EASY -> s.stage + 2
        }.coerceIn(0, TOP_STAGE)
        val wait = when (grade) {
            Grade.AGAIN -> 0
            Grade.HARD -> maxOf(1, INTERVALS[stage] / 2)
            else -> INTERVALS[stage]
        }
        return s.copy(
            stage = stage,
            due = today + wait,
            right = s.right + if (grade == Grade.AGAIN) 0 else 1,
            wrong = s.wrong + if (grade == Grade.AGAIN) 1 else 0,
            last = today
        )
    }

    fun waitDays(state: CardState?, grade: Grade): Int = (next(state, grade, 0).due).toInt()

    /**
     * Outcome of a test question. Tests may pull a card back or move a due card on, but answering a
     * card that is not due yet does not push it further away: guessing one of four is weak evidence.
     */
    fun afterTest(state: CardState?, correct: Boolean, today: Long): CardState? = when {
        !correct -> next(state, Grade.AGAIN, today)
        state == null -> null
        state.due <= today -> next(state, Grade.GOOD, today)
        else -> state.copy(right = state.right + 1, last = today)
    }

    fun due(progress: Progress, today: Long): List<Symbol> =
        SymbolCatalog.all.filter { s -> progress.cards[s.id]?.let { it.due <= today } == true }
            .sortedWith(compareBy({ progress.cards.getValue(it.id).stage }, { progress.cards.getValue(it.id).due }))

    /** Unseen cards in learning order, starting with the group chosen in the settings. */
    fun unseen(progress: Progress): List<Symbol> {
        val sheet = SymbolCatalog.studySheet
        val paper = SymbolCatalog.all.filter { it.section != Section.ECDIS }
        val ecdis = SymbolCatalog.all.filter { it.section == Section.ECDIS }
        val order = when (progress.settings.newCards) {
            NewCards.STUDY_SHEET -> sheet + paper + ecdis
            NewCards.PAPER -> paper + ecdis
            NewCards.ECDIS -> ecdis + sheet + paper
        }
        return order.distinct().filter { it.id !in progress.cards }
    }

    fun newToday(progress: Progress, today: Long): List<Symbol> =
        unseen(progress).take((progress.settings.newPerDay - (progress.met[today] ?: 0)).coerceAtLeast(0))

    fun learned(progress: Progress, symbols: List<Symbol>) = symbols.count { (progress.cards[it.id]?.stage ?: -1) >= LEARNED_STAGE }

    /** Cards answered wrongly more than once in five, worst first. */
    fun weak(progress: Progress): List<Symbol> = SymbolCatalog.all.mapNotNull { s ->
        val c = progress.cards[s.id] ?: return@mapNotNull null
        if (c.wrong == 0 || c.stage >= LEARNED_STAGE) return@mapNotNull null
        val rate = c.wrong.toFloat() / (c.wrong + c.right)
        if (rate > 0.2f) s to rate else null
    }.sortedByDescending { it.second }.map { it.first }
}
