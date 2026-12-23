package com.mrhakan.chartsymbols.catalog

import com.mrhakan.chartsymbols.art.Anchor
import com.mrhakan.chartsymbols.art.ArtBuilder
import com.mrhakan.chartsymbols.art.ArtBuilder.Buoy
import com.mrhakan.chartsymbols.art.ArtBuilder.Limit
import com.mrhakan.chartsymbols.art.Cap
import com.mrhakan.chartsymbols.art.Ink.*

/** Square platform with its position dot. */
private fun ArtBuilder.platform(x: Float, y: Float, half: Float = 9f) {
    rect(x - half, y - half, half * 2, half * 2, BLACK, PAPER, 2.4f)
    dot(x, y, half * 0.26f)
}

/** Small rectangular area with a symbol inside. */
private fun ArtBuilder.area(style: Limit = Limit.DASH, ink: com.mrhakan.chartsymbols.art.Ink = MAGENTA) =
    limit(4f, 18f, 96f, 18f, 96f, 82f, 4f, 82f, style = style, ink = ink, w = 2.2f)

internal fun sectionL() = section(Section.L) {
    sym(
        "L3", "platform-safety-zone",
        t("Platform ve emniyet bölgesi", "Petrol ya da gaz üretim platformu ve çevresindeki emniyet bölgesi. Bölge genellikle 500 metredir ve içine girmek yasaktır.", "Dişleri içe bakan daire yasak sınırdır. Dairesiz kare yalnızca platformdur."),
        t("Platform with safety zone", "An oil or gas platform and the safety zone around it, usually 500 metres. Entry is prohibited.", "A circle with inward ticks is a restriction. A square without the circle is just the platform.")
    ) {
        val r = 40f
        val pts = FloatArray(48) { i -> val a = 2 * Math.PI * (i / 2) / 24; if (i % 2 == 0) (50 + r * kotlin.math.cos(a)).toFloat() else (50 + r * kotlin.math.sin(a)).toFloat() }
        limit(*pts, style = Limit.RESTRICTED, unit = 10.4f, tick = 5f, w = 2.2f)
        platform(50f, 58f, 8f); flare(50f, 50f, -90f, 26f)
    }
    sym(
        "L5.1", "offshore-turbine",
        t("Açık deniz rüzgâr türbini", "Denizde tek başına duran türbin. Yanındaki rakam kanadın altındaki düşey açıklıktır.", "Karadakiyle aynı türbin, ama zemini su. Açıklık değeri yalnızca denizdekinde yazar."),
        t("Offshore wind turbine", "A single turbine at sea. The figure is the vertical clearance below the blade.", "Same turbine as on land, but standing in water, with a clearance figure."),
        SHALLOW
    ) { windTurbine(34f, 82f, 2.1f); clearance("18", 74f, 58f, 18f) }
    sym(
        "L5.2", "wind-farm",
        t("Rüzgâr çiftliği", "Denizde türbinlerin kurulu olduğu alan. İçinden geçiş kısıtlı olabilir, radarda parazit yapar.", "Daire içinde türbin ve kesik sınır: tek türbin değil, bütün saha."),
        t("Offshore wind farm", "An area of turbines at sea. Passage may be restricted and the turbines clutter radar.", "A turbine in a circle within a dashed limit: the whole field, not one turbine.")
    ) { area(ink = BLACK); circle(50f, 50f, 25f, BLACK, null, 2.4f); windTurbine(50f, 68f, 1.35f) }
    sym(
        "L12", "single-point-mooring",
        t("Tek nokta bağlama yapısı", "Tankerlerin baştan bağlanıp yük aldığı sabit yapı. Etrafında dönen bir tanker olabilir.", "Platform karesi ve SPM yazısı. Şamandıra tipi olanı yayvan yamuk gövdelidir."),
        t("Single point mooring", "A fixed structure where tankers moor by the bow and load. A tanker may be swinging around it.", "Platform square with the letters SPM. The buoy type has a low trapezoid body.")
    ) { platform(28f, 60f); flare(28f, 50f, -90f, 32f); text("SPM", 45f, 68f, 23f, anchor = Anchor.START) }
    sym(
        "L16", "single-buoy-mooring",
        t("Tek şamandıralı bağlama yeri", "Tankerin bağlanıp yükleme yaptığı büyük şamandıra. Dipte boru hattı ve zincirleri vardır.", "Yayvan süper şamandıra gövdesinin üstünde bağlama halkası."),
        t("Single buoy mooring", "A large buoy where a tanker moors and loads. Pipelines and chains lie beneath it.", "The low body of a superbuoy with a mooring ring on top.")
    ) { flare(50f, 58f, 135f, 40f); buoy(Buoy.SUPER, 50f, 56f, 1.6f); circle(50f, 30f, 4.5f, BLACK, PAPER, 2.6f) }
    sym(
        "L17", "storage-tanker",
        t("Demirli depo tankeri", "Sürekli bağlı duran depolama tankeri ya da konaklama gemisi. Yerinde durur ama rüzgârla döner.", "Üstten görünen küçük gemi ve ışık huzmesi. Seyir hâlindeki gemi haritaya çizilmez."),
        t("Moored storage tanker", "A permanently moored storage tanker or accommodation vessel. It stays put but swings with the wind.", "A small ship seen from above with a light flare.")
    ) { path("M10 60L24 50H86Q91 50 91 60T86 70H24Z", BLACK, PAPER, 2.6f); dot(56f, 60f, 2.2f); flare(56f, 50f, -70f, 32f) }
    sym(
        "L18", "ground-tackle",
        t("Dipteki bağlama donanımı", "Bağlama şamandırası ya da platformun zincir ve demirlerinin uzandığı hat. Yakınında demirleme.", "Kesik çizginin ucunda yatık çapa: zincir oraya kadar gider."),
        t("Mooring ground tackle", "The line of chains and anchors that hold a mooring buoy or platform. Do not anchor near it.", "A dashed line ending in an anchor lying on its side.")
    ) { line(4f, 50f, 74f, 50f, MAGENTA, 2.4f, listOf(9f, 5f)); anchor(82f, 50f, 0.95f, rot = -90f) }
    sym(
        "L20", "production-well",
        t("Sualtı üretim kuyusu", "Dipte çalışan kuyu başı ve ondan çıkan boru hattı.", "Tehlike halkası, Well yazısı ve halkadan çıkan noktalı boru. Borusu yoksa askıya alınmış kuyudur."),
        t("Submerged production well", "A working wellhead on the seabed with its pipeline.", "Danger ring, the word Well and a pipeline leading away. Without the pipeline it is a suspended well.")
    ) { pipeline(28f, 56f, -12f, 82f); dangerRing(38f, 46f, 15f); water("Well", 58f, 53f, 21f, anchor = Anchor.START) }
    sym(
        "L30", "submarine-cable",
        t("Sualtı kablosu", "Dipte haberleşme ya da başka amaçlı kablo. Üzerinde demirleme ve trol yapılmaz; takılırsan kabloyu kesme.", "Sık zikzak çizgi. Şimşek işareti eklenmişse enerji kablosudur."),
        t("Submarine cable", "A telecommunications or other cable on the seabed. Do not anchor or trawl over it.", "A tight zigzag line. A lightning mark on it means a power cable.")
    ) { zigzag(-60f, 50f, 160f, 50f, w = 2.6f, period = 9f, amp = 4f) }
    sym(
        "L30.2", "cable-area",
        t("Kablo alanı", "İçinden kablolar geçen, genellikle demirlemenin yasak olduğu alan.", "Sınır çizgisinde dişli kesik çizgi ile zikzak dönüşümlü gelir."),
        t("Submarine cable area", "An area crossed by cables, usually closed to anchoring.", "The limit alternates between ticked dashes and zigzag.")
    ) {
        for ((y, inward) in listOf(30f to 5f, 70f to -5f)) {
            for (x in listOf(-14f, 2f, 82f, 98f)) { line(x, y, x + 11f, y, MAGENTA, 2.4f); line(x + 5.5f, y, x + 5.5f, y + inward, MAGENTA, 2.4f) }
            zigzag(20f, y, 76f, y, w = 2.4f, period = 8f, amp = 3f)
        }
    }
    sym(
        "L31", "power-cable",
        t("Sualtı enerji kablosu", "Yüksek gerilim taşıyan kablo. Zarar verirsen elektrik tehlikesi doğar, manyetik pusulayı da etkileyebilir.", "Zikzak çizginin ortasında şimşek."),
        t("Submarine power cable", "A high-voltage cable. Damaging it is an electrical hazard, and it can affect the magnetic compass.", "A zigzag line with a lightning mark in the middle.")
    ) {
        zigzag(-60f, 50f, 40f, 50f, w = 2.6f, period = 9f, amp = 4f); zigzag(60f, 50f, 160f, 50f, w = 2.6f, period = 9f, amp = 4f)
        path("M40 46L48 50M54 32L43 52H57L46 68M60 46L52 50", MAGENTA, null, 2.8f)
    }
    sym(
        "L32", "disused-cable",
        t("Kullanım dışı sualtı kablosu", "Artık kullanılmayan, ama hâlâ dipte duran kablo.", "Zikzak parça parça kesilir: hizmet kesik, kablo yerinde."),
        t("Disused submarine cable", "A cable no longer in service but still lying on the bottom.", "The zigzag is broken into pieces: service cut, cable still there.")
    ) { for (x in listOf(-46f, -14f, 18f, 50f, 82f, 114f)) zigzag(x, 50f, x + 21f, 50f, w = 2.6f, period = 9f, amp = 4f) }
    sym(
        "L40", "pipeline",
        t("Sualtı boru hattı", "Petrol, gaz, kimyasal ya da su taşıyan hat. Üstüne yazılan Oil, Gas gibi sözcük içeriğini verir. Gaz hattına zarar vermek patlama ve batma tehlikesidir.", "Düz çizginin her parçası bir noktayla biter. Kablo ise zikzaktır."),
        t("Submarine pipeline", "A line carrying oil, gas, chemicals or water; the word above it names the contents. Damaging a gas line risks fire and loss of the ship.", "Every dash ends in a dot. A cable is a zigzag.")
    ) { pipeline(-62f, 50f, 162f, 50f, unit = 17f) }
    sym(
        "L44", "disused-pipeline",
        t("Kullanım dışı boru hattı", "Artık kullanılmayan boru. Dipte durduğu için demir ve ağ için hâlâ engeldir.", "Noktalı parçalar üçerli gruplar hâlinde kesilir."),
        t("Disused pipeline", "A pipeline no longer in use. It is still on the bottom and still a snag for anchors and nets.", "The dotted dashes come in groups with gaps between them.")
    ) { pipeline(-62f, 50f, 162f, 50f, unit = 14f, skip = { it % 4 == 3 }) }
}

