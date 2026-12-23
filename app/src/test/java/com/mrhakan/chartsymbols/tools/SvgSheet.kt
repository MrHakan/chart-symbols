package com.mrhakan.chartsymbols.tools

import com.mrhakan.chartsymbols.art.Anchor
import com.mrhakan.chartsymbols.art.Art
import com.mrhakan.chartsymbols.art.Cap
import com.mrhakan.chartsymbols.art.Ink
import com.mrhakan.chartsymbols.art.Op
import com.mrhakan.chartsymbols.art.PathOp
import com.mrhakan.chartsymbols.art.TextOp
import com.mrhakan.chartsymbols.catalog.Lang
import com.mrhakan.chartsymbols.catalog.SymbolCatalog
import com.mrhakan.chartsymbols.chart.PracticeChart
import org.junit.Test
import java.io.File

/** Writes every symbol to build/symbols.html, a contact sheet for checking the drawings by eye. */
class SvgSheet {
    private val css = mapOf(
        Ink.BLACK to "#15191c", Ink.MAGENTA to "#a3217f", Ink.MAGENTA_TINT to "#dfb1d2", Ink.CONTOUR to "#2b7fae",
        Ink.PAPER to "#ffffff", Ink.SHALLOW to "#d6eaf7", Ink.SHOAL to "#aed4ec", Ink.FORESHORE to "#c2ca8f", Ink.LAND to "#f0d999", Ink.BUILT to "#d9b56c",
        Ink.RED to "#c8202f", Ink.GREEN to "#12853f", Ink.YELLOW to "#f2c417", Ink.DARK to "#15191c",
        Ink.E_BLACK to "#07090a", Ink.E_GREY to "#5f6b66", Ink.E_FAINT to "#8b9791", Ink.E_WHITE to "#ffffff", Ink.E_DEEP to "#d9ecdf", Ink.E_SHALLOW to "#7fc0ea",
        Ink.E_DRIES to "#76b98f", Ink.E_LAND to "#ccc684", Ink.E_LAND_LINE to "#8a6b2f", Ink.E_MAGENTA to "#b4529c", Ink.E_MAGENTA_FAINT to "#d4aed2",
        Ink.E_RED to "#ec5a68", Ink.E_GREEN to "#8cc63f", Ink.E_YELLOW to "#f4e24a"
    )

    private fun esc(s: String) = s.replace("&", "&amp;").replace("<", "&lt;")

    private fun svg(op: Op): String {
        val m = op.xf
        val t = if (m.isIdentity) "" else " transform=\"matrix(${m.a} ${m.b} ${m.c} ${m.d} ${m.e} ${m.f})\""
        return when (op) {
            is PathOp -> "<path d=\"${op.d}\" fill=\"${op.fill?.let(css::getValue) ?: "none"}\" stroke=\"${op.stroke?.let(css::getValue) ?: "none"}\" stroke-width=\"${op.width}\" " +
                "stroke-linejoin=\"round\" stroke-linecap=\"${if (op.cap == Cap.ROUND) "round" else "butt"}\" stroke-dasharray=\"${op.dash.joinToString(" ")}\"$t/>"
            is TextOp -> "<text x=\"${op.x}\" y=\"${op.y}\" font-size=\"${op.size}\" fill=\"${css[op.ink]}\" font-style=\"${if (op.italic) "italic" else "normal"}\" " +
                "font-weight=\"${if (op.bold) 700 else 500}\" text-anchor=\"${when (op.anchor) { Anchor.START -> "start"; Anchor.MIDDLE -> "middle"; Anchor.END -> "end" }}\"$t>${esc(op.text)}</text>"
        }
    }

    fun svg(art: Art) = "<svg viewBox=\"-15 -5 130 110\" style=\"background:${css[art.ground]}\">" + (art.backdrop + art.ops).joinToString("") { svg(it) } + "</svg>"

    @Test
    fun practiceChart() {
        val a = PracticeChart.art
        val hits = PracticeChart.targets.flatMap { t -> t.points.map { (x, y) -> "<circle cx=\"$x\" cy=\"$y\" r=\"${t.radius}\" fill=\"none\" stroke=\"orange\" stroke-dasharray=\"3 3\"/>" } }.joinToString("")
        File("build").mkdirs()
        File("build/practice.html").writeText(
            "<meta charset=utf8><style>body{margin:0;font-family:Archivo,Arial}</style><svg width=1000 height=1500 viewBox=\"0 0 1000 1500\">" + a.ops.joinToString("") { svg(it) } + "<g id=hits>$hits</g></svg>"
        )
    }

    @Test
    fun write() {
        val out = File("build/symbols.html")
        File("build").mkdirs()
        out.writeText(buildString {
            append("<meta charset=utf8><style>body{font:11px Archivo,Arial;margin:8px;display:grid;grid-template-columns:repeat(8,1fr);gap:8px}svg{width:100%;border:1px solid #bbb;font-family:Archivo,Arial}div{line-height:1.2}</style>")
            for (s in SymbolCatalog.all) append("<div id=\"${s.section.name}\">${svg(s.art)}<b>${s.ref}</b> ${esc(s.name(Lang.TR))}</div>")
        })
    }
}
