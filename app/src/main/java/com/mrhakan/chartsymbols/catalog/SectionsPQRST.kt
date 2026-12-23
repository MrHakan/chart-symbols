package com.mrhakan.chartsymbols.catalog

import com.mrhakan.chartsymbols.art.Anchor
import com.mrhakan.chartsymbols.art.ArtBuilder
import com.mrhakan.chartsymbols.art.ArtBuilder.Buoy
import com.mrhakan.chartsymbols.art.ArtBuilder.Mark
import com.mrhakan.chartsymbols.art.Cap
import com.mrhakan.chartsymbols.art.Ink.*

/** [count] flashes of [on] seconds, one every [every] seconds, starting at [from]. */
private fun flashes(count: Int, on: Float, every: Float, from: Float = 0f) = List(count) { (from + it * every)..(from + it * every + on) }

private val STEADY = Rhythm("F", 10f, listOf(0f..10f))
private val OCCULTING = Rhythm("Oc.6s", 6f, listOf(0f..4.5f))
private val ISOPHASE = Rhythm("Iso.4s", 4f, listOf(0f..2f))
private val FLASHING = Rhythm("Fl.5s", 5f, listOf(0f..0.6f))
private val GROUP_FLASHING = Rhythm("Fl(3)15s", 15f, flashes(3, 0.7f, 2.4f))
private val LONG_FLASHING = Rhythm("LFl.10s", 10f, listOf(0f..2.2f))
private val QUICK = Rhythm("Q", 1f, listOf(0f..0.4f))
private val VERY_QUICK = Rhythm("VQ", 0.5f, listOf(0f..0.2f))
private val MORSE_A = Rhythm("Mo(A)8s", 8f, listOf(0f..0.5f, 1.2f..2.7f))

/** Timeline of a light: dark band, lit parts cut out, one period marked below. */
private fun ArtBuilder.timeline(rhythm: Rhythm, seconds: Float) {
    val left = 2f; val width = 96f
    text(rhythm.label, 50f, 34f, 22f, bold = true)
    rect(left, 46f, width, 18f, null, DARK)
    var start = 0f
    while (start < seconds) {
        for (span in rhythm.lit) {
            val a = start + span.start; val b = minOf(start + span.endInclusive, seconds)
            if (a < seconds) rect(left + width * a / seconds, 46f, width * (b - a) / seconds, 18f, null, YELLOW)
        }
        start += rhythm.period
    }
    rect(left, 46f, width, 18f, BLACK, null, 1.6f)
    if (rhythm.period < seconds) {
        val end = left + width * rhythm.period / seconds
        path("M$left 70V78M$left 74H${end}M$end 70V78", MAGENTA, null, 2f)
    }
}

