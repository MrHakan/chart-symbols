package com.mrhakan.chartsymbols.catalog

import com.mrhakan.chartsymbols.art.Anchor
import com.mrhakan.chartsymbols.art.ArtBuilder
import com.mrhakan.chartsymbols.art.Cap
import com.mrhakan.chartsymbols.art.Ink.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun sectionB() = section(Section.B) {
    sym(
        "B70", "compass-rose",
        t("Pusula gülü", "Dıştaki daire hakiki, içteki daire manyetik yönleri verir. Ortadaki yazı doğal sapmayı (varyasyon) ve yıllık değişimini gösterir.", "Dış daire hakiki, iç daire manyetik. İkisinin arasındaki açı varyasyondur."),
        t("Compass rose", "The outer circle gives true directions, the inner one magnetic. The legend in the middle states the variation and its annual change.", "Outer ring true, inner ring magnetic. The angle between them is the variation.")
    ) {
        for (i in 0 until 72) {
            val a = i * 5 * PI / 180
            val r1 = 42f; val r2 = if (i % 6 == 0) 35f else if (i % 2 == 0) 38f else 40f
            line(50 + (sin(a) * r1).toFloat(), 52 - (cos(a) * r1).toFloat(), 50 + (sin(a) * r2).toFloat(), 52 - (cos(a) * r2).toFloat(), MAGENTA, 1.1f)
        }
        circle(50f, 52f, 42f, MAGENTA, null, 1.3f)
        at(50f, 52f, 1f, -8f) {
            for (i in 0 until 36) {
                val a = i * 10 * PI / 180
                val r2 = if (i % 9 == 0) 21f else 25f
                line((sin(a) * 28).toFloat(), (-cos(a) * 28).toFloat(), (sin(a) * r2).toFloat(), (-cos(a) * r2).toFloat(), MAGENTA, 1.1f)
            }
            circle(0f, 0f, 28f, MAGENTA, null, 1.3f)
            path("M0 20V-32M-4 -26L0 -34L4 -26", MAGENTA, null, 1.6f)
        }
        star(50f, 5f, 5f, null, MAGENTA, 1.4f)
        line(47f, 52f, 53f, 52f, MAGENTA, 1.4f); line(50f, 49f, 50f, 55f, MAGENTA, 1.4f)
    }
    sym(
        "B82", "magnetic-anomaly",
        t("Yerel manyetik anomali", "Çizilen alanda manyetik pusula, haritadaki varyasyondan gösterilen değer kadar sapabilir.", "± işaretli derece: pusulana burada güvenme, cayro ve mevkii kontrol et."),
        t("Local magnetic anomaly", "Inside the area the magnetic variation may differ from the charted value by the amount shown.", "Degrees with a ± sign: do not trust the magnetic compass here, check gyro and position.")
    ) {
        path("M16 34C30 14 66 14 84 32C96 48 88 74 66 80C44 86 18 80 10 62C6 52 10 42 16 34Z", MAGENTA, null, 2f, listOf(9f, 4f))
        text("±15°", 50f, 57f, 21f, MAGENTA)
    }
}

