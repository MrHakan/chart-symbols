package com.mrhakan.chartsymbols.study

import com.mrhakan.chartsymbols.catalog.Symbol

/** One turn of a study session. */
sealed interface Turn {
    val symbol: Symbol

    /** First meeting: symbol and explanation together. */
    data class Meet(override val symbol: Symbol) : Turn

    /** Recall: the symbol alone, the answer on request. */
    data class Recall(override val symbol: Symbol) : Turn
}

/**
 * Queue for one sitting. New cards are introduced in small groups and asked back a few turns
 * later; missed cards return after [GAP] others.
 */
data class Session(val queue: List<Turn>, val done: Int = 0) {
    val current: Turn? get() = queue.firstOrNull()
    val total: Int get() = done + queue.size
    val finished: Boolean get() = queue.isEmpty()

    fun met(): Session = copy(queue = queue.drop(1), done = done + 1)

    fun graded(grade: Grade): Session {
        val turn = current ?: return this
        val rest = queue.drop(1)
        if (grade != Grade.AGAIN) return copy(queue = rest, done = done + 1)
        val at = minOf(GAP, rest.size)
        return copy(queue = rest.take(at) + turn + rest.drop(at), done = done)
    }

    companion object {
        const val GAP = 4
        private const val GROUP = 4
        const val MAX_REVIEWS = 40

        fun build(due: List<Symbol>, new: List<Symbol>): Session {
            val turns = mutableListOf<Turn>()
            val reviews = ArrayDeque(due.take(MAX_REVIEWS))
            val groups = new.chunked(GROUP)
            // Spread the new groups between the reviews instead of stacking them at one end.
            val stride = if (groups.isEmpty()) reviews.size else (reviews.size + groups.size) / (groups.size + 1)
            repeat(stride) { reviews.removeFirstOrNull()?.let { turns += Turn.Recall(it) } }
            for (group in groups) {
                group.forEach { turns += Turn.Meet(it) }
                group.forEach { turns += Turn.Recall(it) }
                repeat(stride) { reviews.removeFirstOrNull()?.let { turns += Turn.Recall(it) } }
            }
            reviews.forEach { turns += Turn.Recall(it) }
            return Session(turns)
        }
    }
}
