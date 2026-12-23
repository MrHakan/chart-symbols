package com.mrhakan.chartsymbols.catalog

import com.mrhakan.chartsymbols.art.Art

enum class Lang { TR, EN }

/** The three texts of a card in one language. */
data class Copy(
    val name: String,
    /** What it is and what it means for the ship. */
    val meaning: String,
    /** How to recognise it or keep it apart from its look-alikes. */
    val tip: String
)

/** INT 1 sections, with the section letters used by IHO INT 1, NP 5011 and U.S. Chart No. 1. */
enum class Section(val letter: String, val tr: String, val en: String) {
    B("B", "Yönler ve pusula", "Directions, compass"),
    C("C", "Kıyı ve doğal şekiller", "Coast and natural features"),
    D("D", "Köprü ve havai hatlar", "Bridges and overhead lines"),
    E("E", "Kara işaretleri", "Landmarks"),
    F("F", "Limanlar", "Ports"),
    H("H", "Gelgit ve akıntılar", "Tides and currents"),
    I("I", "Derinlikler", "Depths"),
    J("J", "Deniz tabanı", "Nature of the seabed"),
    K("K", "Kaya, batık, engel", "Rocks, wrecks, obstructions"),
    L("L", "Açık deniz tesisleri", "Offshore installations"),
    M("M", "Rotalar ve trafik", "Tracks and routes"),
    N("N", "Alanlar ve sınırlar", "Areas and limits"),
    P("P", "Fenerler", "Lights"),
    Q("Q", "Şamandıra ve bikonlar", "Buoys and beacons"),
    R("R", "Sis işaretleri", "Fog signals"),
    S("S", "Radar, telsiz, AIS", "Radar, radio, AIS"),
    T("T", "Hizmetler", "Services"),

    /** Screen presentation (IHO S-52), kept apart from the paper symbols. */
    ECDIS("E/S-52", "ECDIS ekranı", "ECDIS display");

    fun title(lang: Lang) = if (lang == Lang.TR) tr else en
}

enum class Lamp { WHITE, RED, GREEN, YELLOW }

/** When a light is on within one period, in seconds. Drives the blinking lamp on light and buoy cards. */
data class Rhythm(
    /** Light character as printed on the chart, for example "Q(3)10s". */
    val label: String,
    val period: Float,
    val lit: List<ClosedFloatingPointRange<Float>>,
    val lamp: Lamp = Lamp.WHITE
) {
    fun isLit(seconds: Float): Boolean {
        val t = seconds % period
        return lit.any { t >= it.start && t < it.endInclusive }
    }
}

data class Symbol(
    val id: String,
    /** Number in INT 1, for example "K28". Empty for national symbols without one. */
    val ref: String,
    val section: Section,
    val tr: Copy,
    val en: Copy,
    val art: Art,
    val rhythm: Rhythm? = null
) {
    fun copy(lang: Lang) = if (lang == Lang.TR) tr else en
    fun name(lang: Lang) = copy(lang).name

    /** INT 1 lettering rule: water features and anything afloat are written in sloping type, fixed things upright. */
    val sloping: Boolean
        get() = when (section) {
            Section.H, Section.I, Section.J, Section.K -> true
            Section.Q -> !(id == "beacon" || id == "stake" || id == "cairn" || id == "beacon-tower" || id == "buoyage-direction")
            else -> id == "storage-tanker" || id == "single-buoy-mooring"
        }
}