internal fun sectionC() = section(Section.C) {
    sym(
        "C1", "coast-surveyed",
        t("Ölçülmüş kıyı çizgisi", "Mevkii güvenilir biçimde ölçülmüş kıyı. Kara ile denizin sınırıdır, yüksek su seviyesine göre çizilir.", "Kesintisiz çizgi güvenilir ölçüm demektir. Kesik çizgi olsaydı kıyı ölçülmemiş olurdu."),
        t("Coastline, surveyed", "A shoreline whose position was properly surveyed. It is the edge of the land at high water.", "A continuous line means a reliable survey. A dashed one would mean unsurveyed."),
        SHALLOW
    ) { coastAbove(48f, w = 2.8f) }
    sym(
        "C2", "coast-unsurveyed",
        t("Ölçülmemiş kıyı çizgisi", "Yeri kabaca bilinen, ölçümü yapılmamış kıyı. Radar mesafesi alırken bu çizgiye güvenilmez.", "Kesik kıyı çizgisi: harita burayı tam bilmiyor."),
        t("Coastline, unsurveyed", "A shoreline known only roughly. Do not rely on it for radar ranges.", "Dashed coastline: the chart itself is not sure."),
        SHALLOW
    ) { coastAbove(48f, dash = listOf(10f, 5f), w = 2.8f) }
    sym(
        "C3", "cliffs",
        t("Falez (sarp kıyı)", "Denize dik inen kıyı. Radarda net görünür, ama eteğinde düşmüş kayalar olabilir.", "Kıyıya dik kısa taramalar yamacı gösterir: çizgiler uzadıkça yamaç büyür."),
        t("Cliffs, steep coast", "A coast that drops steeply to the sea. It shows up well on radar, but fallen rocks may lie at its foot.", "Short hachures set against the coast show the slope."),
        SHALLOW
    ) {
        coastAbove(54f, w = 2.6f)
        for (i in -9..25) {
            val x = i * 6f - 8f
            val y = 54f + when { x < 5 -> 1f; x < 55 -> 7f; x < 100 -> 0f; else -> 0f }
            path("M$x ${y - 4f}l${if (i % 2 == 0) 2.5f else -1.5f} ${if (i % 3 == 0) -15f else -11f}", BLACK, null, 1.7f)
        }
    }
    sym(
        "C6", "sandy-shore",
        t("Kumsal kıyı", "Kumluk kıyı şeridi. Alçaktır, radarda zayıf ve geç görünür.", "Kıyı çizgisinin kara tarafında sık noktalar kum taneleridir. Yuvarlaklar olsaydı taşlık kıyı olurdu."),
        t("Sandy shore", "A sandy strip of coast. It is low, so radar picks it up late and weakly.", "Fine dots on the land side are grains of sand. Small circles would mean a stony shore."),
        SHALLOW
    ) {
        coastAbove(50f, w = 2.6f)
        for (row in 0..1) path(
            "M-70 ${39 - row * 5}C-45 ${55 - row * 5} -20 ${41 - row * 5} 5 ${48 - row * 5}C25 ${54 - row * 5} 40 ${55 - row * 5} 55 ${47 - row * 5}C75 ${37 - row * 5} 95 ${53 - row * 5} 120 ${45 - row * 5}C140 ${39 - row * 5} 155 ${49 - row * 5} 170 ${45 - row * 5}",
            BLACK, null, 2f, listOf(0.01f, 4f), Cap.ROUND
        )
    }
    sym(
        "C7", "stony-shore",
        t("Taşlık / çakıllı kıyı", "Taş ya da iri çakılla kaplı kıyı. Botla yanaşmak tekneye zarar verebilir.", "Kıyı boyunca dizili küçük halkalar taşlardır; noktalar ise kum."),
        t("Stony or shingly shore", "A shore covered with stones or shingle. Landing a boat may damage it.", "A row of small circles along the coast are stones; dots are sand."),
        SHALLOW
    ) {
        coastAbove(50f, w = 2.6f)
        val ys = listOf(43f, 45f, 48f, 50f, 51f, 51f, 50f, 47f, 44f, 42f, 41f, 42f, 44f, 45f)
        for (i in ys.indices) circle(-18f + i * 10.5f, ys[i] - 1f, 3f, BLACK, null, 1.6f)
    }
    sym(
        "C1", "island",
        t("Deniz seviyesinin üstündeki kara (ada)", "Her zaman su üstünde kalan kara parçası. Üzerindeki rakam yükseklik datumundan itibaren rakımdır.", "Kara tonu her zaman kuru demektir. Mavi sığ su, beyaz derin su, yeşil ise gelgitle açığa çıkan alandır."),
        t("Land above sea level (island)", "Land that is always dry. The figure on it is its height above the height datum.", "Land tint is always dry. Blue is shallow, white is deep, green uncovers with the tide.")
    ) {
        path("M6 58C2 38 22 20 44 26C62 14 92 26 95 50C98 74 74 86 54 80C34 90 10 80 6 58Z", CONTOUR, SHALLOW, 1.4f)
        path("M20 56C18 42 32 34 46 38C58 30 78 36 80 50C82 64 68 72 54 68C40 74 22 70 20 56Z", BLACK, LAND, 2.6f)
        dot(44f, 56f, 1.8f); text("83", 57f, 59f, 14f)
    }
}