internal fun sectionP() = section(Section.P) {
    sym(
        "P1", "light",
        t("Fener", "Işıklı seyir yardımcısı. Tam konumu yıldızın ortasıdır; yanındaki yazı ışığın karakterini, yüksekliğini ve menzilini verir.", "Yıldız mevki, magenta damla ışıktır. Damla, bir yönü göstermez; yazıya yer açacak şekilde çizilir."),
        t("Light", "A lighted aid to navigation. Its exact position is the centre of the star; the text beside it gives character, height and range.", "The star is the position, the magenta flare says “lit”. The flare does not point in a meaningful direction.")
    ) { flare(56f, 58f, -130f, 50f); star(58f, 60f, 13f, w = 2.6f) }
    sym(
        "P2", "lighted-platform",
        t("Işıklı platform", "Üzerinde ışık bulunan açık deniz platformu. Işık genellikle Mo(U) ritmindedir.", "Kare gövde ve magenta damla. Yıldız olsaydı fener olurdu."),
        t("Lighted offshore platform", "An offshore platform carrying a light, usually with the rhythm Mo(U).", "Square body with a flare. With a star it would be a light.")
    ) { flare(52f, 54f, -130f, 48f); rect(46f, 48f, 24f, 24f, BLACK, PAPER, 3f); dot(58f, 60f, 2.8f) }
    sym(
        "P10.1", "light-fixed",
        t("Sabit ışık", "Sürekli yanan ışık. Kıyı ışıkları arasında kolay kaybolur.", "F = Fixed. Hiç sönmüyorsa sabittir."),
        t("Fixed light", "A light that burns steadily. It is easily lost among shore lights.", "F: it never goes out."),
        rhythm = STEADY
    ) { timeline(STEADY, 10f) }
    sym(
        "P10.2", "light-occulting",
        t("Husuflu ışık", "Aydınlık süresi karanlıktan uzun olan ışık: yanar durur, kısa süre söner.", "Oc = Occulting, tutulma. Göz kırpan değil, gözünü yuman ışık."),
        t("Occulting light", "Longer lit than dark: it shines and briefly goes out.", "Oc: it does not flash, it blinks off."),
        rhythm = OCCULTING
    ) { timeline(OCCULTING, 18f) }
    sym(
        "P10.3", "light-isophase",
        t("Eş süreli ışık (izofaz)", "Aydınlık ve karanlık süreleri eşit olan ışık.", "Iso eşit demektir: 2 saniye yanar, 2 saniye söner."),
        t("Isophase light", "Lit and dark for equal lengths of time.", "Iso means equal: two seconds on, two seconds off."),
        rhythm = ISOPHASE
    ) { timeline(ISOPHASE, 16f) }
    sym(
        "P10.4", "light-flashing",
        t("Çakar ışık", "Aydınlık süresi karanlıktan kısa olan ışık. Yazıdaki saniye, bir çakıştan sonrakine kadar geçen süredir.", "Fl = Flashing. Çoğunlukla karanlık, arada bir çakış."),
        t("Flashing light", "Lit for a shorter time than it is dark. The seconds give the time from one flash to the next.", "Fl: mostly dark with a flash now and then."),
        rhythm = FLASHING
    ) { timeline(FLASHING, 17f) }
    sym(
        "P10.4", "light-group-flashing",
        t("Grup çakarlı ışık", "Her periyotta belirli sayıda çakan ışık. Fl(3)15s: 15 saniyede bir üç çakış.", "Parantezdeki sayı çakış sayısıdır, saniye değil."),
        t("Group flashing light", "A set number of flashes in every period. Fl(3)15s: three flashes every 15 seconds.", "The number in brackets counts flashes, not seconds."),
        rhythm = GROUP_FLASHING
    ) { timeline(GROUP_FLASHING, 32f) }
    sym(
        "P10.5", "light-long-flashing",
        t("Uzun çakar ışık", "Çakışı en az 2 saniye süren ışık. Emniyetli su işaretinde LFl.10s olarak görülür.", "L = Long. Çakış 2 saniyeyi geçiyorsa uzun çakardır."),
        t("Long-flashing light", "A flash lasting two seconds or more. Seen as LFl.10s on safe water marks.", "L for long: two seconds or more."),
        rhythm = LONG_FLASHING
    ) { timeline(LONG_FLASHING, 26f) }
    sym(
        "P10.6", "light-quick",
        t("Seri çakar ışık", "Dakikada 50–79 kez çakan ışık. Pratikte saniyede bir çakış.", "Q = Quick. Sürekliyse kuzey kardinal; 3, 6+uzun, 9 ise doğu, güney, batı."),
        t("Quick light", "50 to 79 flashes a minute, in practice about one a second.", "Continuous Q is a north cardinal; 3, 6 plus long and 9 are east, south and west."),
        rhythm = QUICK
    ) { timeline(QUICK, 12f) }
    sym(
        "P10.7", "light-very-quick",
        t("Çok seri çakar ışık", "Dakikada 80–159 kez çakan ışık. Pratikte saniyede iki çakış.", "VQ = Very Quick, Q'nun iki katı hız."),
        t("Very quick light", "80 to 159 flashes a minute, in practice about two a second.", "VQ: twice the pace of Q."),
        rhythm = VERY_QUICK
    ) { timeline(VERY_QUICK, 12f) }
    sym(
        "P10.9", "light-morse",
        t("Mors kodlu ışık", "Mors harfi gönderen ışık. Mo(A) kısa-uzun çakar ve emniyetli su işaretinde kullanılır; Mo(U) platformlardadır.", "Mo ve parantez içinde harf. A = · —"),
        t("Morse code light", "A light sending a Morse letter. Mo(A), short-long, is used on safe water marks; Mo(U) on platforms.", "Mo with a letter in brackets. A is · —"),
        rhythm = MORSE_A
    ) { timeline(MORSE_A, 20f) }
    sym(
        "P16", "light-description",
        t("Tam fener tanımı", "Sırasıyla: karakter ve grup, renkler, periyot, odak yüksekliği, menzil. Örnek: 15 saniyede üç çakış; beyaz, kırmızı, yeşil; 21 metre; 15–11 deniz mili.", "Küçük m metredir ve yüksekliktir, büyük M deniz milidir ve menzildir."),
        t("Full light description", "In order: character and group, colours, period, elevation, range. Here three flashes every 15 seconds; white, red and green; 21 metres; 15 to 11 miles.", "Small m is metres of height, capital M is nautical miles of range.")
    ) {
        flare(22f, 22f, -90f, 26f); star(22f, 24f, 8f, w = 2f)
        text("Fl(3)WRG.15s", 50f, 58f, 16.5f, bold = true); text("21m15-11M", 50f, 78f, 16.5f, bold = true)
    }
    sym(
        "P20", "leading-lights",
        t("Transit fenerleri", "Üst üste getirildiğinde kanalın ortasını veren iki fener. Arkadaki fener daha yüksektedir.", "Kesik çizgide iki ışıklı yıldız, ardından sürekli rota çizgisi."),
        t("Leading lights", "Two lights that mark the channel when kept in line. The rear light is the higher one.", "Two lit stars on a dashed line that becomes a solid track.")
    ) {
        flare(6f, 58f, 0f, 24f); flare(38f, 58f, 0f, 24f)
        line(6f, 58f, 66f, 58f, BLACK, 2.4f, listOf(6f, 3.5f)); line(66f, 58f, 160f, 58f, BLACK, 2.6f)
        star(6f, 58f, 7f, w = 2f); star(38f, 58f, 7f, w = 2f); text("269.3°", 84f, 49f, 15f)
    }
    sym(
        "P40", "sector-light",
        t("Sektör feneri", "Farklı yönlere farklı renk gösteren fener. Beyaz sektör genellikle emniyetli geçişi, kırmızı ve yeşil kanal dışını gösterir. Sektörler denizden bakışa göre hakiki derecedir.", "Yıldızdan yayılan çizgiler arasında W, R, G harfleri."),
        t("Sector light", "A light showing different colours in different directions. White usually marks the safe passage, red and green the edges. Sectors are true bearings from seaward.", "Lines fanning out from the star with the letters W, R, G between them.")
    ) {
        for ((dx, dy) in listOf(104f to -42f, 106f to -13f, 106f to 13f, 104f to 42f)) line(4f, 50f, 4f + dx * 0.98f, 50f + dy * 0.98f, BLACK, 1.8f, listOf(5f, 3f))
        path("M76.3 20.8A78 78 0 0 1 81.4 40.5", GREEN, null, 5f); path("M81.4 40.5A78 78 0 0 1 81.4 59.5", YELLOW, null, 5f); path("M81.4 59.5A78 78 0 0 1 76.3 79.2", RED, null, 5f)
        text("G", 93f, 31f, 14f); text("W", 94f, 55f, 14f); text("R", 93f, 79f, 14f)
        flare(4f, 50f, 0f, 30f); star(4f, 50f, 9f, w = 2.2f)
    }
}

