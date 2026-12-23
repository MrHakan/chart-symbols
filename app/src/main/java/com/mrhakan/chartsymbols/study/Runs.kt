package com.mrhakan.chartsymbols.study

import com.mrhakan.chartsymbols.catalog.Symbol
import com.mrhakan.chartsymbols.chart.PracticeChart
import com.mrhakan.chartsymbols.chart.Target
import kotlin.random.Random

/** A test in progress. */
data class QuizRun(
    val questions: List<Question>,
    val index: Int = 0,
    val chosen: Symbol? = null,
    val right: Int = 0,
    val mistakes: List<Symbol> = emptyList()
) {
    val finished get() = index >= questions.size
    val current get() = questions[index.coerceAtMost(questions.lastIndex)]
    val last get() = index == questions.lastIndex

    fun answered(choice: Symbol): QuizRun {
        val ok = choice.id == current.answer.id
        return copy(chosen = choice, right = right + if (ok) 1 else 0, mistakes = if (ok) mistakes else mistakes + current.answer)
    }

    fun next() = if (chosen == null) this else copy(index = index + 1, chosen = null)
}

/** As many names as possible in one minute. */
data class Sprint(
    val question: Question,
    val score: Int = 0,
    val chosen: Symbol? = null,
    val mistakes: List<Symbol> = emptyList(),
    val finished: Boolean = false,
    val record: Boolean = false
) {
    fun answered(choice: Symbol): Sprint {
        val ok = choice.id == question.answer.id
        return copy(chosen = choice, score = score + if (ok) 1 else 0, mistakes = if (ok || question.answer in mistakes) mistakes else mistakes + question.answer)
    }

    fun next(pool: List<Symbol>, random: Random = Random.Default): Sprint {
        val others = pool.filter { it.id != question.answer.id }.ifEmpty { pool }
        return copy(question = Quiz.question(others.random(random), pool, Ask.NAME, random), chosen = null)
    }

    companion object {
        const val SECONDS = 60
        fun start(pool: List<Symbol>, random: Random = Random.Default) = Sprint(Quiz.question(pool.random(random), pool, Ask.NAME, random))
    }
}

/** Finding named symbols on the practice chart. */
data class Hunt(
    val targets: List<Target>,
    val index: Int = 0,
    val misses: Int = 0,
    val found: Boolean = false,
    /** Shown after too many wrong taps instead of being found. */
    val revealed: Boolean = false,
    /** Id of the last wrong symbol; empty when the tap hit nothing; null when there is nothing to report. */
    val wrong: String? = null,
    val score: Int = 0
) {
    val finished get() = index >= targets.size
    val target get() = targets[index.coerceAtMost(targets.lastIndex)]

    fun tapped(symbolId: String?): Hunt = when {
        symbolId == target.symbol.id -> copy(found = true, wrong = null, score = score + if (misses == 0) 1 else 0)
        symbolId == null -> copy(wrong = "")
        misses + 1 >= MAX_MISSES -> copy(misses = misses + 1, found = true, revealed = true, wrong = symbolId)
        else -> copy(misses = misses + 1, wrong = symbolId)
    }

    fun next() = copy(index = index + 1, misses = 0, found = false, revealed = false, wrong = null)

    companion object {
        const val LENGTH = 10
        const val MAX_MISSES = 3
        fun start(random: Random = Random.Default) = Hunt(PracticeChart.targets.shuffled(random).take(LENGTH))
    }
}
