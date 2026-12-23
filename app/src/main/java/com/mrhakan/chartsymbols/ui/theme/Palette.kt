package com.mrhakan.chartsymbols.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.mrhakan.chartsymbols.art.Ink

/**
 * One lighting condition, as on an ECDIS: day, dusk or night. Chart inks and interface colours come
 * from the same table, so the interface always matches the chart it shows.
 */
@Immutable
class ChartColors(
    val dark: Boolean,
    /** Behind everything: a wash of shallow water. */
    val wash: Color,
    val quiet: Color,
    val rule: Color,
    val onAccent: Color,
    val right: Color,
    val wrong: Color,
    private val inks: Map<Ink, Color>
) {
    operator fun get(ink: Ink): Color = inks.getValue(ink)

    val paper get() = get(Ink.PAPER)
    val ink get() = get(Ink.BLACK)
    val accent get() = get(Ink.MAGENTA)
}

private fun table(vararg values: Long): Map<Ink, Color> {
    require(values.size == Ink.entries.size) { "Expected ${Ink.entries.size} colours, got ${values.size}" }
    return Ink.entries.zip(values.map { Color(0xFF000000 or it) }).toMap()
}

val DayColors = ChartColors(
    dark = false, wash = Color(0xFFEAF3F9), quiet = Color(0xFF52636D), rule = Color(0xFFC3D3DD), onAccent = Color.White,
    right = Color(0xFF12733A), wrong = Color(0xFFB3202C),
    inks = table(
        0x15191C, 0xA3217F, 0xDFB1D2, 0x2B7FAE,
        0xFFFFFF, 0xD6EAF7, 0xAED4EC, 0xC2CA8F, 0xF0D999, 0xD9B56C,
        0xC8202F, 0x12853F, 0xF2C417, 0x15191C,
        0x07090A, 0x5F6B66, 0x84908A, 0xFFFFFF,
        0xD9ECDF, 0x7FC0EA, 0x76B98F, 0xCCC684, 0x8A6B2F,
        0xB4529C, 0xCFA3CC,
        0xEC5A68, 0x8CC63F, 0xF4E24A
    )
)

val DuskColors = ChartColors(
    dark = true, wash = Color(0xFF10171C), quiet = Color(0xFF9FB0BA), rule = Color(0xFF36454F), onAccent = Color(0xFF2A0A20),
    right = Color(0xFF6BCB8F), wrong = Color(0xFFF08A90),
    inks = table(
        0xDDE4E7, 0xE58BCB, 0x6B3F62, 0x74B7DE,
        0x1B242A, 0x213F55, 0x2B5A7B, 0x4A5531, 0x5F512E, 0x7B6634,
        0xF0616D, 0x57C07D, 0xE9C54A, 0x05080A,
        0xE6ECEA, 0x9DABA5, 0x74827C, 0xFFFFFF,
        0x25332D, 0x1F5478, 0x2F6045, 0x55502B, 0xA98A4B,
        0xD77CC0, 0x865480,
        0xD9515E, 0x73A833, 0xD6C43A
    )
)

/** Dim enough to keep night vision on a dark bridge. */
val NightColors = ChartColors(
    dark = true, wash = Color(0xFF040607), quiet = Color(0xFF66737A), rule = Color(0xFF1D262C), onAccent = Color(0xFF150510),
    right = Color(0xFF4B8F64), wrong = Color(0xFFA85A60),
    inks = table(
        0x8E999E, 0x9C5A8A, 0x37202F, 0x457691,
        0x090D10, 0x0D1D29, 0x133044, 0x20260F, 0x2A2312, 0x382D15,
        0x93393F, 0x377A4F, 0x8F7A2E, 0x020304,
        0x8F9896, 0x5C6662, 0x434D48, 0x9AA3A0,
        0x0C1410, 0x0E2A3C, 0x163021, 0x262412, 0x5A4A28,
        0x8A4F7B, 0x4A2F47,
        0x7D3037, 0x456420, 0x7D7224
    )
)