internal fun sectionQ() = section(Section.Q) {
    fun ArtBuilder.letters(s: String, x: Float = 50f) = water(s, x, 97f, 15f)

    sym(
        "Q20", "buoy-conical",
        t("Konik şamandıra", "Su üstündeki gövdesi koni biçimli şamandıra. IALA'da sancak tarafı biçimidir.", "Sivri tepe koni, düz tepe silindir. Sancak = sivri."),
        t("Conical buoy", "A buoy whose visible body is a cone. In the IALA system the starboard-hand shape.", "Pointed top is a cone, flat top is a can. Starboard is the pointed one.")
    ) { buoy(Buoy.CONE, 48f, 70f, 1.9f) }
    sym(
        "Q21", "buoy-can",
        t("Silindir şamandıra", "Üstü düz, silindir gövdeli şamandıra. IALA'da iskele tarafı biçimidir.", "Üstüne bir şey konabilecek kadar düz: iskele = düz."),
        t("Can buoy", "A buoy with a flat-topped cylindrical body. In the IALA system the port-hand shape.", "Flat enough to put a can on: port is the flat one.")
    ) { buoy(Buoy.CAN, 48f, 70f, 1.9f) }
    sym(
        "Q22", "buoy-spherical",
        t("Küresel şamandıra", "Top biçimli şamandıra. Emniyetli su ve özel işaretlerde kullanılır.", "Su çizgisine oturan daire."),
        t("Spherical buoy", "A ball-shaped buoy, used for safe water and special marks.", "A circle sitting on the water line.")
    ) { buoy(Buoy.SPHERE, 50f, 72f, 1.9f) }
    sym(
        "Q23", "buoy-pillar",
        t("Sütun (kule) şamandıra", "Tabanı geniş, üstü kafes kuleli şamandıra. Biçimi taraf söylemez, renge ve üst işarete bakılır.", "Yukarı daralan eğri kenarlı gövde."),
        t("Pillar buoy", "A buoy with a wide base and a tall narrow tower. The shape says nothing about the side; use colour and topmark.", "A body with curved sides narrowing upwards.")
    ) { buoy(Buoy.PILLAR, 46f, 80f, 1.75f) }
    sym(
        "Q24", "buoy-spar",
        t("Gönder şamandıra", "İnce uzun direk biçimli şamandıra. Akıntıda yatar, bu yüzden radarda zayıf görünür.", "Kalın, yatık tek çizgi. Dik duran kalın çizgi ise bikondur."),
        t("Spar buoy", "A slender pole-shaped buoy. It leans in a current and gives a weak radar echo.", "One thick leaning line. A thick upright line is a beacon.")
    ) { buoy(Buoy.SPAR, 45f, 80f, 1.75f) }
    sym(
        "Q25", "buoy-barrel",
        t("Varil şamandıra", "Yatık varil biçimli şamandıra.", "Yarım daire içinde bir çizgi. Küresel şamandırada çizgi yoktur."),
        t("Barrel buoy", "A buoy shaped like a barrel lying on its side.", "A half circle with a line across it. A spherical buoy has no line.")
    ) { buoy(Buoy.BARREL, 50f, 68f, 2f) }
    sym(
        "Q26", "superbuoy",
        t("Süper şamandıra", "Çapı 5 metreden büyük dev şamandıra: LANBY, meteoroloji ya da yükleme şamandırası. Çarpılırsa gemiye zarar verir.", "Yayvan yamuk gövde. Üstünde halka varsa bağlama içindir."),
        t("Superbuoy", "A very large buoy, over 5 metres across: LANBY, data or loading buoy. A collision would damage the ship.", "A low trapezoid body. A ring on top means it is for mooring.")
    ) { buoy(Buoy.SUPER, 50f, 62f, 2f) }
    sym(
        "Q32", "light-vessel",
        t("Fener gemisi", "Fener taşıyan demirli gemi. Yerinde durur, seyir yapmaz.", "Gemi gövdesi, direkler ve magenta damla. Denizaltı ya da tankerde direk olmaz."),
        t("Light vessel", "An anchored vessel carrying a light. It stays in position.", "A ship's hull with masts and a flare.")
    ) {
        flare(48f, 66f, 140f, 34f)
        at(50f, 64f, 1.7f) {
            path("M-17 -3L-14 0H14L17 -3V-8H-17Z", BLACK, PAPER, 1.8f); base(23f, w = 1.8f)
            for (x in listOf(-11f, 0f, 11f)) line(x, -8f, x, if (x == 0f) -23f else -17f, BLACK, 1.8f)
            asterisk(0f, -25f, 4f, 1.5f)
        }
    }
    sym(
        "Q40", "mooring-buoy",
        t("Bağlama şamandırası", "Gemilerin demir atmadan bağlandığı şamandıra.", "Gövdenin tepesindeki küçük halka, halatın bağlandığı yerdir."),
        t("Mooring buoy", "A buoy ships make fast to instead of anchoring.", "The small ring on top is where the line goes.")
    ) { buoy(Buoy.BARREL, 50f, 70f, 1.9f, full = true); circle(50f, 38f, 5f, BLACK, PAPER, 3f) }
    sym(
        "Q80", "beacon",
        t("Bikon (sabit işaret)", "Dibe ya da karaya sabitlenmiş, ışıksız seyir işareti. Yeri değişmez, kerteriz alınabilir.", "Dimdik kalın çubuk. Yatık olan şamandıradır: yüzen her şey eğik çizilir."),
        t("Beacon", "An unlit mark fixed to the bottom or the shore. It does not move, so you can take bearings of it.", "A thick bar standing upright. If it leans it is a buoy: anything afloat is drawn leaning.")
    ) { beacon(50f, 80f, 1.9f) }
    sym(
        "Q90", "stake",
        t("Kazık işaret", "Küçük ve sığ kanalları belirten ince kazık. Kayabilir, yerine güvenme.", "İnce dik çizgi ve kısa taban; daire yok."),
        t("Stake, pole", "A thin pole marking minor shallow channels. It may be out of position.", "A thin upright line on a short base, without a circle."),
        FORESHORE
    ) { line(50f, 22f, 50f, 78f, BLACK, 3.4f); line(37f, 78f, 63f, 78f, BLACK, 3.4f) }
    sym(
        "Q100", "cairn",
        t("Taş yığını işaret", "Kıyıya işaret olarak dizilmiş taş yığını.", "Üst üste üç küçük daire: iki altta, bir üstte."),
        t("Cairn", "A pile of stones built as a mark on shore.", "Three small circles stacked: two below, one on top."),
        LAND
    ) { circle(36f, 62f, 12f, BLACK, null, 3.2f); circle(64f, 62f, 12f, BLACK, null, 3.2f); circle(50f, 39f, 12f, BLACK, null, 3.2f); line(18f, 75f, 82f, 75f, BLACK, 3.2f) }
    sym(
        "Q110", "beacon-tower",
        t("Bikon kulesi", "Kâgir ya da beton, sabit işaret kulesi. Radarda iyi görünür.", "Yukarı daralan dik gövde ve üst işaret. Karadaki kuleden farkı renk harfleridir."),
        t("Beacon tower", "A fixed mark built of masonry or concrete. It gives a good radar echo.", "An upright tapering body with a topmark. Colour letters below tell it from a tower on land.")
    ) { at(50f, 78f, 1.8f) { path("M-9 0L-6 -21H6L9 0", BLACK, null, 2f); base(15f, w = 1.8f); rect(-4.5f, -35f, 9f, 10f, BLACK, null, 1.8f); line(0f, -21f, 0f, -25f, BLACK, 1.8f) }; text("R", 50f, 98f, 15f) }

    val red = Rhythm("Fl.R.3s", 3f, listOf(0f..0.6f), Lamp.RED)
    val green = Rhythm("Fl.G.3s", 3f, listOf(0f..0.6f), Lamp.GREEN)
    sym(
        "Q130.1", "lateral-port-a",
        t("İskele yan şamandırası, Bölge A", "Limana girerken iskelende bırakılır. Kırmızı, silindir, üst işareti silindir. Türkiye ve Avrupa Bölge A'dadır.", "R harfi ve düz tepe. Bölge A: girişte kırmızı iskelede."),
        t("Port-hand buoy, Region A", "Leave it to port when entering. Red, can-shaped, can topmark. Europe and Türkiye are in Region A.", "Letter R and a flat top. In Region A red is to port when entering."),
        rhythm = red
    ) { buoy(Buoy.CAN, 46f, 74f, 1.75f, topmarks = listOf(Mark.BOX)); letters("R", 46f) }
    sym(
        "Q130.1", "lateral-starboard-a",
        t("Sancak yan şamandırası, Bölge A", "Limana girerken sancağında bırakılır. Yeşil, konik, üst işareti yukarı bakan koni.", "G harfi ve dolu koni. Yeşil haritada siyah dolgu ile basılır."),
        t("Starboard-hand buoy, Region A", "Leave it to starboard when entering. Green, conical, cone topmark pointing up.", "Letter G and a filled cone. Green is printed as solid black on the chart."),
        rhythm = green
    ) { buoy(Buoy.CONE, 44f, 78f, 1.7f, full = true, topmarks = listOf(Mark.CONE_UP)); letters("G", 44f) }
    sym(
        "Q130.1", "lateral-port-b",
        t("İskele yan şamandırası, Bölge B", "Amerika kıtası, Japonya, Kore ve Filipinler'de limana girerken iskelede bırakılır. Biçim aynı, renk yeşildir.", "Düz tepe ama G harfi: biçim iskele der, renk Bölge B der."),
        t("Port-hand buoy, Region B", "In the Americas, Japan, Korea and the Philippines leave it to port when entering. Same shape, but green.", "Flat top with the letter G: the shape says port, the colour says Region B."),
        rhythm = green
    ) { buoy(Buoy.CAN, 46f, 74f, 1.75f, full = true, topmarks = listOf(Mark.BOX_FULL)); letters("G", 46f) }
    sym(
        "Q130.1", "lateral-starboard-b",
        t("Sancak yan şamandırası, Bölge B", "Bölge B'de limana girerken sancakta bırakılır. Biçim koni, renk kırmızıdır.", "Red Right Returning: Bölge B'de dönüşte kırmızı sağda."),
        t("Starboard-hand buoy, Region B", "In Region B leave it to starboard when entering. Cone-shaped and red.", "Red right returning: in Region B red is on the right when you come home."),
        rhythm = red
    ) { buoy(Buoy.CONE, 44f, 78f, 1.7f, topmarks = listOf(Mark.CONE_OPEN)); letters("R", 44f) }
    sym(
        "Q130.2", "buoyage-direction",
        t("Şamandıralama yönü", "Lateral şamandıraların sancak ve iskelesinin hangi yöne göre olduğunu gösterir. Yalnız belirsiz yerlerde çizilir.", "Kalın ok ve ucunun iki yanında iki daire: şamandıra çifti arasından geçiş."),
        t("Direction of buoyage", "Shows the direction in which port and starboard of lateral marks are reckoned. Charted only where it is not obvious.", "A broad arrow with a circle on each side of its tip: passing between a pair of buoys.")
    ) {
        path("M50 24L80 58H65V80H35V58H20Z", MAGENTA, null, 3f); circle(22f, 28f, 7f, MAGENTA, null, 3f); circle(78f, 28f, 7f, MAGENTA, null, 3f)
    }
    val cardinal = { label: String, period: Float, lit: List<ClosedFloatingPointRange<Float>> -> Rhythm(label, period, lit) }
    sym(
        "Q130.3", "cardinal-north",
        t("Kuzey kardinal", "Emniyetli su kuzeyindedir: işaretin kuzeyinden geç. Üstü siyah altı sarı (BY). Işığı sürekli Q ya da VQ.", "İki koni de yukarı, kuzeye bakar. Siyah renk konilerin ucunu izler: üstte."),
        t("North cardinal", "Safe water lies to the north: pass north of it. Black over yellow (BY). Light: continuous Q or VQ.", "Both cones point up, to the north. Black follows the points: on top."),
        rhythm = QUICK
    ) { buoy(Buoy.PILLAR, 42f, 84f, 1.42f, topmarks = listOf(Mark.CONE_UP, Mark.CONE_UP)); water("BY", 42f, 101f, 14f) }
    sym(
        "Q130.3", "cardinal-east",
        t("Doğu kardinal", "Emniyetli su doğusundadır: doğusundan geç. Siyah, ortası sarı bantlı (BYB). Işığı 3 çakış: Q(3)10s.", "Koniler taban tabana, yumurtaya benzer. Saat 3 yönü, 3 çakış."),
        t("East cardinal", "Safe water lies to the east: pass east of it. Black with a yellow band (BYB). Light: three flashes, Q(3)10s.", "Cones base to base, egg-shaped. Three o'clock, three flashes."),
        rhythm = cardinal("Q(3)10s", 10f, flashes(3, 0.4f, 1f))
    ) { buoy(Buoy.PILLAR, 42f, 84f, 1.42f, topmarks = listOf(Mark.CONE_DOWN, Mark.CONE_UP)); water("BYB", 42f, 101f, 14f) }
    sym(
        "Q130.3", "cardinal-south",
        t("Güney kardinal", "Emniyetli su güneyindedir: güneyinden geç. Üstü sarı altı siyah (YB). Işığı 6 kısa 1 uzun: Q(6)+LFl.15s.", "İki koni de aşağı, güneye bakar. Saat 6 yönü, 6 çakış ve bir uzun."),
        t("South cardinal", "Safe water lies to the south: pass south of it. Yellow over black (YB). Light: six quick and one long, Q(6)+LFl.15s.", "Both cones point down, to the south. Six o'clock, six flashes plus a long one."),
        rhythm = cardinal("Q(6)+LFl.15s", 15f, flashes(6, 0.4f, 1f) + listOf(6.6f..8.8f))
    ) { buoy(Buoy.PILLAR, 42f, 84f, 1.42f, topmarks = listOf(Mark.CONE_DOWN, Mark.CONE_DOWN)); water("YB", 42f, 101f, 14f) }
    sym(
        "Q130.3", "cardinal-west",
        t("Batı kardinal", "Emniyetli su batısındadır: batısından geç. Sarı, ortası siyah bantlı (YBY). Işığı 9 çakış: Q(9)15s.", "Koniler uç uca, kum saati ya da yan yatmış W. Saat 9 yönü, 9 çakış."),
        t("West cardinal", "Safe water lies to the west: pass west of it. Yellow with a black band (YBY). Light: nine flashes, Q(9)15s.", "Cones point to point, like a wineglass. Nine o'clock, nine flashes."),
        rhythm = cardinal("Q(9)15s", 15f, flashes(9, 0.4f, 1f))
    ) { buoy(Buoy.PILLAR, 42f, 84f, 1.42f, topmarks = listOf(Mark.CONE_UP, Mark.CONE_DOWN)); water("YBY", 42f, 101f, 14f) }
    sym(
        "Q130.4", "isolated-danger",
        t("İzole tehlike işareti", "Küçük bir tehlikenin tam üzerindedir, çevresinde emniyetli su vardır. Siyah, kırmızı bantlı (BRB). Işığı Fl(2).", "İki siyah küre, iki çakış. Üstüne gitme, etrafından dolaş."),
        t("Isolated danger mark", "Stands on a small danger with navigable water all round. Black with red bands (BRB). Light: Fl(2).", "Two black balls, two flashes. Do not head for it, go round it."),
        rhythm = Rhythm("Fl(2)5s", 5f, flashes(2, 0.5f, 1.3f))
    ) { buoy(Buoy.PILLAR, 42f, 84f, 1.42f, topmarks = listOf(Mark.BALL, Mark.BALL)); water("BRB", 42f, 101f, 14f) }
    sym(
        "Q130.5", "safe-water",
        t("Emniyetli su işareti", "Çevresinde her yönde emniyetli su vardır; kanal ortası ya da kara yaklaşması işaretidir. Kırmızı beyaz dikey çizgili (RW). Işığı Iso, Oc, LFl.10s ya da Mo(A).", "Tek küre ve dikey çizgiler. Diğer işaretlerde bantlar yataydır."),
        t("Safe water mark", "Navigable water all round: a mid-channel or landfall mark. Red and white vertical stripes (RW). Light: Iso, Oc, LFl.10s or Mo(A).", "One ball and vertical stripes. All other marks have horizontal bands."),
        rhythm = LONG_FLASHING
    ) { buoy(Buoy.PILLAR, 44f, 80f, 1.5f, topmarks = listOf(Mark.RING), stripes = true); water("RW", 44f, 98f, 14f) }
    sym(
        "Q130.6", "special-mark",
        t("Özel işaret", "Seyre yardım için değil, özel bir alanı ya da tesisi belirtmek içindir: boru hattı, atış sahası, ODAS gibi. Sarı (Y), ışığı sarı.", "X biçimli üst işaret ve Y harfi. Neyi işaretlediğini haritadan oku."),
        t("Special mark", "Not primarily for navigation; it marks a special area or feature such as a pipeline, a firing range or an ODAS buoy. Yellow (Y), yellow light.", "X topmark and the letter Y. The chart tells you what it marks."),
        rhythm = Rhythm("Fl.Y.5s", 5f, listOf(0f..0.7f), Lamp.YELLOW)
    ) { buoy(Buoy.SPHERE, 46f, 78f, 1.7f, topmarks = listOf(Mark.X)); letters("Y", 46f) }
    sym(
        "Q130.7", "new-danger",
        t("Yeni tehlike işareti", "Yeni bir batığı ya da haritaya henüz işlenmemiş tehlikeyi gösterir. Mavi sarı dikey çizgili, ışığı mavi ve sarı dönüşümlü.", "Dik artı biçimli üst işaret ve BuY harfleri. Haritanda yoksa şaşırma: yeni."),
        t("New danger mark", "Marks a new wreck or a danger not yet on charts. Blue and yellow vertical stripes, alternating blue and yellow light.", "Upright cross topmark and the letters BuY. If it is not on your chart, that is the point.")
    ) { buoy(Buoy.PILLAR, 44f, 80f, 1.5f, topmarks = listOf(Mark.CROSS), stripes = true); water("BuY", 44f, 98f, 14f) }
}

