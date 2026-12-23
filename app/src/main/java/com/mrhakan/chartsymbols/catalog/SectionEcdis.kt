package com.mrhakan.chartsymbols.catalog

import com.mrhakan.chartsymbols.art.Anchor
import com.mrhakan.chartsymbols.art.ArtBuilder
import com.mrhakan.chartsymbols.art.Cap
import com.mrhakan.chartsymbols.art.Ink
import com.mrhakan.chartsymbols.art.Ink.*

/** Blue ellipse with a dotted edge: the ECDIS sign for an underwater hazard. */
private fun ArtBuilder.hazard(rx: Float = 34f, ry: Float = 26f, tint: Ink? = E_SHALLOW, ink: Ink = E_BLACK) =
    ellipse(50f, 50f, rx, ry, ink, tint, 2.8f, listOf(0.01f, 6f), Cap.ROUND)

/** Area limit with the triangular teeth used by S-52. */
private fun ArtBuilder.toothedArea() {
    val d = StringBuilder()
    for (x in listOf(8f, 38f, 68f)) { d.append("M$x 16h24M${x + 6} 16l6 7l6 -7"); d.append("M$x 84h24M${x + 6} 84l6 -7l6 7") }
    for (y in listOf(24f, 54f)) { d.append("M4 ${y}v22M4 ${y + 5}l7 6l-7 6"); d.append("M96 ${y}v22M96 ${y + 5}l-7 6l7 6") }
    path(d.toString(), E_MAGENTA, null, 2f)
}

