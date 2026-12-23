package com.mrhakan.chartsymbols.catalog

import com.mrhakan.chartsymbols.art.Anchor
import com.mrhakan.chartsymbols.art.ArtBuilder
import com.mrhakan.chartsymbols.art.ArtBuilder.Limit.DASH
import com.mrhakan.chartsymbols.art.Cap
import com.mrhakan.chartsymbols.art.Ink.*

/** Depth in a danger ring followed by a label such as Wk or Obstn. */
private fun ArtBuilder.ringedDepth(whole: String, dec: String, label: String, swept: Boolean = false, safe: Boolean = false) {
    dangerRing(30f, 50f, 19f)
    sounding(whole, dec, 30f, 57f, 21f)
    if (swept) sweptBar(30f, 80f, 17f)
    if (safe) line(14f, 25f, 46f, 25f, BLACK, 2.4f)
    water(label, 54f, 57f, 20f, anchor = Anchor.START)
}

private const val HULL = "M-34 3C-22 -8 4 -10 32 -7C18 4 -4 12 -28 12Z"

internal fun sectionK() = section(Section.K) {
    sym(
        "K1", "danger-line",
        t("Tehlike hattı", "Kendi başına yeterince göze çarpmayacak bir tehlikeye dikkat çeker ya da içinde birçok tehlike olan, geçilmesi emniyetsiz bir alanı çevreler.", "Noktalı hat “içeride bir şey var” der. Neyin olduğunu içindeki sembolden oku."),
        t("Danger line", "Draws attention to a danger that would not stand out clearly enough on its own, or encloses an area with many dangers that is unsafe to enter.", "A dotted line says “something is in here”. The symbol inside tells you what.")
    ) {
        path("M10 30C24 20 34 34 48 26C66 18 84 30 78 48C74 62 58 58 50 70C40 82 18 82 12 66C6 54 0 40 10 30Z", BLACK, SHALLOW, 2.1f, listOf(0.01f, 4.3f), Cap.ROUND)
        dangerRing(88f, 76f, 6f)
    }
    sym(
        "K2", "swept-depth",
        t("Taranmış derinlik", "Tel taraması ya da dalgıç kontrolüyle doğrulanmış derinlik. Gösterilen değere kadar temiz olduğu kabul edilir.", "Rakamın altındaki köşeli çizgi tarama telidir: tel bu derinlikten geçti, takılmadı."),
        t("Swept depth", "Depth confirmed by wire drag or by a diver. The water is considered clear down to the figure shown.", "The bracket under the figure is the sweep wire: it passed at this depth without catching.")
    ) {
        sounding("7", "5", 50f, 56f, 34f)
        sweptBar(50f, 78f, 25f, w = 3f)
    }
    sym(
        "K10", "rock-not-cover",
        t("Örtmeyen kaya", "Yüksek suda bile su üstünde kalan kaya ya da kayalık adacık. Rakam, yükseklik datumundan (çoğunlukla MHWS) itibaren yüksekliktir.", "Parantez içindeki rakam su üstü yüksekliktir. Derinlik sanma; derinlikler parantezsiz ve eğik yazılır."),
        t("Rock which does not cover", "A rock or islet that stays above water even at high water. The figure is its height above the height datum, usually MHWS.", "A figure in brackets beside it is a height, not a depth."),
        SHALLOW
    ) {
        path("M22 34C32 24 46 28 50 38C56 48 50 62 42 72C32 78 20 70 18 58C15 48 16 40 22 34Z", BLACK, FORESHORE, 2f)
        path("M27 40C34 33 42 36 44 43C47 52 42 58 37 65C31 68 25 63 24 55C22 48 23 44 27 40Z", BLACK, LAND, 1.8f)
        text("(3.1)", 58f, 57f, 18f, anchor = Anchor.START)
    }
    sym(
        "K11", "rock-covers",
        t("Örten ve açığa çıkan kaya", "Yüksek suda kaybolan, alçak suda ortaya çıkan kaya. Altı çizili rakam, harita datumunun ne kadar üstünde kuruduğunu verir.", "Altı kollu yıldız ve altı çizili rakam birlikte okunur: çizgi “kurur” demektir."),
        t("Rock which covers and uncovers", "A rock that disappears at high water and shows at low water. The underlined figure is how far it dries above chart datum.", "Six-armed asterisk plus an underlined figure: the underline means “dries”."),
        SHALLOW
    ) {
        asterisk(28f, 50f, 13f, 3f)
        text("(", 50f, 57f, 21f, italic = true); sounding("1", "6", 66f, 57f, 21f, underline = true); text(")", 83f, 57f, 21f, italic = true)
    }
    sym(
        "K12", "rock-awash",
        t("Harita datumunda suyla aynı hizada kaya", "Su harita datumuna indiğinde tepesi tam yüzeyde kalan kaya. Çoğu zaman görünmez, üstünde dalga da kırılmayabilir.", "Artının dört köşesindeki noktalar su yüzeyidir. Noktasız artı ise derinliği bilinmeyen sualtı kayasıdır."),
        t("Rock awash at chart datum", "A rock whose top is exactly at the surface when the water falls to chart datum. It is usually invisible.", "The four dots in the corners of the cross are the water surface. A cross without dots is an underwater rock of unknown depth.")
    ) {
        dangerRing(50f, 50f, 30f)
        plus(50f, 50f, 15f, 3.2f)
        for (x in listOf(41f, 59f)) for (y in listOf(41f, 59f)) dot(x, y, 2.4f)
    }
    sym(
        "K13", "rock-dangerous-unknown",
        t("Derinliği bilinmeyen tehlikeli sualtı kayası", "Derinliği ölçülmemiş, yüzey seyrine tehlikeli kabul edilen sualtı kayası. Noktalı halka onu öne çıkarır.", "Halka var, rakam yok: derinliği bilmiyoruz. En kötüsünü varsay ve uzağından geç."),
        t("Dangerous underwater rock, depth unknown", "An underwater rock whose depth has not been measured and which is treated as dangerous to surface navigation. The dotted ring makes it stand out.", "Ring but no figure: nobody knows the depth. Assume the worst and stay clear.")
    ) {
        dangerRing(50f, 50f, 30f)
        plus(50f, 50f, 16f, 3.2f)
    }
    sym(
        "K13", "rock-underwater",
        t("Sualtı kayası (halkasız)", "Derinliği bilinmeyen, yüzey seyrine tehlikeli sualtı kayası. Zaten sığ su tonunun içinde olduğu için ayrıca halka çizilmemiştir.", "Halkanın olmaması “tehlikesiz” demek değildir. Zemin mavi tondaysa sığlığın içindesin."),
        t("Underwater rock (no ring)", "An underwater rock of unknown depth, dangerous to surface navigation. It already lies inside the shallow-water tint, so no ring is drawn.", "No ring does not mean safe. If the background is tinted blue you are already in shoal water."),
        SHALLOW
    ) {
        behind {
            fill("M78 -60C66 -10 92 40 74 90C68 120 78 150 74 170H200V-60Z", PAPER)
            contour("M78 -60C66 -10 92 40 74 90C68 120 78 150 74 170")
            at(82f, 28f, 1f, 80f) { rect(-6f, -6f, 12f, 12f, null, PAPER); text("5", 0f, 4f, 12f, CONTOUR) }
        }
        plus(38f, 52f, 15f, 3.2f)
    }
    sym(
        "K14", "rock-known-depth",
        t("Derinliği bilinen sualtı kayası", "Üzerindeki su derinliği ölçülmüş kaya. Çevresindeki derinlik eğrileriyle uyumlu olduğu için halka çizilmez.", "INT haritalarda R, bazı ulusal haritalarda Rk yazılır: “67 Rk” 67 birim su altında kaya demektir."),
        t("Underwater rock, depth known", "A rock with a measured depth of water over it. It agrees with the surrounding contours, so it gets no ring.", "INT charts print R, some national charts Rk: “67 Rk” is a rock with 67 units of water over it.")
    ) {
        behind {
            contour("M-60 30C-10 22 0 70 20 90S30 130 30 150", "10", 6f, 68f, 58f)
            contour("M150 70C110 62 104 30 90 10S70 -40 72 -60", "20", 95f, 22f, 62f)
        }
        sounding("12", "1", 46f, 54f, 24f)
        water("R", 72f, 56f, 20f)
    }
    sym(
        "K14", "rock-dangerous-known",
        t("Derinliği bilinen tehlikeli sualtı kayası", "Derinliği ölçülmüş, ama çevresindeki sudan belirgin şekilde sığ olduğu için yüzey seyrine tehlikeli kaya.", "Halka ve rakam birlikte: ölçülmüş ama tehlikeli. Rakamı draftın ve gelgitle karşılaştır."),
        t("Dangerous underwater rock, depth known", "A rock with a measured depth that is much shoaler than the water around it, so it is dangerous to surface navigation.", "Ring and figure together: measured, but still dangerous. Compare the figure with your draught and the tide.")
    ) { ringedDepth("4", "8", "R") }
    sym(
        "K15", "rock-not-dangerous",
        t("Yüzey seyrine tehlikeli olmayan kaya", "Üzerinde yeterli su bulunan sualtı kayası. Yüzey gemisi için tehlike sayılmaz, demirleme ve trol için yine engeldir.", "Rakamın altında R var, halka yok. Halka olsaydı tehlikeli olurdu."),
        t("Underwater rock, not dangerous to surface navigation", "An underwater rock with enough water over it. No danger to surface vessels, but still a snag for anchors and trawls.", "R below the figure and no ring. With a ring it would be dangerous.")
    ) {
        sounding("35", "", 50f, 50f, 28f)
        water("R", 50f, 76f, 24f)
    }
    sym(
        "K16", "coral-reef",
        t("Her zaman su altında kalan mercan resifi", "Hiç açığa çıkmayan mercan resifi. Noktalı hat resifin sınırını, artılar içindeki tehlikeleri gösterir.", "Co kısaltması mercandır. Hem sığlık hem sert zemin: üstünden geçme, demirleme."),
        t("Coral reef, always covered", "A coral reef that never uncovers. The dotted line marks its extent, the crosses the dangers inside.", "Co stands for coral. Shoal and hard bottom at once: do not cross it, do not anchor on it."),
        SHALLOW
    ) {
        dangerPath("M12 34C22 20 36 34 50 33C64 32 80 18 88 34C94 48 90 66 80 72C66 78 60 64 48 65C36 66 26 80 14 70C4 60 6 44 12 34Z")
        for ((x, y) in listOf(20f to 40f, 38f to 45f, 62f to 42f, 80f to 34f, 22f to 64f, 60f to 58f, 80f to 62f)) plus(x, y, 4f, 2f)
        water("Co", 36f, 60f, 14f); water("Co", 74f, 52f, 14f)
    }
    sym(
        "K17", "breakers",
        t("Kırılan dalgalar", "Dalgaların sığlık, resif veya akıntı yüzünden kırıldığı yer. Suyun orada sığlaştığının gözle görülen işaretidir.", "Üst üste binmiş noktalı yaylar. Harita üzerinde Br kısaltmasıyla da gösterilir."),
        t("Breakers", "Where waves break over a shoal, a reef or against a current. Visible proof that the water shoals there.", "Overlapping dotted scallops. Also marked with the abbreviation Br."),
        SHALLOW
    ) {
        val r = 11f
        for ((row, y) in listOf(38f, 52f, 66f).withIndex()) {
            val xs = if (row == 1) listOf(28f, 50f, 72f) else listOf(17f, 39f, 61f, 83f)
            for (x in xs) path("M${x - r} ${y}A$r $r 0 0 0 ${x + r} $y", BLACK, null, 2.2f, listOf(0.01f, 4.2f), Cap.ROUND)
        }
    }
    sym(
        "K20", "wreck-dry",
        t("Su üstünde kalan batık (direği görünen)", "Teknesi yüksek suda bile örtmeyen batık. Yanındaki “Mast (1.2)” direğin yükseklik datumundan ne kadar yukarı çıktığını verir.", "Kara tonuyla dolu tekne kurudur. Yeşil tonlu tekne ise yalnızca alçak suda açığa çıkar."),
        t("Wreck always dry (mast above the sea)", "A wreck whose hull never covers. “Mast (1.2)” gives how far the mast rises above the height datum.", "A hull filled with land tint is dry. A hull in foreshore green only shows at low water."),
        SHALLOW
    ) {
        at(20f, 54f, 1f, -42f) { path(HULL, BLACK, LAND, 2.2f); dot(10f, -1f, 2f) }
        text("Mast (1.2)", 40f, 42f, 14f, anchor = Anchor.START); text("Wk", 34f, 74f, 18f, anchor = Anchor.START)
    }
    sym(
        "K21", "wreck-covers",
        t("Örten ve açığa çıkan batık", "Gelgitle bazen su altında kalan, bazen görünen batık. Altı çizili yükseklik harita datumundan itibarendir.", "Kesik çizgili tekne ve kıyı yeşili dolgu: alçak suda çıkar, yüksek suda kaybolur."),
        t("Wreck which covers and uncovers", "A wreck that is sometimes submerged and sometimes visible as the tide moves. The underlined height is above chart datum.", "Dashed hull with foreshore green: shows at low water, disappears at high water."),
        SHALLOW
    ) {
        at(20f, 54f, 1f, -42f) { path(HULL, BLACK, FORESHORE, 2.2f, listOf(6f, 3.4f)) }
        water("Wk", 34f, 74f, 18f, anchor = Anchor.START)
        water("Mast (", 40f, 42f, 14f, anchor = Anchor.START); sounding("1", "2", 87f, 42f, 14f, underline = true); water(")", 96f, 42f, 14f)
    }
    sym(
        "K22", "wreck-submerged-known",
        t("Derinliği bilinen batık (gerçek biçimiyle)", "Büyük ölçekli haritada kendi biçimiyle çizilen, üzerindeki su derinliği bilinen batık.", "Noktalı tekne çizgisi tamamen su altında demektir. İçindeki rakam üzerindeki suyun derinliğidir."),
        t("Submerged wreck with depth (true shape)", "A wreck drawn to its true shape on a large scale chart, with a known depth of water over it.", "A dotted hull outline is fully submerged. The figure inside is the depth over it.")
    ) {
        at(42f, 54f, 1.25f, -38f) { dangerPath(HULL) }
        at(42f, 54f, 1f, -38f) { sounding("5", "2", 0f, 7f, 18f) }
        water("Wk", 62f, 78f, 19f, anchor = Anchor.START)
    }
    sym(
        "K24", "wreck-hull",
        t("Gövdesi harita datumunda görünen batık", "Harita datumunda gövdesinin ya da üst yapısının bir bölümü su üstünde kalan batık.", "Yan yatmış küçük bir gemi silueti: gemiyi çizmişlerse, gemi görünür."),
        t("Wreck showing hull at chart datum", "A wreck with any part of its hull or superstructure visible at chart datum.", "A small ship lying over: if they drew the ship, you can see the ship.")
    ) {
        fill("M16 44L32 52L80 58C76 66 66 70 54 71L34 66C26 60 20 52 16 44Z")
        line(49f, 56f, 58f, 28f, BLACK, 4f)
        line(43f, 52f, 50f, 40f, BLACK, 3f)
        line(8f, 71f, 46f, 71f, BLACK, 2.4f); line(54f, 71f, 92f, 71f, BLACK, 2.4f)
        circle(50f, 71f, 3.6f, BLACK, PAPER, 2f)
    }
    sym(
        "K25", "wreck-masts",
        t("Yalnız direkleri datumda görünen batık", "Gövdesi su altında, harita datumunda yalnız direği ya da direkleri görünen batık. Yanında Mast veya Masts yazar.", "Tehlikeli batık sembolünün aynısı, tek farkı yanındaki “Masts” yazısıdır."),
        t("Wreck, only masts visible at chart datum", "The hull is under water and only the mast or masts show at chart datum. Marked Mast or Masts.", "Same symbol as a dangerous wreck; the word “Masts” is the only difference.")
    ) {
        dangerRing(30f, 50f, 24f, 16f)
        wreckMasts(30f, 50f, 0.92f)
        water("Masts", 58f, 57f, 17f, anchor = Anchor.START)
    }
    sym(
        "K26", "wreck-sounded",
        t("Derinliği iskandille bulunmuş batık", "En küçük derinliği yalnız iskandille belirlenmiş batık. Daha sığ bir noktası kaçırılmış olabilir.", "Halkanın altında tarama çizgisi yok: yalnız iskandil. Üstüne ek emniyet payı koy."),
        t("Wreck, least depth by sounding only", "A wreck whose least depth is known only from soundings. A shoaler point may have been missed.", "No bracket under the ring: soundings only. Add a margin.")
    ) { ringedDepth("4", "6", "Wk") }
    sym(
        "K27", "wreck-swept",
        t("Tel taramasıyla derinliği bulunmuş batık", "Derinliği tel taraması ya da dalgıçla doğrulanmış batık. İskandille ölçülmüş olandan daha güvenilirdir.", "Halkanın altındaki köşeli çizgi taramayı gösterir. Çizgi üstte olsaydı “emniyetli açıklık” olurdu."),
        t("Wreck, depth swept by wire", "A wreck whose depth was confirmed by wire drag or diver. More reliable than one found by sounding.", "The bracket below the ring means swept. A bar above would mean safe clearance.")
    ) { ringedDepth("4", "6", "Wk", swept = true) }
    sym(
        "K28", "wreck-dangerous",
        t("Tehlikeli batık, derinliği bilinmiyor", "Üzerindeki su derinliği bilinmeyen, yüzey seyrine tehlikeli kabul edilen batık.", "Üç direkli çizgi ve noktalı halka. Halkasız olanı tehlikesiz batıktır."),
        t("Dangerous wreck, depth unknown", "A wreck with an unknown depth over it, considered dangerous to surface navigation.", "Line with three masts inside a dotted ring. Without the ring it is the non-dangerous wreck.")
    ) {
        dangerRing(50f, 50f, 38f, 26f)
        wreckMasts(50f, 50f, 1.4f)
    }
    sym(
        "K29", "wreck-not-dangerous",
        t("Yüzey seyrine tehlikeli olmayan batık", "Üzerinde yüzey gemileri için yeterli su olduğu kabul edilen batık. Demirleme ve trol için yine de kaçınılır.", "Halka yok, yalnız üç direkli çizgi. Seyir için temiz, demir için değil."),
        t("Sunken wreck, not dangerous to surface navigation", "A wreck with enough water over it for surface vessels. Still to be avoided when anchoring or trawling.", "No ring, just the line with three masts. Clear for passing, not for anchoring.")
    ) { wreckMasts(50f, 50f, 1.7f) }
    sym(
        "K30", "wreck-safe-clearance",
        t("Emniyetli açıklığı olan batık", "Kesin derinliği bilinmeyen, ama gösterilen derinliğe kadar emniyetli açıklığı olduğu tahmin edilen batık.", "Rakamın üstünde düz çizgi: “en az bu kadar su var, gerçeği bilinmiyor”. Alttaki köşeli çizgi ise tarama demektir."),
        t("Wreck with safe clearance", "The exact depth is unknown, but the wreck is estimated to have a safe clearance at the depth shown.", "Bar above the figure: “at least this much, true depth unknown”. A bracket below means swept.")
    ) { ringedDepth("25", "", "Wk", safe = true) }
    sym(
        "K31", "foul-ground",
        t("Kirli dip (foul)", "Yüzey seyrine tehlikeli değildir, ama demirleme, trol ve dip çalışması için kaçınılacak zemindir: batık kalıntısı, sökülmüş platform yeri gibi.", "# işareti: üstünden geçebilirsin, demirleyemezsin."),
        t("Foul ground", "Not dangerous to surface navigation, but to be avoided when anchoring, trawling or working on the bottom, for example wreck remains or a cleared platform.", "The # sign: you may pass over it, you may not anchor on it.")
    ) {
        at(50f, 50f, 1f, 0f, 0.28f) {
            line(-10f, -26f, -10f, 26f, BLACK, 3f); line(10f, -26f, 10f, 26f, BLACK, 3f)
        }
        line(24f, 41f, 78f, 41f, BLACK, 3f); line(22f, 59f, 76f, 59f, BLACK, 3f)
    }
    sym(
        "K40", "obstruction-unknown",
        t("Engel, derinliği bilinmiyor", "Ne olduğu ya da üzerindeki derinlik bilinmeyen sualtı engeli. Yüzey seyrine tehlikeli kabul edilir.", "Obstn yazısı ve boş halka: içinde rakam yoksa derinlik de yok."),
        t("Obstruction, depth unknown", "An underwater obstruction whose nature or depth is not known. Treated as dangerous to surface navigation.", "Obstn beside an empty ring: no figure, no known depth.")
    ) {
        dangerRing(26f, 50f, 17f)
        water("Obstn", 49f, 57f, 19f, anchor = Anchor.START)
    }
    sym(
        "K41", "obstruction-known",
        t("Engel, derinliği iskandille biliniyor", "En küçük derinliği iskandille bulunmuş engel. Ne olduğu tanımlanmamış olabilir.", "Obstn ve halka içinde rakam: engelin kendisi değil, üzerindeki su ölçülmüştür."),
        t("Obstruction, least depth by sounding", "An obstruction whose least depth was found by sounding. What it is may remain unidentified.", "Obstn with a figure in the ring: the water over it was measured, not the object itself.")
    ) { ringedDepth("4", "6", "Obstn") }
    sym(
        "K42", "obstruction-swept",
        t("Engel, tel taramasıyla kontrol edilmiş", "Tel taraması ya da dalgıçla gösterilen derinliğe kadar kontrol edilmiş engel.", "Obstn, halka ve alttaki köşeli çizgi: batıklarda olduğu gibi çizgi “tarandı” der."),
        t("Obstruction, swept by wire", "An obstruction checked by wire drag or diver down to the depth shown.", "Obstn, ring and bracket below: as with wrecks, the bracket says “swept”.")
    ) { ringedDepth("16", "8", "Obstn", swept = true) }
    sym(
        "K43", "submerged-piles",
        t("Su altında kalmış kazıklar", "Tamamen su altında kalmış kazık ya da direk kökleri. Eski iskele ve dalyanların kalıntısıdır.", "Kesilmiş gövdeyi andıran eğik T'ler: üstü gitmiş, kökü duruyor."),
        t("Submerged stumps of piles", "Stumps of posts or piles that are wholly submerged, often what is left of old jetties or fish stakes.", "Slanted Ts like cut trunks: the top is gone, the stump remains."),
        SHALLOW
    ) {
        for ((x, y) in listOf(28f to 66f, 50f to 54f, 74f to 66f)) at(x, y, 1.5f, 0f, 0.3f) {
            line(0f, 0f, 0f, -15f, BLACK, 2f); line(-5f, -15f, 5f, -15f, BLACK, 2f)
        }
    }
    sym(
        "K44", "fishing-stakes",
        t("Balıkçı kazıkları (dalyan direkleri)", "Sığ suda sıra hâlinde çakılmış, ağ gerilen kazıklar. Gece ışıksız olabilir.", "Tarağa benzer: uzun çizgi üstünde sık kısa dişler."),
        t("Fishing stakes", "Rows of stakes driven into shallow water to carry nets. They may be unlit at night.", "Looks like a comb: a long line with short close teeth."),
        SHALLOW
    ) {
        for ((x, y, r) in listOf(Triple(30f, 44f, 14f), Triple(70f, 62f, -14f))) at(x, y, 1f, r) {
            line(-24f, 0f, 24f, 0f, BLACK, 2.2f)
            for (i in -4..4) line(i * 5.6f, 0f, i * 5.6f, -7f, BLACK, 1.8f)
        }
    }
    sym(
        "K46", "fish-haven",
        t("Yapay resif (balık barınağı)", "Balıkları çekmek için dibe bilerek bırakılmış yapı, moloz ya da araçlar. Üzerindeki derinliği azaltır.", "Noktalı tehlike hattı içinde balık: balık var, ama önce engel var."),
        t("Fish haven (artificial reef)", "Structures or rubble placed on the seabed on purpose to attract fish. It reduces the depth over it.", "A fish inside a dotted danger line: fish, but an obstruction first.")
    ) {
        dangerRing(50f, 50f, 38f, 22f)
        fish(50f, 50f, 1.25f, BLACK)
    }
    sym(
        "K47", "shellfish-beds",
        t("Kabuklu yetiştirme alanı", "Midye, istiridye gibi kabuklu yataklarının bulunduğu alan. Demirlemek yataklara zarar verir, çoğu yerde yasaktır.", "Kesik magenta sınır ve ortasında deniz kabuğu."),
        t("Shellfish beds", "An area of mussel, oyster or other shellfish beds. Anchoring damages them and is often prohibited.", "Dashed magenta limit with a shell in the middle.")
    ) {
        limit(12f, 24f, 88f, 24f, 88f, 76f, 12f, 76f)
        at(50f, 52f, 1.5f, 18f) {
            path("M-3 10C-14 2 -13 -9 -4 -11C0 -13 8 -12 11 -5C13 2 9 8 3 10Z", MAGENTA, null, 1.8f)
            for (x in listOf(-7f, -1.5f, 4.5f)) line(0f, 8f, x, -6f, MAGENTA, 1.5f)
        }
    }
    sym(
        "K48", "marine-farm",
        t("Deniz çiftliği", "Balık ya da kabuklu yetiştirilen kafes ve halatların bulunduğu alan. Halatlar çizilen sınırdan taşabilir.", "Balık, üstü ve altı dişli bir kafesin içinde. Balık tek başına ve üstü çizili ise anlam bambaşkadır: balıkçılık yasak."),
        t("Marine farm", "Cages and ropes used to raise fish or shellfish. The gear may extend beyond the charted limit.", "A fish in a cage with toothed edges. A fish alone and crossed out means something else: fishing prohibited.")
    ) {
        limit(8f, 18f, 92f, 18f, 92f, 82f, 8f, 82f, style = DASH, ink = BLACK)
        cage(50f, 50f, 1.5f, BLACK)
    }
}

/** Closed dotted danger outline with the shallow tint. */
internal fun ArtBuilder.dangerPath(d: String) = path(d, BLACK, SHALLOW, 2.1f, listOf(0.01f, 4.3f), Cap.ROUND)

internal fun ArtBuilder.cage(x: Float, y: Float, s: Float, ink: com.mrhakan.chartsymbols.art.Ink) = at(x, y, s) {
    path("M-17 -7V-13H17V-7M-17 7V13H17V7", ink, null, 1.8f)
    for (i in listOf(-8.5f, 0f, 8.5f)) { line(i, -13f, i, -8.5f, ink, 1.6f); line(i, 13f, i, 8.5f, ink, 1.6f) }
    fish(0f, 0f, 0.72f, ink)
}