internal fun sectionR() = section(Section.R) {
    sym(
        "R1", "fog-signal",
        t("Sis işareti", "Sis düdüğü, çan ya da korna bulunan mevki. Türü yanında yazar: Horn, Siren, Bell, Whis. Sesin yönü ve uzaklığı siste yanıltıcıdır.", "Noktadan yayılan magenta ses dalgaları."),
        t("Fog signal", "A position with a horn, siren, bell or whistle; the type is written beside it. In fog, sound is misleading in direction and distance.", "Magenta sound waves spreading from the position.")
    ) {
        fixedPoint(72f, 32f, 9f)
        for (r in listOf(24f, 36f, 48f)) { val k = r * 0.32f; val m = r * 0.95f; path("M${72 - m} ${32 + k}A$r $r 0 0 0 ${72 - k} ${32 + m}", MAGENTA, null, 5f) }
    }
}

internal fun sectionS() = section(Section.S) {
    fun ArtBuilder.radio(label: String, size: Float = 21f, center: com.mrhakan.chartsymbols.art.Ink = BLACK) {
        circle(26f, 50f, 24f, MAGENTA, null, 3f); fixedPoint(26f, 50f, 6f, center); text(label, 56f, 57f, size, MAGENTA, bold = true, anchor = Anchor.START)
    }
    sym(
        "S1", "coast-radar",
        t("Kıyı radar istasyonu", "İstek üzerine mesafe ve kerteriz bilgisi verebilen kıyı radarı.", "Magenta daire ve Ra."),
        t("Coast radar station", "A shore radar that can give you range and bearing on request.", "Magenta circle and Ra.")
    ) { radio("Ra", 26f) }
    sym(
        "S3", "racon",
        t("Racon", "Gemi radarına mors harfiyle yanıt veren radar vericisi. Radar ekranında mevkiden dışarı doğru mors işareti görürsün.", "Magenta daire ve Racon; parantezdeki harf ekranda göreceğin mors kodudur."),
        t("Racon", "A radar beacon that answers your radar with a Morse letter, painted outward from its position on the screen.", "Magenta circle with Racon; the letter in brackets is the code you will see.")
    ) {
        circle(26f, 50f, 24f, MAGENTA, null, 3f); fixedPoint(26f, 50f, 6f)
        text("Racon", 56f, 48f, 18f, MAGENTA, bold = true, anchor = Anchor.START); text("(Z)", 56f, 68f, 18f, MAGENTA, bold = true, anchor = Anchor.START)
    }
    sym(
        "S4", "radar-reflector",
        t("Radar reflektörü", "Radar yansımasını artıran donanım. Yüzen işaretlerde çoğu zaman ayrıca gösterilmez.", "Siyah ışınlı yay reflektördür; aynısı magenta ise radarda belirgin nesnedir."),
        t("Radar reflector", "A device that strengthens the radar echo. On floating marks it is usually not charted.", "Black rays: a reflector was fitted. Magenta rays: the object is conspicuous by itself.")
    ) { radarRays(50f, 54f, 2.2f, BLACK) }
    sym(
        "S5", "radar-conspicuous",
        t("Radarda belirgin nesne", "Reflektörü olmasa da radarda güçlü eko veren nesne. Radar mevkii için idealdir.", "Magenta ışınlı yay. Siyahı reflektördür."),
        t("Radar-conspicuous feature", "An object that gives a strong echo without a reflector. Ideal for a radar fix.", "Magenta rays. Black rays are a reflector.")
    ) { radarRays(50f, 54f, 2.2f, MAGENTA) }
    sym(
        "S17", "ais-transmitter",
        t("AIS yayını yapan işaret", "AIS mesajı yayınlayan gerçek bir işaret. Hem gözle hem AIS ekranında görülür.", "Merkez noktası siyah: işaret gerçekten orada."),
        t("AIS transmitter", "A real mark that transmits AIS messages. You can see it by eye and on the AIS display.", "The centre point is black: something is really there.")
    ) { radio("AIS", 24f) }
    sym(
        "S18", "virtual-ais",
        t("Sanal AIS işareti", "Yalnızca AIS yayınında var olan seyir yardımcısı. Gözle baktığında orada hiçbir şey yoktur.", "V-AIS yazısı ve magenta merkez: işaret sanal."),
        t("Virtual AIS aid", "An aid that exists only in the AIS transmission. Look out of the window and nothing is there.", "V-AIS and a magenta centre: the mark is virtual.")
    ) { radio("V-AIS", 18f, MAGENTA) }
    sym(
        "S51", "dgps-station",
        t("DGPS düzeltme istasyonu", "GPS mevkiine düzeltme yayınlayan istasyon. Birçok ülke bu hizmeti kapattı, ilanlardan kontrol et.", "Magenta daire ve DGPS."),
        t("DGPS station", "A station broadcasting corrections to GPS positions. Many countries have closed the service, so check the notices.", "Magenta circle and DGPS.")
    ) { radio("DGPS", 18f) }
}