internal fun sectionD() = section(Section.D) {
    sym(
        "D22", "fixed-bridge",
        t("Sabit köprü, düşey açıklık", "İki çizgi arasındaki rakam, köprünün altındaki düşey açıklıktır (hava draftı sınırı). Yükseklik datumu haritanın notunda yazar.", "Rakamın üstünde ve altında birer çizgi: “bu iki çizgi arasına sığman gerekir”."),
        t("Fixed bridge with vertical clearance", "The figure between two bars is the vertical clearance under the bridge, the limit for your air draught. The height datum is stated in the chart notes.", "A figure with a bar above and below: you have to fit between the two bars."),
        SHALLOW
    ) {
        behind { river() }
        rect(-30f, 40f, 160f, 9f, null, LAND)
        line(-30f, 40f, 130f, 40f, BLACK, 2f); line(-30f, 49f, 130f, 49f, BLACK, 2f)
        path("M26 33L31 40M74 33L69 40M26 56L31 49M74 56L69 49", BLACK, null, 2f)
        clearance("20", 50f, 71f, 17f)
    }
    sym(
        "D23", "opening-bridge",
        t("Açılır köprü", "Gemi geçişi için açılabilen köprü. Rakam kapalı hâldeki düşey açıklıktır; açılış saatleri ve telsiz kanalı kılavuz kitaplarda yazar.", "Köprünün ortasındaki sırt sırta iki yay kapıyı andırır: köprü açılır."),
        t("Opening bridge", "A bridge that can open for shipping. The figure is the vertical clearance when closed; opening times and VHF channel are in the sailing directions.", "Two curves back to back in the middle look like gates: the bridge opens."),
        SHALLOW
    ) {
        behind { river() }
        rect(-30f, 40f, 160f, 9f, null, LAND)
        line(-30f, 40f, 130f, 40f, BLACK, 2f); line(-30f, 49f, 130f, 49f, BLACK, 2f)
        rect(44.5f, 38f, 11f, 13f, null, SHALLOW)
        path("M42 33Q49 44.5 42 56M58 33Q51 44.5 58 56", BLACK, null, 2.4f)
        path("M26 33L31 40M74 33L69 40M26 56L31 49M74 56L69 49", BLACK, null, 2f)
        clearance("12", 50f, 74f, 16f)
    }
    sym(
        "D26", "overhead-power-cable",
        t("Havai enerji hattı, emniyetli açıklık", "Suyun üstünden geçen yüksek gerilim hattı. Magenta rakam, elektrik atlamasına karşı pay düşülmüş emniyetli düşey açıklıktır.", "Hattın üstündeki şimşekler elektriktir. Direğin değmese de ark yapabilir, magenta değere uy."),
        t("Overhead power cable, safe clearance", "A high-voltage line over the water. The magenta figure is the safe vertical clearance, already reduced to prevent an electrical discharge.", "The lightning marks mean electricity. It can arc without contact, so keep to the magenta figure."),
        SHALLOW
    ) {
        behind { river(24f, 76f) }
        for (i in -2..9) if (i !in listOf(0, 7)) line(i * 14f - 1f, 42f, i * 14f + 8f, 42f, BLACK, 2f)
        fixedPoint(12f, 42f, 4.5f); fixedPoint(88f, 42f, 4.5f)
        for (x in listOf(38f, 66f)) path("M${x + 2} 33L${x - 3} 42.5H${x + 3}L${x - 2} 51", BLACK, null, 2f)
        clearance("20", 50f, 72f, 17f, MAGENTA)
        path("M32 63L28 72H34L30 81M70 63L66 72H72L68 81", MAGENTA, null, 1.9f)
    }
}

private fun ArtBuilder.landPoint(half: Float = 8f) {
    line(-half, 0f, -2.6f, 0f, BLACK, 2f); line(2.6f, 0f, half, 0f, BLACK, 2f)
    circle(0f, 0f, 2.6f, BLACK, null, 1.7f)
}