internal fun sectionEcdis() = section(Section.ECDIS) {
    fun ecdis(id: String, tr: Copy, en: Copy, ground: Ink = E_DEEP, draw: ArtBuilder.() -> Unit) = sym("", "ecdis-$id", tr, en, ground, null, draw)

    ecdis(
        "isolated-danger",
        t("İzole tehlike", "Emniyet eğrinden sığ olan, emniyetli suyun içinde kalan engel, batık ya da kaya. Ne olduğunu imleçle sorgularsın.", "Magenta sekizgen içinde beyaz çarpı. ECDIS'te en önemli semboldür, rotan bundan geçmemeli."),
        t("Isolated danger", "An obstruction, wreck or rock shoaler than your safety contour, lying in otherwise safe water. Use cursor pick to see what it is.", "White cross in a magenta octagon. The most important symbol on the screen; your route must not cross it.")
    ) {
        fill("M38 21H62L79 38V62L62 79H38L21 62V38Z", E_MAGENTA); line(37f, 37f, 63f, 63f, E_WHITE, 9f); line(63f, 37f, 37f, 63f, E_WHITE, 9f)
    }
    ecdis(
        "obstruction",
        t("Derinliği verilmemiş engel", "Üzerindeki derinliği bilinmeyen sualtı engeli.", "Noktalı kenarlı boş mavi daire: rakam yok, bilgi yok."),
        t("Obstruction, depth not stated", "An underwater obstruction with no known depth.", "Empty blue circle with a dotted edge: no figure, no information.")
    ) { hazard(24f, 24f) }
    ecdis(
        "hazard-shoal",
        t("20 m ve daha sığ sualtı tehlikesi", "Üzerinde 20 metre ya da daha az su olan tehlike. Rakam en küçük derinliktir.", "Mavi dolgu: sığ. Dolgusuz ve gri olanı 20 metreden derindir."),
        t("Underwater hazard, 20 m or less", "A hazard with 20 metres of water or less over it. The figure is the least depth.", "Blue fill means shoal. The unfilled grey one is deeper than 20 metres.")
    ) { hazard(); text("5", 50f, 61f, 32f, E_BLACK) }
    ecdis(
        "hazard-deep",
        t("20 m'den derin sualtı tehlikesi", "Üzerinde 20 metreden fazla su olan tehlike.", "Dolgusuz noktalı elips ve soluk gri rakam."),
        t("Underwater hazard, deeper than 20 m", "A hazard with more than 20 metres of water over it.", "Unfilled dotted ellipse with a pale grey figure.")
    ) { hazard(tint = null, ink = E_FAINT); text("25", 50f, 61f, 30f, E_FAINT) }
    ecdis(
        "wreck-dangerous",
        t("Tehlikeli batık", "Derinliği bilinmeyen tehlikeli batık.", "Kâğıt haritadakinin aynısı, daha koyu mavi dolgu ile."),
        t("Dangerous wreck", "A dangerous wreck of unknown depth.", "Same as on paper, with a stronger blue fill.")
    ) { hazard(36f, 24f); wreckMasts(50f, 50f, 1.5f, E_BLACK) }
    ecdis(
        "rock-dangerous",
        t("Tehlikeli sualtı kayası", "Derinliği belirsiz tehlikeli sualtı kayası.", "Mavi daire içinde artı."),
        t("Dangerous underwater rock", "A dangerous underwater rock of uncertain depth.", "A plus inside a blue circle.")
    ) { hazard(27f, 27f); plus(50f, 50f, 20f, 4f, E_BLACK) }
    ecdis(
        "rock-awash",
        t("Örten-açılan ya da suyla aynı hizada kaya", "Gelgitle açığa çıkan veya alçak suda yüzeyle aynı hizada olan kaya. ECDIS ikisini tek sembolle gösterir.", "Üç çizgili yıldız. Hangisi olduğunu imleçle sorgula."),
        t("Rock which covers, or awash", "A rock that uncovers with the tide or is awash at low water. ECDIS uses one symbol for both.", "Three crossed strokes. Use cursor pick to tell which it is.")
    ) { line(24f, 50f, 76f, 50f, E_BLACK, 4f); line(36f, 28f, 64f, 72f, E_BLACK, 4f); line(64f, 28f, 36f, 72f, E_BLACK, 4f) }
    ecdis(
        "foul-area",
        t("Seyre emniyetsiz kirli alan", "Çok sayıda tehlike içeren, girilmemesi gereken alan.", "Mavi alan içine serpilmiş gri çarpılar."),
        t("Foul area, not safe for navigation", "An area with numerous dangers that must not be entered.", "Grey crosses scattered over a blue area.")
    ) {
        hazard(42f, 30f)
        for ((x, y) in listOf(34f to 34f, 58f to 32f, 22f to 50f, 46f to 50f, 70f to 48f, 36f to 67f, 60f to 67f)) { line(x - 4, y - 5, x + 4, y + 5, E_GREY, 2.6f); line(x + 4, y - 5, x - 4, y + 5, E_GREY, 2.6f) }
    }
    ecdis(
        "safety-contour",
        t("Emniyet eğrisi", "Senin ayarladığın değere göre emniyetli suyu sığ sudan ayıran eğri. Rotan onu keserse ECDIS alarm verir.", "Ekrandaki en kalın eğri. Bir tarafı mavi, diğer tarafı açık renktir. Haritada o değer yoksa bir sonraki derin eğri seçilir."),
        t("Safety contour", "The contour, set by you, that divides safe water from shoal. ECDIS alarms if your route crosses it.", "The thickest contour on the screen, blue on one side and pale on the other. If the chart lacks your value, the next deeper one is used.")
    ) {
        behind { fill("M-80 -60H200V40C140 60 110 30 74 50C48 66 20 40 -80 56Z", E_SHALLOW); path("M-80 26C0 10 40 34 84 20C120 8 150 22 200 14", E_FAINT, null, 1.8f); path("M-80 88C10 74 60 96 110 80C140 72 170 82 200 78", E_FAINT, null, 1.8f) }
        path("M-80 56C20 40 48 66 74 50C110 30 140 60 200 40", E_GREY, null, 6f)
    }
    ecdis(
        "soundings",
        t("İskandiller (siyah ve gri)", "Emniyet derinliğine eşit ya da ondan sığ iskandiller siyah, daha derin olanlar gri yazılır.", "Siyah rakam sana sığ, gri rakam sana yeter. Eşiği sen ayarlarsın."),
        t("Soundings, black and grey", "Soundings equal to or shoaler than your safety depth are black, deeper ones grey.", "Black is shoal for you, grey is enough for you. You set the threshold.")
    ) { text("9", 26f, 62f, 34f, E_BLACK); text("7", 43f, 69f, 25f, E_BLACK); text("30", 78f, 62f, 32f, E_FAINT) }
    ecdis(
        "low-accuracy",
        t("Doğruluğu düşük iskandil", "Mevkii ya da derinliği güvenilir olmayan iskandil.", "Rakamın çevresinde sürekli gri daire. Noktalı olsaydı tehlike olurdu."),
        t("Sounding of low accuracy", "A sounding with an unreliable position or depth.", "A solid grey circle around the figure. A dotted edge would mean a hazard.")
    ) { circle(50f, 50f, 29f, E_FAINT, null, 3.4f); text("12", 50f, 61f, 30f, E_BLACK) }
    ecdis(
        "entry-restricted",
        t("Giriş yasak ya da kısıtlı alan", "Girişin yasak, kısıtlı ya da sakıncalı olduğu alan. Ayrıntı imleç sorgusunda.", "Daire içinde yatay çizgi ve üçgen dişli sınır."),
        t("Entry prohibited or restricted", "An area where entry is prohibited, restricted or to be avoided. Details by cursor pick.", "A horizontal bar in a circle, with a limit of triangular teeth.")
    ) { toothedArea(); circle(50f, 50f, 20f, E_MAGENTA_FAINT, null, 4f); line(39f, 50f, 61f, 50f, E_MAGENTA_FAINT, 6f) }
    ecdis(
        "caution-area",
        t("Dikkat alanı", "Özel bir uyarı notu olan alan. Rüzgâr çiftliği, atış sahası gibi pek çok şey bu sembolle gösterilir.", "Daire içinde ünlem. Nedenini mutlaka imleçle oku."),
        t("Caution area", "An area with a specific caution. Many things, such as wind farms or firing areas, share this symbol.", "An exclamation mark in a circle. Always pick it to read why.")
    ) { toothedArea(); circle(50f, 50f, 20f, E_MAGENTA_FAINT, null, 4f); line(50f, 38f, 50f, 53f, E_MAGENTA_FAINT, 4.5f); line(45f, 60f, 55f, 60f, E_MAGENTA_FAINT, 4.5f) }
    ecdis(
        "precautionary",
        t("İhtiyatlı seyir alanı", "Trafiğin kesiştiği, özel dikkat isteyen alan.", "Üçgen içinde ünlem: kâğıttaki gibi. Daire içindeki ünlem genel dikkat alanıdır."),
        t("Precautionary area", "An area where traffic meets and special caution is needed.", "Exclamation mark in a triangle, as on paper. In a circle it is a general caution area.")
    ) { path("M50 18L76 80H24Z", E_MAGENTA, null, 3.4f); line(50f, 38f, 50f, 62f, E_MAGENTA, 3.4f); dot(50f, 71f, 2.8f, E_MAGENTA) }
    ecdis(
        "anchorage",
        t("Demirleme alanı", "Demirleme alanı. Türünü (tanker, karantina, 24 saat) imleçle öğrenirsin, ekranda ayrı yazmaz.", "Dişli sınır ve ortada soluk, içi boş çapa."),
        t("Anchorage area", "An anchorage. Its type, such as tanker or quarantine, is found by cursor pick only.", "Toothed limit with a pale hollow anchor in the middle.")
    ) {
        toothedArea()
        path("M47 28H53V38H63V44H53V64C60 63 65 61 72 56C66 70 56 74 50 76C44 74 34 70 28 56C35 61 40 63 47 64V44H37V38H47Z", E_MAGENTA_FAINT, null, 2.6f)
    }
    ecdis(
        "cable",
        t("Sualtı kablosu", "Dipteki kablo. Kullanım dışı olup olmadığı imleç sorgusunda yazar.", "Kesik çizgiler arasında tek tek kırık çizgiler. Kâğıttaki sık zikzaktan farklıdır."),
        t("Submarine cable", "A cable on the bottom. Whether it is disused is found by cursor pick.", "Single kinked strokes between dashes, unlike the tight zigzag on paper.")
    ) { path("M-6 50H8M16 48L28 54L38 46M50 30L44 48L56 52L50 70M62 54L72 46L84 52M92 50H106", E_MAGENTA, null, 3.2f) }
    ecdis(
        "pipeline",
        t("Boru hattı", "Petrol, gaz ya da su borusu.", "Çizgi üstünde içi boş daireler. Kâğıtta küçük dolu noktalardır."),
        t("Pipeline", "A pipe for oil, gas or water.", "Open circles on the line. On paper they are small solid dots.")
    ) { for (x in listOf(-22f, 24f, 70f, 116f)) { circle(x, 50f, 5.5f, E_MAGENTA, null, 3.2f); line(x + 5.5f, 50f, x + 32f, 50f, E_MAGENTA, 3.2f) } }
    ecdis(
        "traffic-arrow",
        t("Trafik şeridi yönü", "Trafik ayırım düzeninde şeridin akış yönü.", "Dolu, geniş magenta ok. Kâğıttaki ok içi boş ve incedir."),
        t("Traffic lane direction", "The direction of flow in a lane of a traffic separation scheme.", "A broad filled magenta arrow. On paper it is thin and hollow.")
    ) { path("M14 38H58V24L88 50L58 76V62H14Z", E_MAGENTA, E_MAGENTA_FAINT, 3.2f) }
    ecdis(
        "simplified-port",
        t("Basitleştirilmiş kırmızı silindir şamandıra", "Basitleştirilmiş sembol setinde silindir şamandıra. Bölge A'da iskele tarafıdır.", "Yatık dörtgen. Renk doğrudan gösterilir, harf gerekmez."),
        t("Simplified red can buoy", "A can buoy in the simplified symbol set. Port hand in Region A.", "A slanted box. The colour is shown directly, no letter needed.")
    ) { path("M34 26H78L66 74H22Z", E_BLACK, E_RED, 4f) }
    ecdis(
        "simplified-starboard",
        t("Basitleştirilmiş yeşil konik şamandıra", "Basitleştirilmiş sembol setinde konik şamandıra. Bölge A'da sancak tarafıdır.", "Dik üçgen: sivri uç yukarıda, yeşil."),
        t("Simplified green conical buoy", "A conical buoy in the simplified symbol set. Starboard hand in Region A.", "A right-angled triangle, point up, green.")
    ) { path("M74 22V76H22Z", E_BLACK, E_GREEN, 4f) }
    ecdis(
        "simplified-cardinal",
        t("Basitleştirilmiş kuzey kardinal", "Kardinal işaretler basit sette yalnızca üst işaretleriyle çizilir. Bu örnekte iki üçgen de yukarı bakar.", "Sarı dolgulu iki üçgen. Kuralı kâğıttakiyle aynı: yukarı kuzey, aşağı güney."),
        t("Simplified north cardinal", "In the simplified set cardinal marks are drawn as their topmarks only. Here both triangles point up.", "Two yellow triangles. Same rule as on paper: up is north, down is south.")
    ) { path("M66 18V44H42Z", E_BLACK, E_YELLOW, 4.4f); path("M52 54V80H28Z", E_BLACK, E_YELLOW, 4.4f) }
    ecdis(
        "simplified-isolated-danger",
        t("Basitleştirilmiş izole tehlike şamandırası", "İzole tehlike işaretinin basitleştirilmiş hâli.", "Çapraz duran iki kırmızı daire: üst işaretteki iki küre."),
        t("Simplified isolated danger buoy", "The isolated danger mark in the simplified set.", "Two red discs set diagonally: the two balls of the topmark.")
    ) { circle(63f, 34f, 13f, E_BLACK, E_RED, 4f); circle(37f, 66f, 13f, E_BLACK, E_RED, 4f) }
    ecdis(
        "simplified-safe-water",
        t("Basitleştirilmiş emniyetli su şamandırası", "Emniyetli su işaretinin basitleştirilmiş hâli.", "Tek büyük kırmızı daire. Sarı olsaydı özel işaret olurdu."),
        t("Simplified safe water buoy", "The safe water mark in the simplified set.", "One large red disc. In yellow it would be a special mark.")
    ) { circle(50f, 50f, 24f, E_BLACK, E_RED, 4f); dot(50f, 50f, 3f, E_BLACK) }
    ecdis(
        "simplified-special",
        t("Basitleştirilmiş özel işaret", "Özel işaretin ya da küresel şamandıranın basitleştirilmiş hâli.", "Tek büyük sarı daire. Neyi işaretlediği imleç sorgusunda."),
        t("Simplified special mark", "A special mark or spherical buoy in the simplified set.", "One large yellow disc. Pick it to see its purpose.")
    ) { circle(50f, 50f, 24f, E_BLACK, E_YELLOW, 4f); dot(50f, 50f, 3f, E_BLACK) }
    ecdis(
        "racon",
        t("Radar vericisi (racon)", "Radar vericisi taşıyan işaret.", "Kesik magenta daire. Sürekli daire telsiz istasyonudur."),
        t("Radar transponder beacon", "A mark carrying a racon.", "A dashed magenta circle. A solid one is a radio station.")
    ) { circle(50f, 50f, 27f, E_MAGENTA, null, 5f, listOf(17f, 7.5f)) }
    ecdis(
        "radar-conspicuous",
        t("Radarda belirgin nesne", "Radarda güçlü eko veren nesneye eklenen işaret.", "Güneşe benzeyen, ışınlı magenta daire."),
        t("Radar-conspicuous object", "Added to an object that gives a strong radar echo.", "A magenta circle with rays, like a sun.")
    ) { circle(50f, 50f, 11f, E_MAGENTA, null, 3.4f); for (i in 0 until 8) at(50f, 50f, 1f, i * 45f) { line(12f, 0f, 27f, 0f, E_MAGENTA, 3.4f) } }
    ecdis(
        "missing-attribute",
        t("Tanımı eksik nesne", "Elektronik haritadaki nesnenin zorunlu bilgisi eksik; ECDIS onu nasıl çizeceğini bilmiyor.", "Magenta soru işareti. İmleçle sorgula, kâğıt harita ya da yayınla karşılaştır."),
        t("Object not sufficiently described", "The object lacks a mandatory attribute, so ECDIS does not know how to draw it.", "A magenta question mark. Pick it and compare with another source.")
    ) { path("M34 34C34 18 66 18 66 35C66 48 50 46 50 62", E_MAGENTA, null, 5f); rect(47f, 70f, 6f, 7f, null, E_MAGENTA) }
}