internal fun sectionT() = section(Section.T) {
    fun ArtBuilder.pilot(x: Float) { circle(x, 50f, 24f, MAGENTA, null, 3f); fill("M$x 31L${x + 8} 50L$x 69L${x - 8} 50Z", MAGENTA) }
    fun ArtBuilder.rescue(x: Float, y: Float, s: Float) = at(x, y, s) { fill("M0 -15L6 0L0 15L-6 0Z", BLACK); line(-13f, 0f, 13f, 0f, BLACK, 3f) }
    sym(
        "T1.1", "pilot-boarding",
        t("Kılavuz kaptan alma yeri", "Kılavuzun gemiye bindiği ya da indiği mevki. VHF kanalı ve ETA kuralları kılavuz kitaplardadır.", "Magenta daire içinde dolu eşkenar dörtgen."),
        t("Pilot boarding place", "Where the pilot boards or leaves the ship. VHF channel and ETA rules are in the sailing directions.", "A filled diamond inside a magenta circle.")
    ) { pilot(50f) }
    sym(
        "T1.4", "pilot-helicopter",
        t("Helikopterle kılavuz transferi", "Kılavuzun helikopterle indirildiği ya da alındığı mevki. Güverte hazırlığı gerekir.", "Kılavuz sembolünün yanında H."),
        t("Pilot transfer by helicopter", "Pilots are transferred by helicopter here. The deck has to be prepared.", "An H beside the pilot symbol.")
    ) { pilot(34f); water("H", 78f, 61f, 32f, MAGENTA) }
    sym(
        "T10", "coast-guard",
        t("Sahil güvenlik istasyonu", "Sahil güvenlik birliğinin bulunduğu yer.", "Bayrak direği ve CG."),
        t("Coast guard station", "The location of a coast guard station.", "A flagstaff and CG."),
        LAND
    ) { at(30f, 76f, 1.8f) { line(0f, -3f, 0f, -30f, BLACK, 2f); rect(0f, -30f, 9f, 8f, BLACK, null, 2f); line(-8f, 0f, -2.6f, 0f, BLACK, 2f); line(2.6f, 0f, 8f, 0f, BLACK, 2f); circle(0f, 0f, 2.6f, BLACK, null, 1.8f) }; text("CG", 70f, 66f, 27f) }
    sym(
        "T12", "rescue-station",
        t("Kurtarma istasyonu", "Cankurtaran botu ya da kurtarma ekipmanı bulunan istasyon.", "Siyah dolu dörtgen ve ortasından geçen yatay çizgi. Magenta olanı ve dairelisi kılavuzdur."),
        t("Rescue station, lifeboat station", "A station with a lifeboat or rescue equipment.", "A solid black diamond with a horizontal bar. Magenta and circled is the pilot."),
        LAND
    ) { rescue(50f, 50f, 2f) }
    sym(
        "T20", "signal-station",
        t("İşaret istasyonu", "Gemilere liman giriş, trafik ya da hava işareti veren istasyon.", "Mevki dairesi ve SS (Signal Station)."),
        t("Signal station", "A station that shows port entry, traffic or weather signals to ships.", "A position circle and SS."),
        LAND
    ) { fixedPoint(28f, 50f, 9f); text("SS", 65f, 60f, 30f) }
}
