package com.mrhakan.chartsymbols.study

import com.mrhakan.chartsymbols.catalog.Section
import com.mrhakan.chartsymbols.catalog.Symbol
import com.mrhakan.chartsymbols.catalog.SymbolCatalog
import kotlin.random.Random

enum class Ask {
    /** Show the symbol, choose the name. */
    NAME,

    /** Show the name, choose the symbol. */
    SYMBOL
}

data class Question(val ask: Ask, val answer: Symbol, val options: List<Symbol>)

object Quiz {
    const val LENGTH = 10
    const val OPTIONS = 4

    fun build(pool: List<Symbol>, count: Int = LENGTH, random: Random = Random.Default, onlyNames: Boolean = false): List<Question> =
        pool.shuffled(random).take(count).mapIndexed { i, symbol ->
            question(symbol, pool, if (!onlyNames && i % 2 == 1) Ask.SYMBOL else Ask.NAME, random)
        }

    /**
     * Wrong options come from the closest relatives first: hand-picked look-alikes, then the same
     * INT 1 section, then the rest. Paper and ECDIS symbols are never mixed, because the same
     * object can appear in both and two options would be right.
     */
    fun question(answer: Symbol, pool: List<Symbol>, ask: Ask, random: Random = Random.Default): Question {
        val ecdis = answer.section == Section.ECDIS
        val related = LookAlikes.of(answer).shuffled(random)
        val tiers = listOf(
            related,
            SymbolCatalog.bySection.getValue(answer.section).shuffled(random),
            pool.shuffled(random),
            SymbolCatalog.all.shuffled(random)
        )
        val picked = LinkedHashSet<Symbol>()
        for (tier in tiers) for (s in tier) {
            if (picked.size == OPTIONS - 1) break
            if (s.id != answer.id && (s.section == Section.ECDIS) == ecdis) picked += s
        }
        return Question(ask, answer, (picked + answer).shuffled(random))
    }
}

/** Symbols that are easily confused with each other. */
object LookAlikes {
    private val groups: List<List<String>> = listOf(
        listOf("rock-underwater", "rock-dangerous-unknown", "rock-awash", "rock-covers"),
        listOf("rock-known-depth", "rock-dangerous-known", "rock-not-dangerous", "wreck-sounded"),
        listOf("wreck-dangerous", "wreck-not-dangerous", "wreck-masts", "wreck-hull"),
        listOf("wreck-sounded", "wreck-swept", "wreck-safe-clearance", "obstruction-known"),
        listOf("obstruction-unknown", "obstruction-known", "obstruction-swept", "production-well"),
        listOf("wreck-dry", "wreck-covers", "wreck-submerged-known"),
        listOf("swept-depth", "no-bottom", "drying-height", "sounding", "swept-area"),
        listOf("submarine-cable", "power-cable", "disused-cable", "pipeline", "disused-pipeline", "cable-area", "sandwaves"),
        listOf("cardinal-north", "cardinal-east", "cardinal-south", "cardinal-west"),
        listOf("isolated-danger", "safe-water", "special-mark", "new-danger"),
        listOf("lateral-port-a", "lateral-starboard-a", "lateral-port-b", "lateral-starboard-b"),
        listOf("buoy-spar", "beacon", "stake", "buoy-pillar"),
        listOf("buoy-barrel", "mooring-buoy", "buoy-spherical", "superbuoy", "single-buoy-mooring"),
        listOf("tower", "water-tower", "chimney", "monument", "radio-tower", "beacon-tower"),
        listOf("radio-mast", "radio-tower", "flagstaff", "flare-stack"),
        listOf("windmill", "wind-turbine", "offshore-turbine", "wind-farm"),
        listOf("minaret", "church", "windmill"),
        listOf("flood-stream", "ebb-stream", "current", "ocean-current"),
        listOf("overfalls", "eddies", "breakers", "kelp"),
        listOf("tidal-diamond", "tidal-levels", "berth-number"),
        listOf("coast-surveyed", "coast-unsurveyed", "sandy-shore", "stony-shore", "cliffs"),
        listOf("anchorage-area", "anchoring-prohibited", "reported-anchorage", "anchor-berth"),
        listOf("deep-water-anchorage", "tanker-anchorage", "24h-anchorage", "dangerous-cargo-anchorage", "quarantine-anchorage"),
        listOf("fishing-prohibited", "fishery-limit", "fish-haven", "marine-farm", "fishing-harbour"),
        listOf("maritime-limit", "restricted-area", "entry-prohibited", "area-to-be-avoided"),
        listOf("territorial-sea", "contiguous-zone", "maritime-boundary", "eez", "customs-limit"),
        listOf("leading-line", "clearing-line", "recommended-track-fixed", "recommended-track", "leading-lights"),
        listOf("traffic-direction", "recommended-direction", "traffic-separation", "roundabout"),
        listOf("max-draught-track", "fairway", "dredged-channel", "deep-water-route"),
        listOf("light", "lighted-platform", "sector-light", "single-point-mooring", "light-vessel", "storage-tanker"),
        listOf("light-fixed", "light-occulting", "light-isophase", "light-flashing", "light-long-flashing"),
        listOf("light-quick", "light-very-quick", "light-group-flashing", "light-morse"),
        listOf("racon", "ais-transmitter", "virtual-ais", "coast-radar", "dgps-station"),
        listOf("radar-reflector", "radar-conspicuous", "fog-signal"),
        listOf("pilot-boarding", "pilot-helicopter", "rescue-station"),
        listOf("coast-guard", "signal-station", "flagstaff", "rescue-station"),
        listOf("quay", "pier", "breakwater", "dry-dock", "floating-dock"),
        listOf("fixed-bridge", "opening-bridge", "overhead-power-cable"),
        listOf("existence-doubtful", "sounding-doubtful", "reported", "unsurveyed"),
        listOf("sand", "stones", "shells", "silt", "sand-over-mud"),
        listOf("clay", "cobbles", "coral-bottom"),
        listOf("mud", "mussels", "weed"),
        listOf("gravel", "pebbles", "cobbles", "boulders", "rock-bottom"),
        listOf("ecdis-hazard-shoal", "ecdis-hazard-deep", "ecdis-obstruction", "ecdis-low-accuracy"),
        listOf("ecdis-wreck-dangerous", "ecdis-rock-dangerous", "ecdis-rock-awash", "ecdis-isolated-danger"),
        listOf("ecdis-entry-restricted", "ecdis-caution-area", "ecdis-precautionary", "ecdis-anchorage"),
        listOf("ecdis-simplified-port", "ecdis-simplified-starboard", "ecdis-simplified-cardinal"),
        listOf("ecdis-simplified-isolated-danger", "ecdis-simplified-safe-water", "ecdis-simplified-special"),
        listOf("ecdis-racon", "ecdis-radar-conspicuous", "ecdis-low-accuracy")
    )

    private val related: Map<String, Set<String>> = buildMap<String, MutableSet<String>> {
        for (g in groups) for (id in g) getOrPut(id) { linkedSetOf() } += g - id
    }

    internal val allIds: Set<String> get() = related.keys

    fun of(symbol: Symbol): List<Symbol> = related[symbol.id].orEmpty().map { SymbolCatalog.get(it) }
}