internal fun sectionE() = section(Section.E) {
    sym(
        "E10", "church",
        t("Kilise", "Kerteriz almaya uygun kilise. Kulesi, sivri çatısı ya da kubbesi belirginse yanına Tr, Sp veya Cup yazılır.", "Kolları uçlara doğru genişleyen haç."),
        t("Church", "A church useful for taking bearings. Tr, Sp or Cup is added when its tower, spire or cupola is the prominent part.", "A cross whose arms widen towards the ends."),
        LAND
    ) {
        for (r in listOf(0f, 90f, 180f, 270f)) at(50f, 50f, 1.7f, r) { path("M0 0V-13M-6 -14.5Q0 -11.5 6 -14.5", BLACK, null, 2.2f) }
    }
    sym(
        "E17", "minaret",
        t("Cami / minare", "Kıyıdan görünen cami ya da minare. Türkiye kıyılarında en sık kullanılan kerteriz işaretlerinden biridir.", "Halkanın üstünde sap ve hilal: açık yanı yukarı bakan ay."),
        t("Mosque, minaret", "A mosque or minaret visible from sea. One of the most used bearing marks along the Turkish coast.", "A stem on a circle topped by a crescent, open side up."),
        LAND
    ) {
        circle(50f, 72f, 8f, BLACK, null, 3f); dot(50f, 72f, 2.4f)
        line(50f, 64f, 50f, 40f, BLACK, 3f)
        path("M34 22C36 34 42 40 50 40C58 40 64 34 66 22", BLACK, null, 3f)
    }
    sym(
        "E20", "tower",
        t("Kule", "Belirgin bir kule. Çok göze çarpıyorsa adı büyük harfle yazılır: TOWER.", "Sade, yukarı daralan gövde. Tepesinde tank kutusu varsa su kulesi, duman varsa bacadır."),
        t("Tower", "A prominent tower. If it is conspicuous its name is printed in capitals: TOWER.", "A plain tapering body. A tank on top makes it a water tower, smoke a chimney."),
        LAND
    ) { at(50f, 80f, 2.1f) { path("M-6 0L-3.5 -24H3.5L6 0M-3.5 -24V-29H3.5V-24", BLACK, null, 1.7f); landPoint(10f) } }
    sym(
        "E21", "water-tower",
        t("Su kulesi", "Tepesinde su deposu taşıyan kule. Düz kıyılarda uzaktan seçilen iyi bir kerteriz noktasıdır.", "Gövdenin üstünde geniş bir kutu: depo."),
        t("Water tower", "A tower carrying a water tank. On flat coasts it is a good bearing mark from far off.", "A wide box on top of the body: the tank."),
        LAND
    ) { at(50f, 80f, 2.1f) { path("M-6 0L-3.5 -20H3.5L6 0", BLACK, null, 1.7f); rect(-8f, -29f, 16f, 9f, BLACK, null, 1.7f); landPoint(10f) } }
    sym(
        "E22", "chimney",
        t("Baca", "Fabrika ya da santral bacası. Gündüz dumanı, gece uçak ikaz ışıkları ile seçilir.", "Tepesinden yana savrulan duman."),
        t("Chimney", "A factory or power station chimney. By day look for smoke, by night for air obstruction lights.", "Smoke drifting sideways from the top."),
        LAND
    ) { at(46f, 80f, 2.1f) { path("M-5 0L-3 -22H3L5 0M-3 -22C-4 -30 4 -33 9 -30C14 -33 17 -28 13 -26C9 -24 6 -27 3 -22", BLACK, null, 1.7f); landPoint(9f) } }
    sym(
        "E23", "flare-stack",
        t("Gaz yakma bacası (flare)", "Rafineri ya da terminalde fazla gazın yakıldığı baca. Gece alevi çok uzaktan görülür.", "İnce direk ve ucunda alev."),
        t("Flare stack (on land)", "A stack burning off waste gas at a refinery or terminal. At night the flame is visible from very far.", "A thin stem with a flame on top."),
        LAND
    ) { at(50f, 80f, 2.1f) { line(0f, -3f, 0f, -20f, BLACK, 2.6f); path("M0 -21C-5 -25 -1 -29 1 -34C2 -30 5 -26 0 -21Z", BLACK, null, 1.6f); landPoint(9f) } }
    sym(
        "E24", "monument",
        t("Anıt", "Sütun, dikilitaş, heykel gibi belirgin anıt. Yanında Mon yazabilir.", "Yuvarlak başlı, dar gövdeli dolgun siluet; heykeli andırır."),
        t("Monument", "A column, obelisk, statue or similar landmark. May be labelled Mon.", "A rounded head on a narrow solid body, like a statue."),
        LAND
    ) {
        at(50f, 80f, 2.1f) {
            path("M-6 0L-4 -15C-7 -20 -5 -28 0 -29C5 -28 7 -20 4 -15L6 0", BLACK, null, 1.8f)
            for (i in 0..4) line(-3.4f, -3.5f - i * 4.6f, 3.4f, -6.5f - i * 4.6f, BLACK, 1.5f)
            landPoint(10f)
        }
    }
    sym(
        "E25", "windmill",
        t("Yel değirmeni", "Kıyıdaki eski yel değirmeni. Kanatları yoksa yanına Ru (harap) yazılır.", "Halkanın üstünde X: dönen kanatlar. Üç kanatlı ve direkli olan rüzgâr türbinidir."),
        t("Windmill", "An old windmill on the coast. Ru is added if the sails are gone.", "An X on top of a circle: the sails. Three blades on a mast mean a wind turbine."),
        LAND
    ) {
        circle(50f, 64f, 11f, BLACK, null, 3f)
        line(32f, 26f, 60f, 56f, BLACK, 3f); line(68f, 26f, 40f, 56f, BLACK, 3f)
        path("M40 66L34 76M60 66L66 76", BLACK, null, 3f)
    }
    sym(
        "E26", "wind-turbine",
        t("Rüzgâr türbini (karada)", "Karadaki rüzgâr türbini. Büyük kümeler radar ekranında sahte eko oluşturabilir.", "Direk üstünde üç kanat."),
        t("Wind turbine (on land)", "A wind turbine on land. Large groups can produce false radar echoes.", "Three blades on a mast."),
        LAND
    ) { windTurbine(50f, 84f, 2.3f) }
    sym(
        "E27", "flagstaff",
        t("Bayrak direği", "Belirgin bayrak direği. FS (flagstaff) ya da FP (flagpole) kısaltmasıyla da yazılır.", "Direk ve ucunda kare bayrak."),
        t("Flagstaff, flagpole", "A prominent flagstaff. Also shown by the abbreviations FS or FP.", "A pole with a square flag at the top."),
        LAND
    ) { at(46f, 82f, 2.1f) { line(0f, -3f, 0f, -32f, BLACK, 1.9f); rect(0f, -32f, 10f, 9f, BLACK, null, 1.9f); landPoint(9f) } }
    sym(
        "E28", "radio-mast",
        t("Radyo / TV direği", "Gergi telleriyle duran ince verici direği. Tepesinde uçak ikaz ışığı bulunur, gece iyi bir işarettir.", "İnce tek direk ve ucundan yayılan dalgalar. Gövdesi geniş ise kuledir."),
        t("Radio or television mast", "A slender transmitting mast held by guy wires. Its obstruction lights make it a good mark at night.", "A single thin mast with waves at the top. A wide body makes it a tower."),
        LAND
    ) { at(50f, 82f, 2.1f) { path("M-3 0L0 -28L3 0", BLACK, null, 1.8f); waves(-29f); landPoint(9f) } }
    sym(
        "E29", "radio-tower",
        t("Radyo / TV kulesi", "Kendi ayakları üzerinde duran verici kulesi.", "Kule gövdesi ve iki yanında dalgalar. Tek ince çizgi olsaydı direk olurdu."),
        t("Radio or television tower", "A free-standing transmitting tower.", "A tower body with waves on both sides. A single thin line would be a mast."),
        LAND
    ) { at(50f, 82f, 2.1f) { path("M-6 0L-3.5 -21H3.5L6 0M-3.5 -21V-26H3.5V-21", BLACK, null, 1.7f); waves(-26f, 3f); landPoint(10f) } }
}

private fun ArtBuilder.waves(y: Float, gap: Float = 0f) {
    for (s in listOf(-1, 1)) for (r in listOf(4.5f, 8.5f)) {
        val x = s * (gap + r * 0.75f); val h = r * 0.75f
        path("M$x ${y - h}Q${x + s * r * 0.55f} $y $x ${y + h}", BLACK, null, 1.6f)
    }
}