internal fun sectionM() = section(Section.M) {
    fun ArtBuilder.mark(x: Float, y: Float, h: Float = 15f) = line(x, y, x, y - h, BLACK, 5f)
    sym(
        "M1", "leading-line",
        t("Transit hattı (rehber hat)", "İki işareti üst üste tutarak izlenen rota. Kerteriz hakiki ve denizden bakışa göredir.", "Sürekli çizgi izleyeceğin kısımdır, kesik çizgi yalnızca uzantısıdır."),
        t("Leading line", "A track followed by keeping two marks in line. The bearing is true and taken from seaward.", "The solid part is the track to follow; the dashed part is only its extension.")
    ) {
        line(-6f, 58f, 48f, 58f, BLACK, 2.6f, listOf(6f, 3.5f)); line(48f, 58f, 106f, 58f, BLACK, 2.6f)
        mark(0f, 58f); mark(30f, 58f); text("270.5°", 78f, 50f, 17f)
    }
    sym(
        "M2", "clearing-line",
        t("Sakınma hattı (emniyet transiti)", "İzlenmez, tehlikeden temiz kalmak için kullanılır: işaretler açık kaldıkça tehlikenin dışındasın.", "Bütünüyle kesik çizgi. Rehber hattın gidilecek kısmı ise süreklidir."),
        t("Clearing line, transit", "Not a track to follow but a limit: as long as the marks stay open you are clear of the danger.", "Dashed all the way. A leading line has a solid part.")
    ) {
        line(-6f, 46f, 106f, 46f, BLACK, 2.6f, listOf(6f, 3.5f)); mark(0f, 46f); mark(30f, 46f)
        text("270.5°", 78f, 38f, 17f); dangerRing(76f, 70f, 11f); plus(76f, 70f, 6f, 2f)
    }
    sym(
        "M3", "recommended-track-fixed",
        t("Sabit işaretlere dayanan tavsiyeli rota", "Karadaki sabit işaretlerle izlenebilen tavsiyeli rota. İki yönde kerterizi yazılıdır.", "Sürekli siyah çizgi ve iki derece. Kesik olsaydı dayanacağı sabit işaret olmazdı."),
        t("Recommended track based on fixed marks", "A recommended track you can follow using fixed marks ashore. Both bearings are given.", "Solid black line with two bearings. A dashed line has no fixed marks to steer by.")
    ) { line(-60f, 58f, 160f, 58f, BLACK, 2.6f); text("090.5°–270.5°", 50f, 47f, 15f) }
    sym(
        "M4", "recommended-track",
        t("Sabit işaretsiz tavsiyeli rota", "Sabit işarete dayanmayan tavsiyeli rota. Mevkii kendi seyir cihazlarınla korursun.", "Kesik çizgi üzerinde iki yöne bakan ok uçları: iki yönlü kullanılır."),
        t("Recommended track not based on fixed marks", "A recommended track without marks to steer by; you hold it with your own navigation.", "Dashed line with arrowheads pointing both ways: used in both directions.")
    ) {
        line(-60f, 54f, 26f, 54f, BLACK, 2.6f, listOf(11f, 5f)); line(74f, 54f, 160f, 54f, BLACK, 2.6f, listOf(11f, 5f)); line(38f, 54f, 62f, 54f, BLACK, 2.6f, listOf(10f, 4f))
        arrowHead(26f, 54f, 180f, 12f, w = 2.6f); arrowHead(74f, 54f, 0f, 12f, w = 2.6f)
    }
    sym(
        "M6", "max-draught-track",
        t("Azami draftı belirtilen rota", "Bu rotada izin verilen ya da tavsiye edilen en büyük draft yazılıdır.", "Sivri parantezler içindeki değer derinlik değil drafttır: <7.0 m>."),
        t("Track with maximum draught", "The largest authorised or recommended draught for the track is stated.", "The figure in angle brackets is a draught, not a depth: <7.0 m>.")
    ) {
        line(-60f, 50f, 16f, 50f, BLACK, 2.6f); line(84f, 50f, 160f, 50f, BLACK, 2.6f)
        path("M25 41L14 50L25 59M75 41L86 50L75 59", BLACK, null, 2.6f); water("7.0 m", 50f, 57f, 19f)
    }
    sym(
        "M10", "traffic-direction",
        t("Zorunlu trafik akış yönü", "Trafik ayırım düzeninde o şeritte gidilmesi gereken yön. COLREG Kural 10 geçerlidir.", "İçi boş ama kenarı sürekli ok zorunludur. Kesik oluşan ok yalnızca tavsiyedir."),
        t("Established direction of traffic flow", "The direction to be followed in that lane of a traffic separation scheme. COLREG Rule 10 applies.", "A hollow arrow with solid edges is mandatory. A broken arrow is only recommended.")
    ) { at(50f, 50f, 1.9f) { flowArrow(0f, 0f, 0f, 46f) } }
    sym(
        "M11", "recommended-direction",
        t("Tavsiye edilen trafik akış yönü", "Akış yönü tavsiye edilir, zorunlu değildir. Şerit dışında ya da çift yönlü bölgelerde kullanılır.", "Kesik kesik ok: “böyle gidersen iyi olur”."),
        t("Recommended direction of traffic flow", "The direction is advised, not mandatory.", "A broken arrow: “it would be good to go this way”.")
    ) { at(50f, 50f, 1.9f) { flowArrow(0f, 0f, 0f, 46f, recommended = true) } }
    sym(
        "M16", "precautionary-area",
        t("İhtiyatlı seyir alanı", "Rotaların kesiştiği, özel dikkat isteyen alan. İçinde tavsiye edilen akış yönü olabilir.", "Üçgen içinde ünlem: trafik levhasındaki gibi “dikkat”."),
        t("Precautionary area", "An area where routes meet and ships must navigate with particular caution.", "An exclamation mark in a triangle, as on a road sign.")
    ) { area(); warningTriangle(50f, 52f, 1.5f) }
    sym(
        "M17", "archipelagic-sea-lane",
        t("Takımada deniz yolu", "Takımada devletinin sularından geçiş için belirlenmiş yol. Gemiler eksenden belirli mesafeden fazla ayrılmaz.", "Eksen çizgisi üzerinde ASL ve yanlarda dolu üçgenli sınır."),
        t("Archipelagic sea lane", "A lane for passage through the waters of an archipelagic state. Ships must stay within a set distance of the axis.", "Axis line marked ASL, with limits carrying solid triangles.")
    ) {
        line(-60f, 50f, 24f, 50f, MAGENTA, 2.4f); line(76f, 50f, 160f, 50f, MAGENTA, 2.4f); water("ASL", 50f, 57f, 21f, MAGENTA)
        for (y in listOf(20f, 80f)) for (x in listOf(-34f, 10f, 54f, 98f)) {
            line(x, y, x + 34f, y, MAGENTA_TINT, 2.6f)
            val s = if (y < 50f) 1 else -1
            fill("M${x + 11} ${y}H${x + 23}V${y + 11 * s}Z", MAGENTA_TINT)
        }
    }
    sym(
        "M18", "fairway",
        t("Asgari derinlikli seyir kanalı", "Yetkili makamın belirlediği kanal. Yazılı değer kanaldaki en küçük derinliktir.", "FAIRWAY yazısı ve metre. Sivri parantez varsa derinlik değil, izin verilen azami drafttır."),
        t("Fairway with minimum depth", "A fairway laid down by the authority. The figure is its least depth.", "The word FAIRWAY with metres. In angle brackets the figure would be a maximum draught.")
    ) {
        line(-60f, 32f, 160f, 32f, MAGENTA, 2.4f, listOf(12f, 5f)); line(-60f, 68f, 160f, 68f, MAGENTA, 2.4f, listOf(12f, 5f))
        water("FAIRWAY 7.3 m", 50f, 55.5f, 14.5f, MAGENTA)
    }
    sym(
        "M20", "traffic-separation",
        t("Trafik ayırım düzeni", "Karşılıklı trafiği şeritlere ayıran düzen. Ortadaki dolgulu bant ayırım bölgesidir, orada seyredilmez.", "Dolgulu magenta bandın iki yanında ters yönlü oklar. Türk Boğazları'ndaki düzen de böyle çizilir."),
        t("Traffic separation scheme", "A scheme that puts opposing traffic into lanes. The filled band is the separation zone; do not navigate in it.", "Arrows pointing opposite ways on each side of a filled magenta band.")
    ) {
        behind { rect(-80f, 42f, 260f, 16f, null, MAGENTA_TINT) }
        flowArrow(28f, 26f, 180f, 42f); flowArrow(78f, 26f, 180f, 42f); flowArrow(24f, 74f, 0f, 42f); flowArrow(74f, 74f, 0f, 42f)
        line(-60f, 8f, 160f, 8f, MAGENTA, 2f, listOf(11f, 5f)); line(-60f, 92f, 160f, 92f, MAGENTA, 2f, listOf(11f, 5f))
    }
    sym(
        "M21", "roundabout",
        t("Trafik döner kavşağı", "Trafiğin ortadaki ayırım bölgesi çevresinde saat yönünün tersine aktığı düzen.", "Dolu daire ve çevresinde dönen oklar. Yön her zaman saatin tersidir."),
        t("Roundabout", "Traffic flows anticlockwise around a central separation zone.", "A filled disc with arrows circling it, always anticlockwise.")
    ) {
        dot(50f, 50f, 13f, MAGENTA_TINT)
        for (r in listOf(0f, 120f, 240f)) at(50f, 50f, 1f, r) {
            path("M29 -14A32 32 0 0 0 -2 -32", MAGENTA, null, 5.4f); path("M29 -14A32 32 0 0 0 -2 -32", PAPER, null, 2.2f)
            path("M-1 -39L-11 -31L-1 -25Z", MAGENTA, PAPER, 1.8f)
        }
    }
    sym(
        "M25", "inshore-traffic-zone",
        t("Kıyı trafik bölgesi", "Ayırım düzeni ile kıyı arasındaki bölge. Transit geçen gemiler, şeridi kullanabiliyorsa buraya girmez.", "Kıyı tarafında, dişli sınırla ayrılmış alan. Kısaltması ITZ."),
        t("Inshore traffic zone", "The area between a separation scheme and the coast. Ships that can use the lane do not normally enter it.", "On the coastal side, closed off by a ticked limit. Abbreviated ITZ.")
    ) {
        behind { coastAbove(16f) }
        limit(150f, 76f, -50f, 76f, style = Limit.RESTRICTED, closed = false, w = 2.4f, tick = 5f)
        water("Inshore", 50f, 45f, 16f, MAGENTA); water("Traffic Zone", 50f, 62f, 16f, MAGENTA)
    }
    sym(
        "M27", "deep-water-route",
        t("Derin su rotası", "Derinliği kontrol edilmiş, derin draftlı gemiler için ayrılmış rota.", "Çizginin üzerinde DW: Deep Water."),
        t("Deep water route", "A route surveyed for clearance and meant for deep-draught ships.", "DW on the line: Deep Water.")
    ) {
        line(-60f, 50f, 24f, 50f, MAGENTA, 2.6f); line(76f, 50f, 160f, 50f, MAGENTA, 2.6f)
        arrowHead(6f, 50f, 180f, 12f, MAGENTA, 2.6f); arrowHead(94f, 50f, 0f, 12f, MAGENTA, 2.6f); water("DW", 50f, 59f, 26f, MAGENTA)
    }
    sym(
        "M29", "area-to-be-avoided",
        t("Sakınılacak alan", "Belirli gemilerin ya da bütün gemilerin uzak durması istenen alan. Sebebi notta yazar.", "Dişli sınır ve “Area to be Avoided” yazısı. Kısaltması ATBA."),
        t("Area to be avoided", "An area that all ships or certain classes of ship should stay out of. The reason is in the note.", "Ticked limit with the words. Abbreviated ATBA.")
    ) { area(Limit.RESTRICTED); water("Area to be", 50f, 47f, 16f, MAGENTA); water("Avoided", 50f, 65f, 16f, MAGENTA) }
    sym(
        "M40", "reporting-point",
        t("Telsizle rapor noktası", "Geçerken VTS'e ya da liman kontrole rapor verilen nokta. Sivri uç raporun geçerli olduğu seyir yönünü gösterir.", "Numaralı daire ve tek yana uzanan sivri kuyruk; yanında VHF kanalı."),
        t("Radio reporting point", "The point where you report to VTS or port control. The pointed tail shows the direction of travel it applies to.", "A numbered circle with a pointed tail, and the VHF channel beside it.")
    ) {
        path("M24 66L-6 78L12 52Z", MAGENTA, PAPER, 2.4f); circle(26f, 52f, 16f, MAGENTA, PAPER, 2.6f); text("7", 26f, 60f, 23f, MAGENTA)
        water("VHF 80", 48f, 60f, 18f, MAGENTA, anchor = Anchor.START)
    }
    sym(
        "M50", "ferry",
        t("Feribot hattı", "Feribotların düzenli geçtiği hat. Kesen trafik beklemelisin.", "Kesik çizginin ortasında üstten görünen küçük tekne."),
        t("Ferry route", "A line regularly used by ferries. Expect crossing traffic.", "A dashed line with a small vessel seen from above.")
    ) {
        line(-60f, 50f, 32f, 50f, MAGENTA, 2.6f, listOf(10f, 5f)); line(70f, 50f, 160f, 50f, MAGENTA, 2.6f, listOf(10f, 5f))
        path("M36 43H58Q66 46 66 50T58 57H36Z", MAGENTA, PAPER, 2.4f)
    }
}

