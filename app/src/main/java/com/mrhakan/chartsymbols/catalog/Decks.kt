package com.mrhakan.chartsymbols.catalog

/**
 * The four memorisation lists of the study sheet `Ezberlenecek.pdf`, in sheet order.
 * A symbol that appears on two lists is one card, so it is learned once.
 */
enum class Deck(val tr: String, val en: String, val ids: List<String>) {
    SEABED(
        "Deniz tabanı kısaltmaları", "Seabed abbreviations",
        listOf("sand", "clay", "mud", "silt", "stones", "gravel", "pebbles", "cobbles", "rock-bottom", "coral-bottom", "shells", "sand-over-mud", "weed", "mussels")
    ),
    MEANINGS(
        "Sembol ve anlamları", "Symbols and meanings",
        listOf(
            "rock-dangerous-unknown", "rock-dangerous-known", "rock-underwater", "island", "depth-contours", "coral-reef", "anchorage-area",
            "anchoring-prohibited", "wreck-hull", "wreck-masts", "wreck-not-dangerous", "wreck-dry", "wreck-safe-clearance", "entry-prohibited",
            "submarine-cable", "pipeline", "fishing-prohibited", "mooring-buoy", "disused-pipeline", "danger-line", "obstruction-unknown",
            "swept-depth", "lighted-platform", "light-vessel", "minaret", "buoyage-direction", "rock-known-depth", "pilot-boarding"
        )
    ),
    DANGERS(
        "Admiralty: tehlikeler", "Admiralty: dangers",
        listOf(
            "rock-not-cover", "rock-covers", "rock-awash", "rock-dangerous-unknown", "rock-not-dangerous", "wreck-swept", "wreck-sounded",
            "wreck-safe-clearance", "foul-ground", "obstruction-known", "obstruction-swept", "overfalls", "eddies", "platform-safety-zone",
            "breakers", "marine-farm"
        )
    ),
    LIMITS(
        "Admiralty: sınırlar", "Admiralty: limits",
        listOf("leading-line", "traffic-separation", "power-cable", "fishery-limit", "anchorage-area", "anchoring-prohibited", "fishing-prohibited")
    );

    fun title(lang: Lang) = if (lang == Lang.TR) tr else en
}
