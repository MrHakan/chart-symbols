package com.mrhakan.chartsymbols.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.mrhakan.chartsymbols.catalog.Deck
import com.mrhakan.chartsymbols.catalog.Symbol
import com.mrhakan.chartsymbols.catalog.SymbolCatalog
import com.mrhakan.chartsymbols.store.FileProgressStore
import com.mrhakan.chartsymbols.store.ProgressStore
import com.mrhakan.chartsymbols.study.DayLog
import com.mrhakan.chartsymbols.study.CardState
import com.mrhakan.chartsymbols.study.Grade
import com.mrhakan.chartsymbols.study.Hunt
import com.mrhakan.chartsymbols.study.Progress
import com.mrhakan.chartsymbols.study.Quiz
import com.mrhakan.chartsymbols.study.QuizRun
import com.mrhakan.chartsymbols.study.Schedule
import com.mrhakan.chartsymbols.study.Session
import com.mrhakan.chartsymbols.study.Settings
import com.mrhakan.chartsymbols.study.Sprint
import com.mrhakan.chartsymbols.study.Turn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Which symbols a practice round draws from. */
sealed interface Scope {
    data object All : Scope
    data object Sheet : Scope
    data object Weak : Scope
    data object Starred : Scope
    data class List(val deck: Deck) : Scope
}

class AppViewModel(private val store: ProgressStore, private val clock: () -> Long = { LocalDate.now().toEpochDay() }) : ViewModel() {
    /** Null until the saved progress has been read. */
    val progress: StateFlow<Progress?> = store.progress.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val today: Long get() = clock()

    var session by mutableStateOf<Session?>(null); private set
    var quiz by mutableStateOf<QuizRun?>(null); private set
    var sprint by mutableStateOf<Sprint?>(null); private set
    var hunt by mutableStateOf<Hunt?>(null); private set
    var scope by mutableStateOf<Scope>(Scope.All)

    /** Symbols of the running round. Kept, because "weak" and "starred" change while answers are given. */
    private var roundPool: List<Symbol> = emptyList()

    private fun save(change: (Progress) -> Progress) { viewModelScope.launch { store.update(change) } }
    private val now: Progress get() = progress.value ?: Progress()

    // ---- study --------------------------------------------------------------------------------

    /** [extra] asks for new cards beyond the daily number. */
    fun startStudy(extra: Boolean = false) {
        val p = now
        val new = if (extra) Schedule.unseen(p).take(p.settings.newPerDay) else Schedule.newToday(p, today)
        session = Session.build(Schedule.due(p, today), new)
    }

    fun studyList(deck: Deck) {
        val p = now
        val symbols = SymbolCatalog.deck(deck)
        val open = symbols.filter { (p.cards[it.id]?.due ?: 0) <= today }.ifEmpty { symbols }
        session = Session.build(open.filter { it.id in p.cards }, open.filter { it.id !in p.cards })
    }

    fun met() {
        val symbol = (session?.current as? Turn.Meet)?.symbol ?: return
        session = session?.met()
        val day = today
        save { p ->
            if (symbol.id in p.cards) p
            else p.copy(cards = p.cards + (symbol.id to CardState(due = day, last = day)), met = p.met + (day to (p.met[day] ?: 0) + 1))
        }
    }

    fun grade(grade: Grade) {
        val symbol = (session?.current as? Turn.Recall)?.symbol ?: return
        session = session?.graded(grade)
        val day = today
        save { p -> p.copy(cards = p.cards + (symbol.id to Schedule.next(p.cards[symbol.id], grade, day))).logged(day, grade != Grade.AGAIN) }
    }

    fun endStudy() { session = null }

    // ---- practice -----------------------------------------------------------------------------

    fun pool(scope: Scope): List<Symbol> = when (scope) {
        Scope.All -> SymbolCatalog.all
        Scope.Sheet -> SymbolCatalog.studySheet
        Scope.Weak -> Schedule.weak(now)
        Scope.Starred -> SymbolCatalog.all.filter { it.id in now.starred }
        is Scope.List -> SymbolCatalog.deck(scope.deck)
    }

    fun startQuiz(symbols: List<Symbol> = pool(scope)) {
        if (symbols.isEmpty()) return
        roundPool = symbols
        quiz = QuizRun(Quiz.build(symbols))
    }

    /** Another round from the same symbols. */
    fun againQuiz() = startQuiz(roundPool)

    fun retryMistakes() { quiz?.mistakes?.takeIf { it.isNotEmpty() }?.let { quiz = QuizRun(Quiz.build(it)) } }

    fun answerQuiz(choice: Symbol): Boolean {
        val run = quiz ?: return false
        if (run.chosen != null) return false
        quiz = run.answered(choice)
        return tested(run.current.answer, choice.id == run.current.answer.id)
    }

    fun nextQuestion() { quiz = quiz?.next() }
    fun endQuiz() { quiz = null }

    fun startSprint(symbols: List<Symbol> = pool(scope)) {
        if (symbols.isEmpty()) return
        roundPool = symbols
        sprint = Sprint.start(symbols)
    }

    fun againSprint() = startSprint(roundPool)

    fun answerSprint(choice: Symbol): Boolean {
        val run = sprint ?: return false
        if (run.chosen != null) return false
        sprint = run.answered(choice)
        return tested(run.question.answer, choice.id == run.question.answer.id)
    }

    fun nextSprint() { sprint = sprint?.next(roundPool) }

    fun finishSprint() {
        val run = sprint ?: return
        if (run.finished) return
        val record = run.score > now.bestSprint
        sprint = run.copy(finished = true, record = record)
        if (record) save { it.copy(bestSprint = maxOf(it.bestSprint, run.score)) }
    }

    fun endSprint() { sprint = null }

    fun startHunt() { hunt = Hunt.start() }

    fun huntTap(symbolId: String?): Boolean {
        val run = hunt ?: return false
        if (run.found || run.finished) return false
        val after = run.tapped(symbolId)
        hunt = after
        if (after.found && !after.revealed) tested(run.target.symbol, run.misses == 0)
        return after.found && !after.revealed
    }

    fun nextHunt() {
        val after = hunt?.next() ?: return
        hunt = after
        if (after.finished) save { it.copy(bestHunt = maxOf(it.bestHunt, after.score)) }
    }

    fun endHunt() { hunt = null }

    private fun tested(symbol: Symbol, correct: Boolean): Boolean {
        val day = today
        save { p ->
            val state = Schedule.afterTest(p.cards[symbol.id], correct, day)
            (if (state == null) p else p.copy(cards = p.cards + (symbol.id to state))).logged(day, correct)
        }
        return correct
    }

    private fun Progress.logged(day: Long, right: Boolean): Progress {
        val log = days[day] ?: DayLog()
        return copy(days = days + (day to DayLog(log.answered + 1, log.right + if (right) 1 else 0)))
    }

    // ---- the rest -----------------------------------------------------------------------------

    fun toggleStar(id: String) = save { it.copy(starred = if (id in it.starred) it.starred - id else it.starred + id) }
    fun settings(change: (Settings) -> Settings) = save { it.copy(settings = change(it.settings)) }
    fun reset() = save { Progress(starred = it.starred, settings = it.settings) }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { AppViewModel(FileProgressStore.get(this[APPLICATION_KEY] as Application)) }
        }
    }
}