internal fun sectionN() = section(Section.N) {
    sym(
        "N1", "maritime-limit",
        t("Genel deniz sınırı", "Bir alanın sınırı; fiziksel engel olmadığını gösteren magenta kesik çizgi. Anlamı içindeki yazı ya da nottadır.", "Dişsiz kesik çizgi yalnızca sınırdır. Dişler eklenince kısıtlama başlar."),
        t("Maritime limit in general", "The limit of an area with no permanent physical obstruction. The legend or note says what it is for.", "Plain dashes are just a limit. Add ticks and it becomes a restriction.")
    ) { limit(12f, 120f, 12f, 28f, 130f, 28f, closed = false, w = 2.6f, unit = 14f) }
    sym(
        "N2.1", "restricted-area",
        t("Kısıtlı alan sınırı", "İçinde demirleme, avlanma, hız ya da giriş gibi bir faaliyetin kısıtlandığı alan. Ayrıntısı notta.", "Dişler hangi yana bakıyorsa kısıtlama o taraftadır."),
        t("Limit of restricted area", "Some activity is restricted inside: anchoring, fishing, speed or entry. Details are in the note.", "The ticks point to the side where the restriction applies.")
    ) { limit(12f, 120f, 12f, 28f, 130f, 28f, style = Limit.RESTRICTED, closed = false, w = 2.6f, unit = 14f, tick = 7f) }
    sym(
        "N2.2", "entry-prohibited",
        t("Giriş yasak alan", "Geminin girmesinin yasak olduğu alan.", "Trafikteki “girilmez” levhasının aynısı: dolu daire içinde yatay çizgi."),
        t("Entry prohibited", "An area ships may not enter.", "The same as the no-entry road sign: a filled disc with a horizontal bar.")
    ) { area(Limit.RESTRICTED); noEntry(50f, 50f, 18f) }
    sym(
        "N10", "reported-anchorage",
        t("Bildirilmiş demir yeri (sınırsız)", "Denizcilerin kullandığı, sınırları tanımlanmamış demir yeri.", "Çerçevesiz siyah çapa. Magenta çapa resmî bir düzenlemeyi gösterir."),
        t("Reported anchorage, no defined limits", "An anchorage mariners use, without defined limits.", "A black anchor with no frame. A magenta anchor marks an official arrangement.")
    ) { anchor(50f, 48f, 2f, BLACK) }
    sym(
        "N11", "anchor-berth",
        t("Numaralı demir mevkii", "Tek bir gemiye ayrılan demir mevkii. Çevresindeki kesik daire varsa salma dairesidir.", "Gövdesinde numara taşıyan çapa. Çapasız numara, rıhtım numarasıdır."),
        t("Anchor berth", "A position assigned to one ship at anchor. A dashed circle around it is the swinging circle.", "An anchor with a number on its shank. A number without an anchor is a quay berth.")
    ) { anchor(50f, 46f, 2.1f); circle(50f, 50f, 13f, MAGENTA, PAPER, 2.6f); text("14", 50f, 56f, 16f, MAGENTA) }
    sym(
        "N12.1", "anchorage-area",
        t("Demirleme alanı", "Gemilerin demirlemesi için ayrılmış alan.", "Kesik sınır ve düzgün çapa. Çapanın üstü çizili ise tam tersi: yasak."),
        t("Anchorage area", "An area set aside for ships to anchor.", "Dashed limit and a plain anchor. If the anchor is crossed out it means the opposite.")
    ) { area(); anchor(50f, 48f, 1.6f) }
    sym(
        "N12.4", "deep-water-anchorage",
        t("Derin draftlı gemiler için demirleme alanı", "Yalnızca derin su çeken gemilere ayrılmış demirleme alanı.", "Çapanın yanında DW."),
        t("Deep water anchorage", "An anchorage for deep-draught ships.", "DW beside the anchor.")
    ) { area(); water("DW", 30f, 58f, 23f, MAGENTA); anchor(74f, 49f, 1.15f) }
    sym(
        "N12.5", "tanker-anchorage",
        t("Tanker demirleme alanı", "Tankerlere ayrılmış demirleme alanı. Diğer gemiler burada demirlemez.", "Çapanın yanında Tanker yazısı."),
        t("Tanker anchorage", "An anchorage reserved for tankers. Other ships do not anchor here.", "The word Tanker beside the anchor.")
    ) { area(); water("Tanker", 35f, 56f, 15.5f, MAGENTA); anchor(80f, 49f, 0.95f) }
    sym(
        "N12.6", "24h-anchorage",
        t("24 saate kadar demirleme alanı", "En fazla 24 saat kalınabilen demirleme alanı.", "Çapanın yanında 24 h."),
        t("Anchorage for up to 24 hours", "You may stay here for no more than 24 hours.", "24 h beside the anchor.")
    ) { area(); water("24 h", 32f, 57f, 20f, MAGENTA); anchor(75f, 49f, 1.1f) }
    sym(
        "N12.7", "dangerous-cargo-anchorage",
        t("Tehlikeli yük demirleme alanı", "Patlayıcı ya da tehlikeli yük taşıyan gemilere ayrılan demirleme alanı. Uzak dur.", "Çapanın yanında alev."),
        t("Dangerous cargo anchorage", "An anchorage for ships carrying explosives or other dangerous cargo. Keep clear.", "A flame beside the anchor.")
    ) {
        area(); anchor(66f, 49f, 1.25f)
        path("M34 66C22 60 24 48 32 32C34 42 46 48 40 62C38 65 36 66 34 66ZM34 65C30 58 32 54 34 48C36 54 39 58 34 65Z", MAGENTA, null, 2.2f)
    }
    sym(
        "N12.8", "quarantine-anchorage",
        t("Karantina demirleme alanı", "Sağlık kontrolü bekleyen gemilerin demirlediği alan.", "Çapanın yanında içi artılı daire."),
        t("Quarantine anchorage", "Where ships wait at anchor for health clearance.", "A circle with a cross in it beside the anchor.")
    ) { area(); circle(33f, 50f, 13f, MAGENTA, null, 2.6f); plus(33f, 50f, 13f, 2.6f, MAGENTA); anchor(68f, 49f, 1.25f) }
    sym(
        "N13", "seaplane-area",
        t("Deniz uçağı iniş kalkış alanı", "Deniz uçaklarının inip kalktığı alan. Uçak suda da gemi gibi davranır, ama hızlıdır.", "Daire içinde yandan görünen uçak."),
        t("Seaplane operating area", "Where seaplanes land and take off.", "An aircraft seen from the side, in a circle.")
    ) {
        area(); circle(50f, 50f, 24f, MAGENTA, null, 2.6f)
        fill("M32 50L36 47L50 46L58 42L64 43L60 47L68 48L70 43L72 44L71 52L52 54L36 53Z", MAGENTA); line(42f, 41f, 62f, 40f, MAGENTA, 3f)
        line(38f, 60f, 62f, 60f, MAGENTA, 2.6f); line(46f, 53f, 46f, 60f, MAGENTA, 1.8f); line(57f, 53f, 57f, 60f, MAGENTA, 1.8f)
    }
    sym(
        "N20", "anchoring-prohibited",
        t("Demirleme yasak", "Demirlemenin yasak olduğu alan. Çoğunlukla altında kablo, boru ya da askerî tesis vardır.", "Üstü çarpılı çapa ve dişleri içe bakan sınır."),
        t("Anchoring prohibited", "Anchoring is prohibited in the area, usually because of cables, pipelines or military installations.", "A crossed-out anchor and a limit with inward ticks.")
    ) { area(Limit.RESTRICTED); anchor(50f, 48f, 1.45f); crossedOut(50f, 50f, 20f, w = 2.4f) }
    sym(
        "N21.1", "fishing-prohibited",
        t("Balıkçılık yasak", "Balık avlamanın yasak olduğu alan. Transit geçişi engellemez.", "Üstü çarpılı balık. Çarpısız balık balıkçı limanı ya da çiftliktir."),
        t("Fishing prohibited", "Fishing is prohibited in the area. Passing through is not.", "A crossed-out fish. A fish without the cross is a harbour or a farm.")
    ) { area(Limit.RESTRICTED); fish(50f, 50f, 1.35f); crossedOut(50f, 50f, 17f, w = 2.4f) }
    sym(
        "N21.2", "diving-prohibited",
        t("Dalış yasak", "Dalmanın yasak olduğu alan.", "Üstü çarpılı, paletli dalgıç."),
        t("Diving prohibited", "Diving is prohibited in the area.", "A crossed-out diver with fins.")
    ) {
        area(Limit.RESTRICTED); dot(37f, 41f, 5.5f, MAGENTA)
        path("M41 45L57 52L70 47M57 52L68 60M42 46L36 58", MAGENTA, null, 4f, cap = Cap.ROUND); fill("M70 44L82 40L78 50ZM68 57L82 62L74 67Z", MAGENTA)
        crossedOut(52f, 50f, 21f, w = 2.4f)
    }
    sym(
        "N22", "marine-reserve",
        t("Deniz koruma alanı", "Doğa koruma alanı. Hız, demirleme, atık ve avlanma kısıtları olabilir. Renkli haritalarda yeşil basılır.", "Sınır çizgisinin içine yazılmış MR. Yeşil sınır çevreyle ilgilidir."),
        t("Marine reserve", "A nature reserve. Speed, anchoring, discharge and fishing may be restricted. Printed in green on multicoloured charts.", "The letters MR set into the limit. A green limit is about the environment.")
    ) {
        limit(12f, 122f, 12f, 78f, closed = false, ink = GREEN, w = 2.6f, unit = 14f); limit(12f, 44f, 12f, 28f, 34f, 28f, closed = false, ink = GREEN, w = 2.6f, unit = 12f)
        limit(72f, 28f, 142f, 28f, closed = false, ink = GREEN, w = 2.6f, unit = 14f)
        water("MR", 53f, 35f, 20f, GREEN); at(19f, 61f, 1f, -90f) { water("MR", 0f, 0f, 20f, GREEN) }
    }
    sym(
        "N22", "pssa",
        t("Özel hassas deniz alanı", "IMO'nun ilan ettiği özel hassas alan. Zorunlu rapor, rotalama ya da deşarj kuralları olabilir.", "Geniş yeşil bant üzerinde PSSA."),
        t("Particularly sensitive sea area", "An area designated by IMO. Mandatory reporting, routeing or discharge rules may apply.", "PSSA on a broad green band.")
    ) {
        at(0f, 0f) { fill("M10 26H140V48H32V140H10Z", FORESHORE) }
        limit(10f, 124f, 10f, 26f, 136f, 26f, closed = false, ink = GREEN, w = 2.6f, unit = 14f); water("PSSA", 72f, 43f, 18f, GREEN)
    }
    sym(
        "N23", "explosives-dumping",
        t("Patlayıcı dökme sahası", "Mühimmat ya da patlayıcı bırakılmış alan. Demirleme, trol ve dip çalışması yapılmaz.", "Dişli daire içinde boynuzlu mayın."),
        t("Explosives dumping ground", "Ammunition or explosives have been dumped here. No anchoring, trawling or seabed work.", "A horned mine inside a ticked circle.")
    ) {
        val pts = FloatArray(40) { i -> val a = 2 * Math.PI * (i / 2) / 20; if (i % 2 == 0) (50 + 36 * kotlin.math.cos(a)).toFloat() else (50 + 36 * kotlin.math.sin(a)).toFloat() }
        limit(*pts, style = Limit.RESTRICTED, unit = 11.3f, tick = 5f, w = 2.4f); mine(50f, 50f, 1.7f)
    }
    sym(
        "N30", "firing-area",
        t("Atış sahası", "Askerî atış tatbikatlarının yapıldığı alan. Atış zamanları denizcilere ilanlarla (NAVTEX) duyurulur.", "Kesik sınır üzerinde alevli mermi."),
        t("Firing practice area", "An area used for gunnery practice. Firing times are announced by navigational warnings (NAVTEX).", "A shell trailing flames set into the dashed limit.")
    ) {
        limit(12f, 120f, 12f, 28f, 44f, 28f, closed = false, w = 2.6f, unit = 14f); limit(78f, 28f, 142f, 28f, closed = false, w = 2.6f, unit = 14f)
        fill("M55 38C50 28 58 20 66 34C68 42 66 48 64 52C60 48 57 43 55 38Z", MAGENTA)
        path("M52 34C46 26 48 18 52 12M57 27C52 20 55 13 59 8M63 25C60 18 64 12 68 9", MAGENTA, null, 2.4f, cap = Cap.ROUND)
    }
    sym(
        "N33", "submarine-area",
        t("Denizaltı geçiş ve eğitim sahası", "Denizaltıların transit geçtiği ya da eğitim yaptığı alan. Periskop ve duman işaretlerine dikkat et.", "İki kesik çizgi arasında denizaltı silueti."),
        t("Submarine transit lane, exercise area", "An area used by submarines for transit or exercises. Keep a good lookout.", "A submarine between two dashed lines.")
    ) {
        line(-60f, 24f, 160f, 24f, MAGENTA, 2.4f, listOf(12f, 5f)); line(-60f, 76f, 160f, 76f, MAGENTA, 2.4f, listOf(12f, 5f))
        path("M14 52C22 45 38 47 46 46L48 38H60L62 46C74 46 86 48 90 53C82 60 32 60 20 57L12 60Z", MAGENTA, null, 2.4f)
    }
    sym(
        "N34", "minefield",
        t("Mayın sahası", "Mayın bulunan ya da bulunabilecek alan. Nota göre hareket et; demirleme ve dip teması yok.", "Dişli sınır içinde “Minefield” yazısı."),
        t("Minefield", "An area that contains or may contain mines. Follow the note; no anchoring, no contact with the bottom.", "The word “Minefield” inside a ticked limit.")
    ) { area(Limit.RESTRICTED); water("Minefield", 50f, 48f, 18f, MAGENTA); water("(see Note)", 50f, 65f, 14f, MAGENTA) }
    sym(
        "N41", "maritime-boundary",
        t("Uluslararası deniz sınırı", "İki devletin deniz alanlarını ayıran sınır.", "Kesik çizginin her parçasında bir artı."),
        t("International maritime boundary", "The boundary between the sea areas of two states.", "Every dash carries a cross."),
        SHALLOW
    ) { for (x in listOf(-39f, -14f, 11f, 36f, 61f, 86f, 111f)) { line(x, 50f, x + 18f, 50f, MAGENTA, 2.6f); line(x + 9f, 43f, x + 9f, 57f, MAGENTA, 2.6f) } }
    sym(
        "N43", "territorial-sea",
        t("Karasuları dış sınırı", "Kıyı devletinin karasularının bittiği çizgi. En fazla 12 deniz milidir.", "Uzun çizgide çift artı karasuları, tek artı bitişik bölge."),
        t("Limit of territorial sea", "The seaward limit of the coastal state's territorial sea, at most 12 nautical miles.", "Two crosses on a long line: territorial sea. One cross: contiguous zone.")
    ) { line(-60f, 50f, 27f, 50f, MAGENTA, 2.6f); line(73f, 50f, 160f, 50f, MAGENTA, 2.6f); for (x in listOf(40f, 60f)) plus(x, 50f, 8f, 2.6f, MAGENTA) }
    sym(
        "N44", "contiguous-zone",
        t("Bitişik bölge dış sınırı", "Gümrük, göç ve sağlık denetimi yapılabilen bölgenin sınırı. En fazla 24 deniz milidir.", "Uzun çizgide tek artı. Çift artı karasularıdır."),
        t("Limit of contiguous zone", "The limit of the zone where the state may enforce customs, immigration and health rules, at most 24 nautical miles.", "One cross on a long line. Two crosses are the territorial sea.")
    ) { line(-60f, 50f, 36f, 50f, MAGENTA, 2.6f); line(64f, 50f, 160f, 50f, MAGENTA, 2.6f); plus(50f, 50f, 9f, 2.6f, MAGENTA) }
    sym(
        "N45", "fishery-limit",
        t("Balıkçılık bölgesi sınırı", "Ulusal balıkçılık haklarının geçerli olduğu bölgenin sınırı. Seyri kısıtlamaz.", "Çizginin üzerinde balık. Üstü çizili balık ise avlanma yasağıdır."),
        t("Limit of fishery zone", "The limit of national fishing rights. It does not restrict navigation.", "A fish on a line. A crossed-out fish means fishing prohibited.")
    ) { line(-60f, 50f, 20f, 50f, MAGENTA, 2.6f); line(80f, 50f, 160f, 50f, MAGENTA, 2.6f); fish(50f, 50f, 1.25f) }
    sym(
        "N47", "eez",
        t("Münhasır ekonomik bölge sınırı", "Kıyı devletinin kaynaklar üzerinde hak sahibi olduğu bölgenin sınırı. En fazla 200 deniz milidir.", "Sürekli çizgi üzerinde EEZ (Exclusive Economic Zone)."),
        t("Limit of exclusive economic zone", "The limit of the zone where the coastal state has rights over resources, at most 200 nautical miles.", "EEZ written over a continuous line.")
    ) { line(-60f, 62f, 160f, 62f, MAGENTA, 2.6f); water("EEZ", 50f, 53f, 24f, MAGENTA) }
    sym(
        "N48", "customs-limit",
        t("Gümrük sınırı", "Gümrük denetiminin başladığı sınır.", "Kesik çizgi üzerinde ortası çizgili boş daire. Dolu daire olsaydı “girilmez” olurdu."),
        t("Customs limit", "Where customs control begins.", "An open circle with a bar on a dashed line. A filled disc would be “no entry”.")
    ) {
        line(-60f, 50f, 34f, 50f, MAGENTA, 2.6f, listOf(11f, 5f)); line(66f, 50f, 160f, 50f, MAGENTA, 2.6f, listOf(11f, 5f))
        circle(50f, 50f, 16f, MAGENTA, null, 2.6f); line(34f, 46f, 66f, 46f, MAGENTA, 2.2f); line(34f, 54f, 66f, 54f, MAGENTA, 2.2f)
    }
    sym(
        "N49", "harbour-limit",
        t("Liman sınırı", "Liman tüzüğünün geçerli olduğu alanın sınırı. Girişte rapor ve hız kuralları başlayabilir.", "Kesik çizgi boyunca “Harbour Limit” yazısı."),
        t("Harbour limit", "The limit of the area where harbour regulations apply.", "“Harbour Limit” written along a dashed line.")
    ) { path("M-20 -10L22 62H160", MAGENTA, null, 2.6f, listOf(11f, 5f)); water("Harbour Limit", 66f, 53f, 14.5f, MAGENTA) }
    sym(
        "N62", "spoil-ground",
        t("Tarama malzemesi döküm sahası", "Dip taramasından çıkan malzemenin döküldüğü alan. Derinlik haritadakinden az olabilir.", "Siyah kesik sınır içinde “Spoil Ground”."),
        t("Spoil ground", "Where dredged material is dumped. The depth may be less than charted.", "“Spoil Ground” inside a black dashed limit.")
    ) { area(ink = BLACK); water("Spoil", 50f, 47f, 18f); water("Ground", 50f, 66f, 18f) }
}
