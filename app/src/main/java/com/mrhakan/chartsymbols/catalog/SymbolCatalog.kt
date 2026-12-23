package com.mrhakan.chartsymbols.catalog

/** All symbols: INT 1 order for the paper chart, followed by the ECDIS display symbols. */
object SymbolCatalog {
    val all: List<Symbol> = listOf(
        sectionB(), sectionC(), sectionD(), sectionE(), sectionF(), sectionH(), sectionI(), sectionJ(), sectionK(),
        sectionL(), sectionM(), sectionN(), sectionP(), sectionQ(), sectionR(), sectionS(), sectionT(), sectionEcdis()
    ).flatten()

    private val byId = all.associateBy { it.id }
    val bySection: Map<Section, List<Symbol>> = all.groupBy { it.section }

    /** Everything on the study sheet, each card once, in sheet order. */
    val studySheet: List<Symbol> = Deck.entries.flatMap { it.ids }.distinct().map { get(it) }

    fun find(id: String): Symbol? = byId[id]
    fun get(id: String): Symbol = requireNotNull(byId[id]) { "Unknown symbol $id" }
    fun deck(deck: Deck): List<Symbol> = deck.ids.map { get(it) }
    fun decksOf(symbol: Symbol): List<Deck> = Deck.entries.filter { symbol.id in it.ids }

    private class Entry(val symbol: Symbol, val names: String, val codes: List<String>, val body: String)

    private val index = all.map { s ->
        Entry(
            s,
            names = fold("${s.tr.name} | ${s.en.name}"),
            codes = (listOf(s.ref) + s.art.lettering + listOfNotNull(s.rhythm?.label)).filter { it.isNotBlank() }.map { fold(it) },
            body = fold("${s.tr.meaning} ${s.tr.tip} ${s.en.meaning} ${s.en.tip}")
        )
    }

    /**
     * Finds symbols by name in either language, INT number ("K28") or the lettering on the chart ("Obstn").
     * Best matches first: exact code, then name, then code prefix, then explanation.
     */
    fun search(query: String): List<Symbol> {
        val q = fold(query)
        if (q.isEmpty()) return all
        return index.mapNotNull { e ->
            val rank = when {
                e.codes.any { it == q } -> 0
                e.names.startsWith(q) || e.names.contains("| $q") -> 1
                e.names.contains(q) -> 2
                e.codes.any { it.startsWith(q) } -> 3
                q.length >= 3 && e.body.contains(q) -> 4
                else -> return@mapNotNull null
            }
            rank to e.symbol
        }.sortedBy { it.first }.map { it.second }
    }

    /** Lower case without Turkish or other diacritics, so "samandira" finds "şamandıra". */
    internal fun fold(s: String): String {
        val out = StringBuilder(s.length)
        for (c in s.trim()) out.append(
            when (c) {
                'İ', 'I', 'ı', 'î' -> 'i'; 'Ş', 'ş' -> 's'; 'Ğ', 'ğ' -> 'g'; 'Ü', 'ü', 'û' -> 'u'; 'Ö', 'ö' -> 'o'; 'Ç', 'ç' -> 'c'; 'â', 'Â' -> 'a'
                else -> c.lowercaseChar()
            }
        )
        return out.toString()
    }
}
