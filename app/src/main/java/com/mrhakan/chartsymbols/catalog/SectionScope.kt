package com.mrhakan.chartsymbols.catalog

import com.mrhakan.chartsymbols.art.ArtBuilder
import com.mrhakan.chartsymbols.art.Ink
import com.mrhakan.chartsymbols.art.art

/** Collects the symbols of one INT 1 section. */
internal class SectionScope(private val section: Section) {
    val symbols = mutableListOf<Symbol>()

    fun sym(
        ref: String,
        id: String,
        tr: Copy,
        en: Copy,
        ground: Ink = Ink.PAPER,
        rhythm: Rhythm? = null,
        draw: ArtBuilder.() -> Unit
    ) {
        symbols += Symbol(id, ref, section, tr, en, art(ground, draw), rhythm)
    }
}

internal fun section(section: Section, block: SectionScope.() -> Unit): List<Symbol> =
    SectionScope(section).apply(block).symbols

/** name, meaning, tip */
internal fun t(name: String, meaning: String, tip: String) = Copy(name, meaning, tip)
