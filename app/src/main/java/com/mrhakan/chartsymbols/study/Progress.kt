package com.mrhakan.chartsymbols.study

import kotlinx.serialization.Serializable

/** What the user knows about one symbol. */
@Serializable
data class CardState(
    /** 0 = just met, [Schedule.TOP_STAGE] = firmly known. */
    val stage: Int = 0,
    /** Epoch day on which the card should come back. */
    val due: Long = 0,
    val right: Int = 0,
    val wrong: Int = 0,
    /** Epoch day of the last answer. */
    val last: Long = 0
)

@Serializable
data class DayLog(val answered: Int = 0, val right: Int = 0)

@Serializable
enum class NewCards { STUDY_SHEET, PAPER, ECDIS }

@Serializable
enum class Palette { SYSTEM, DAY, DUSK, NIGHT }

@Serializable
enum class LanguageChoice { SYSTEM, TR, EN }

@Serializable
data class Settings(
    val language: LanguageChoice = LanguageChoice.SYSTEM,
    val palette: Palette = Palette.SYSTEM,
    val newPerDay: Int = 10,
    val newCards: NewCards = NewCards.STUDY_SHEET,
    val haptics: Boolean = true
)

/** Everything the app remembers. Stored as one JSON document. */
@Serializable
data class Progress(
    val cards: Map<String, CardState> = emptyMap(),
    val starred: Set<String> = emptySet(),
    /** Epoch day to what was answered that day. */
    val days: Map<Long, DayLog> = emptyMap(),
    /** Epoch day to how many cards were met for the first time that day. */
    val met: Map<Long, Int> = emptyMap(),
    val bestSprint: Int = 0,
    val bestHunt: Int = 0,
    val settings: Settings = Settings()
) {
    /** Days in a row with at least one answer, counting back from today or yesterday. */
    fun streak(today: Long): Int {
        var day = if ((days[today]?.answered ?: 0) > 0) today else today - 1
        var n = 0
        while ((days[day]?.answered ?: 0) > 0) { n++; day-- }
        return n
    }

    fun answeredOn(day: Long) = days[day]?.answered ?: 0
}
