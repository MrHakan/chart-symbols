package com.mrhakan.chartsymbols.catalog

import com.mrhakan.chartsymbols.art.Anchor
import com.mrhakan.chartsymbols.art.ArtBuilder
import com.mrhakan.chartsymbols.art.Cap
import com.mrhakan.chartsymbols.art.Ink.*

internal fun sectionF() = section(Section.F) {
    sym(
        "F4", "breakwater",
        t("Dalgakıran", "Limanı dalgadan koruyan yapı. Eteğindeki taşlar gelgitle örtülebilir, başına yakın dönme.", "Kıyıdan uzanan kara tonlu kol; yanaşma için değil, koruma içindir."),
        t("Breakwater", "A structure sheltering the harbour from waves. Loose stones at its foot may cover, so do not cut its head short.", "An arm of land tint reaching out from the coast; it protects, it is not for berthing."),
        SHALLOW
    ) {
        behind { coastLeft(8f) }
        path("M7 66L44 46H86A8 8 0 0 1 86 62H48L9 84", BLACK, FORESHORE, 1.6f)
        path("M8 71L46 51H86V57H47L9 78Z", BLACK, LAND, 1.8f)
        for (i in 0..7) line(50f + i * 4.6f, 47f, 51f + i * 4.6f, 50f, BLACK, 1.4f)
        for (i in 0..7) line(50f + i * 4.6f, 61f, 51f + i * 4.6f, 58f, BLACK, 1.4f)
    }
    sym(
        "F10", "fishing-harbour",
        t("Balıkçı limanı", "Balıkçı teknelerinin kullandığı liman. Girişte ağ ve küçük tekne trafiği bekle.", "Magenta daire içinde balık: balığın evi."),
        t("Fishing harbour", "A harbour used by fishing vessels. Expect nets and small craft at the entrance.", "A fish inside a magenta circle: where the fishing boats live.")
    ) { circle(50f, 50f, 32f, MAGENTA, null, 3f); fish(50f, 50f, 1.2f, MAGENTA, MAGENTA) }
    sym(
        "F11", "marina",
        t("Marina / tekne limanı", "Yatlar ve küçük tekneler için tesisli liman.", "Daire içinde yelkenli. Dairesiz yelkenli, tesisi olmayan yat bağlama yeridir."),
        t("Marina, boat harbour", "A harbour with facilities for yachts and small craft.", "A sailing boat inside a circle. Without the circle it is a yacht berth without facilities.")
    ) {
        circle(50f, 50f, 32f, MAGENTA, null, 3f)
        fill("M48 24V60H30C38 50 45 40 48 24ZM52 30C54 42 60 52 68 60H52ZM28 64H72C68 71 62 74 56 74H42C36 74 31 71 28 64Z", MAGENTA)
    }
    sym(
        "F13", "quay",
        t("Rıhtım", "Gemilerin boylu boyunca yanaştığı kıyı yapısı. Kıyı burada düz ve köşeli çizilir.", "Doğal kıyı kıvrılır, rıhtım cetvelle çizilmiş gibi düzdür."),
        t("Quay, wharf", "A shore structure where ships berth alongside. The coastline is drawn straight and square here.", "Natural coast curves; a quay looks drawn with a ruler."),
        SHALLOW
    ) {
        val d = "M-70 14L22 46L28 30L78 48L70 66L170 100"
        behind { fill("${d}V-80H-70Z".replace("L170 100V", "L170 100V"), LAND) }
        path(d, BLACK, null, 2f)
        path("M28 30L78 48", BLACK, null, 5f)
    }
    sym(
        "F14", "pier",
        t("İskele", "Kıyıdan denize uzanan, gemilerin iki yanına yanaşabildiği dar yapı.", "Denize dik giren ince kol. Kıyıya paralel olsaydı rıhtım olurdu."),
        t("Pier, jetty", "A narrow structure reaching out from the shore, with berths on either side.", "A thin arm at right angles to the coast. Parallel to the coast it would be a quay."),
        SHALLOW
    ) {
        behind { coastLeft(22f) }
        rect(24f, 46f, 60f, 9f, BLACK, LAND, 2f)
        rect(80f, 32f, 9f, 37f, BLACK, LAND, 2f)
    }
    sym(
        "F19", "berth-number",
        t("Rıhtım / yanaşma yeri numarası", "Yanaşma yerinin harf ya da numarası. Liman kontrolün telsizde söylediği isim budur.", "Magenta daire içinde numara. Çapalı olanı demir yeri numarasıdır."),
        t("Designation of berth", "The letter or number of a berth, the name port control uses on VHF.", "A number in a magenta circle. With an anchor it is an anchor berth.")
    ) { circle(50f, 50f, 27f, MAGENTA, null, 3f); text("4", 50f, 61f, 32f, MAGENTA) }
    sym(
        "F20", "dolphin",
        t("Dolfen", "Bağlama ya da dayanma için denizde tek başına duran kazık grubu veya beton blok.", "Su içinde tek küçük kare ve Dn kısaltması."),
        t("Dolphin", "A free-standing cluster of piles or a concrete block used for mooring or for ships to lie against.", "A single small square in the water, labelled Dn."),
        SHALLOW
    ) { rect(24f, 42f, 15f, 15f, BLACK, LAND, 2.6f); text("Dn", 50f, 58f, 23f, anchor = Anchor.START) }
    sym(
        "F22", "pile",
        t("Kazık / direk", "Suda duran küçük tek kazık ya da direk. Gece görünmez, küçük tekne için tehlikelidir.", "Tek siyah nokta: harita üzerinde en kolay gözden kaçan sembol."),
        t("Minor post or pile", "A small single post or pile standing in the water. Invisible at night and dangerous to small craft.", "One black dot: the easiest symbol on the chart to miss."),
        SHALLOW
    ) { dot(50f, 50f, 5.5f) }
    sym(
        "F25", "dry-dock",
        t("Kuru havuz", "Kapısı kapatılıp suyu boşaltılan, gemilerin bakım gördüğü havuz.", "Karanın içine giren tekne biçimli havuz kara tonundadır, çünkü içi kurutulur. Sulu olsaydı mavi olurdu."),
        t("Dry dock, graving dock", "A basin that is closed and pumped out so ships can be repaired.", "A ship-shaped basin cut into the land, filled with land tint because it is dry inside."),
        SHALLOW
    ) {
        behind { fill("M22 -60H180V170H22Z", LAND); path("M22 -60V38M22 62V170", BLACK, null, 2f) }
        path("M22 38H36V28H78L90 42V58L78 72H36V62H22", BLACK, null, 2f)
        path("M26 38V62M31 38V62", BLACK, null, 2.4f)
    }
    sym(
        "F26", "floating-dock",
        t("Yüzer havuz", "Suya batıp çıkarak gemiyi kaldıran yüzer yapı.", "Kıyıya bağlı değil, denizin ortasında köşeleri kırık uzun kutu. İki uzun kenarı kalın çizilir."),
        t("Floating dock", "A floating structure that submerges to lift ships out of the water.", "Not joined to the shore: a long box with cut corners, its long sides drawn heavy."),
        SHALLOW
    ) {
        path("M10 44L20 34H80L90 44V56L80 66H20L10 56Z", BLACK, LAND, 2f)
        line(20f, 36f, 80f, 36f, BLACK, 5f); line(20f, 64f, 80f, 64f, BLACK, 5f)
    }
    sym(
        "F41", "lock",
        t("Eklüz (gemi havuzu)", "İki su seviyesi arasında gemi geçiren kapılı havuz.", "Kanalın içindeki ok uçları kapıdır ve yüksek su tarafını gösterir."),
        t("Lock", "A gated chamber that moves ships between two water levels.", "The arrowheads inside the channel are the gates and point to the higher water."),
        SHALLOW
    ) {
        behind {
            fill("M-80 -60H200V36H-80Z", LAND); fill("M-80 64H200V170H-80Z", LAND)
            path("M-80 36H200M-80 64H200", BLACK, null, 2f)
        }
        path("M34 36L20 50L34 64M80 36L66 50L80 64", BLACK, null, 3f)
        water("Lock", 50f, 28f, 14f)
    }
}

internal fun sectionH() = section(Section.H) {
    sym(
        "H40", "flood-stream",
        t("Met akıntısı (gelen gelgit)", "Su yükselirken akan gelgit akıntısının yönü. Üzerindeki değer siziji (spring) ortalama hızıdır.", "Tüylü ok met: su gelirken tüylenir. Tüysüz ok cezirdir."),
        t("Flood tide stream", "Direction of the tidal stream while the water rises. The figure is the mean spring rate.", "Feathered arrow: flood. No feathers: ebb.")
    ) {
        line(12f, 56f, 88f, 56f, BLACK, 2.4f); arrowHead(88f, 56f, 0f, 9f, w = 2.4f)
        for (i in 0..5) line(12f + i * 4.6f, 56f, 8f + i * 4.6f, 64f, BLACK, 2f)
        water("3.0 kn", 50f, 45f, 17f)
    }
    sym(
        "H41", "ebb-stream",
        t("Cezir akıntısı (giden gelgit)", "Su alçalırken akan gelgit akıntısının yönü ve siziji ortalama hızı.", "Tüysüz sade ok. Cezir çoğu nehir ağzında metten kuvvetlidir."),
        t("Ebb tide stream", "Direction of the tidal stream while the water falls, with the mean spring rate.", "A plain arrow without feathers. In many estuaries the ebb runs stronger than the flood.")
    ) {
        line(12f, 56f, 88f, 56f, BLACK, 2.4f); arrowHead(88f, 56f, 0f, 9f, w = 2.4f)
        water("2.8 kn", 50f, 45f, 17f)
    }
    sym(
        "H42", "current",
        t("Dar sularda akıntı", "Gelgitten bağımsız, sürekli akıntı. İstanbul Boğazı'ndaki yüzey akıntısı gibi.", "Kuyruğunda sıra sıra ok tüyleri var. Metteki tüyler tek yanlıdır, buradakiler iki yanlı."),
        t("Current in restricted waters", "A steady current not caused by the tide, like the surface current in the Istanbul Strait.", "Chevrons on the tail, on both sides of the shaft. Flood feathers are on one side only.")
    ) {
        line(10f, 50f, 90f, 50f, BLACK, 2.4f); arrowHead(90f, 50f, 0f, 9f, w = 2.4f)
        for (i in 0..5) arrowHead(17f + i * 6f, 50f, 0f, 6.5f, w = 2f)
    }
    sym(
        "H43", "ocean-current",
        t("Okyanus akıntısı", "Açık deniz akıntısı. Hızı ve geçerli olduğu mevsim yazılabilir.", "Dalgalı gövdeli ok. Düz gövde dar sulardaki akıntıdır."),
        t("Ocean current", "A current of the open sea. Its rate and season may be given.", "An arrow with a wavy shaft. A straight shaft is a current in restricted waters.")
    ) {
        path("M10 56Q15.5 49 21 56T32 56T43 56T54 56T65 56T76 56L88 53", BLACK, null, 2.4f)
        arrowHead(90f, 52.5f, -14f, 9f, w = 2.4f)
        water("2.5–4.5 kn", 50f, 40f, 14f); water("Jan–Mar", 48f, 76f, 14f)
    }
    sym(
        "H44", "overfalls",
        t("Akıntı çırpıntısı (overfalls)", "Kuvvetli akıntının sığlık ya da burunla karşılaştığı yerde oluşan dik ve karışık deniz.", "İkişer sıra kısa dalgacık. Spiraller ise girdaptır."),
        t("Overfalls, tide rips, races", "Steep confused sea where a strong stream meets a shoal or a headland.", "Pairs of short wavelets. Spirals are eddies.")
    ) {
        for ((x, y) in listOf(30f to 30f, 68f to 42f, 32f to 58f, 70f to 72f)) for (row in 0..1)
            path("M${x - 17} ${y + row * 7f}q4.2 5 8.5 0q4.2 5 8.5 0q4.2 5 8.5 0q4.2 5 8.5 0", BLACK, null, 2f)
    }
    sym(
        "H45", "eddies",
        t("Girdaplar", "Dönen su. Küçük teknenin rotasını bozar, dümen dinlemesini zorlaştırır.", "Küçük spiraller: suyun çizdiği yol."),
        t("Eddies", "Rotating water. It throws small vessels off course and makes steering hard.", "Small spirals: the path the water takes.")
    ) {
        for ((x, y) in listOf(28f to 34f, 64f to 30f, 46f to 56f, 78f to 60f, 24f to 74f, 62f to 78f))
            path("M$x ${y}c1.5 -2.5 5 -1 4.5 2c-0.6 4 -6.5 4.5 -8.5 1c-2.4 -5 1.5 -10.5 7 -10c7 0.6 10 8 7 13", BLACK, null, 2f)
    }
    sym(
        "H46", "tidal-diamond",
        t("Gelgit akıntısı ölçüm noktası", "Haritanın kenarındaki akıntı tablosunun ait olduğu mevki. Harf, tablodaki sütunu gösterir.", "Eşkenar dörtgen akıntı tablosudur. Kare olanı gelgit yüksekliği tablosudur."),
        t("Tidal diamond", "The position a tidal stream table on the chart refers to. The letter gives the column in the table.", "A diamond is for tidal streams. A square is for tide levels.")
    ) { path("M50 18L82 50L50 82L18 50Z", MAGENTA, null, 3f); text("A", 50f, 61f, 30f, MAGENTA) }
    sym(
        "H47", "tidal-levels",
        t("Gelgit yüksekliği verilen mevki", "Açıkta, gelgit seviyeleri haritada tablo hâlinde verilen nokta.", "Kare içinde küçük harf: yükseklik. Dörtgen içinde büyük harf: akıntı."),
        t("Offshore position with tidal levels", "A point offshore for which tide levels are tabulated on the chart.", "Small letter in a square: levels. Capital in a diamond: streams.")
    ) { rect(26f, 26f, 48f, 48f, MAGENTA, null, 3f); text("a", 50f, 60f, 32f, MAGENTA) }
}

internal fun sectionI() = section(Section.I) {
    sym(
        "I1", "existence-doubtful",
        t("Varlığı şüpheli", "Bildirilen tehlikenin gerçekten var olup olmadığı bilinmiyor.", "ED = Existence Doubtful. Şüpheli olan mevki değil, tehlikenin kendisidir."),
        t("Existence doubtful", "It is not certain that the reported danger exists at all.", "ED questions the danger itself, not its position. That would be PD.")
    ) { dangerRing(26f, 50f, 15f); plus(26f, 50f, 8f, 2.4f); water("ED", 50f, 60f, 28f, anchor = Anchor.START) }
    sym(
        "I2", "sounding-doubtful",
        t("Derinliği şüpheli iskandil", "İskandil değeri güvenilir değil; gerçek derinlik daha az olabilir.", "SD = Sounding of Doubtful depth. Rakam var ama ona güvenme."),
        t("Sounding of doubtful depth", "The depth shown is not reliable; the true depth may be less.", "SD: there is a figure, but do not rely on it.")
    ) { sounding("9", "7", 28f, 60f, 28f); water("SD", 50f, 60f, 28f, anchor = Anchor.START) }
    sym(
        "I3", "reported",
        t("Bildirilmiş, teyit edilmemiş", "Bir geminin bildirdiği, ölçümle doğrulanmamış sığlık ya da tehlike. Parantezde bildirim yılı yazar.", "Rep görünce rotanı kaydır: kimse gidip bakmadı."),
        t("Reported, not confirmed", "A shoal or danger reported by a ship but not confirmed by survey. The year of the report is in brackets.", "Rep means nobody has gone back to check. Give it room.")
    ) { dangerRing(18f, 44f, 14f); sounding("5", "", 18f, 50f, 17f); water("Rep", 40f, 50f, 24f, anchor = Anchor.START); water("(2011)", 41f, 72f, 17f, anchor = Anchor.START) }
    sym(
        "I10", "sounding",
        t("İskandil (derinlik)", "O noktada harita datumuna göre ölçülmüş su derinliği. Küçük rakam ondalıktır: 9₇ = 9,7 metre.", "Konum rakamın ortasıdır. Gelgit yüksekliği eklenince anlık derinlik bulunur."),
        t("Sounding", "Depth of water at that point below chart datum. The small figure is the decimal: 9₇ is 9.7 metres.", "The position is the centre of the figure. Add the height of tide to get the depth now.")
    ) { sounding("12", "", 28f, 60f, 32f); sounding("9", "7", 74f, 60f, 32f) }
    sym(
        "I13", "no-bottom",
        t("Dip bulunamadı", "Gösterilen derinliğe kadar inilmiş, dibe ulaşılamamış. Su en az bu kadar derindir.", "Rakamın üstünde çizgi ve tam ortasında nokta. Batıktaki “emniyetli açıklık” çizgisinde nokta yoktur."),
        t("No bottom found at depth shown", "The lead went down to the depth shown without touching bottom. The water is at least that deep.", "A bar over the figure with a dot above it. The safe clearance bar on a wreck has no dot.")
    ) { sounding("200", "", 50f, 66f, 30f); line(22f, 38f, 78f, 38f, BLACK, 2.6f); dot(50f, 29f, 3f) }
    sym(
        "I15", "drying-height",
        t("Kuruma yüksekliği", "Alçak suda açığa çıkan zeminin harita datumu üstündeki yüksekliği. Üzerindeki su, gelgit yüksekliğinden bu değer çıkarılarak bulunur.", "Altı çizili rakam derinlik değildir: datumun üstüne çıkar, yani kurur."),
        t("Drying height", "How far the bottom rises above chart datum where it uncovers. Subtract it from the height of tide to get the water over it.", "An underlined figure is not a depth. It is above datum: it dries."),
        FORESHORE
    ) { sounding("3", "6", 50f, 62f, 38f, underline = true) }
    sym(
        "I21", "dredged-channel",
        t("Dip taraması yapılan kanal", "Dibi kazılıp düzenli bakımla gösterilen derinlikte tutulan kanal.", "İki kesik çizgi arasında derinlik ve m birimi. Altında köşeli çizgi olan rakam ise tel taramasıdır, karıştırma."),
        t("Dredged channel", "A channel dug out and regularly maintained to the depth shown.", "A depth in metres between two dashed lines. Do not mix it up with a wire sweep, which has a bracket under the figure."),
        SHALLOW
    ) {
        behind { fill("M-80 32H200V68H-80Z", PAPER) }
        line(-80f, 32f, 200f, 32f, BLACK, 2.2f, listOf(10f, 5f)); line(-80f, 68f, 200f, 68f, BLACK, 2.2f, listOf(10f, 5f))
        water("7.0 m", 50f, 57f, 21f)
    }
    sym(
        "I24", "swept-area",
        t("Tel taramasından geçmiş alan", "Alanın tamamı tel ile taranmış; sınır içinde gösterilen derinliğe kadar engel yoktur.", "Magenta sınır içinde, altı köşeli çizgili derinlik."),
        t("Swept area", "The whole area was swept by wire; there is no obstruction inside it down to the depth shown.", "A depth with a bracket below, inside a magenta limit.")
    ) {
        limit(16f, 26f, 58f, 14f, 92f, 24f, 84f, 84f, 34f, 78f, 28f, 62f, 8f, 52f)
        sounding("9", "6", 50f, 56f, 26f, MAGENTA); sweptBar(50f, 71f, 18f, MAGENTA)
    }
    sym(
        "I25", "unsurveyed",
        t("Ölçülmemiş alan", "Yeterli derinlik ölçümü yapılmamış bölge. Boş görünmesi temiz olduğu anlamına gelmez.", "Kesik çerçeve içinde “Unsurveyed”. Haritadaki en tehlikeli boşluk budur."),
        t("Unsurveyed area", "An area without adequate depth information. Blank does not mean clear.", "“Unsurveyed” inside a dashed outline: the most dangerous empty space on a chart.")
    ) {
        path("M20 32H80A18 18 0 0 1 80 68H20A18 18 0 0 1 20 32Z", BLACK, null, 2.4f, listOf(10f, 5f))
        for (y in listOf(37f, 41f, 59f, 63f)) line(18f, y, 82f, y, CONTOUR, 1f)
        water("Unsurveyed", 50f, 54.5f, 13f)
    }
    sym(
        "I30", "depth-contours",
        t("Eş derinlik eğrileri", "Aynı derinlikteki noktaları birleştiren çizgiler. Emniyet eğrini draftına göre bunların arasından seçersin.", "Çizgiler sıklaşıyorsa dip kısa mesafede dikleşiyor. Sayı çizginin üzerinde yazar."),
        t("Depth contours", "Lines joining points of equal depth. You choose your safety contour from these according to your draught.", "Lines close together mean a steep bottom. The value is printed on the line.")
    ) {
        behind { fill("M-70 -60H200V20C140 30 110 8 70 22C40 34 0 12 -70 24Z", SHALLOW) }
        contour("M-70 24C0 12 40 34 70 22C110 8 140 30 200 20", "5", 50f, 26f, -4f)
        contour("M-70 52C0 38 34 62 72 50C112 38 140 60 200 48", "10", 50f, 54f, -2f)
        contour("M-70 82C0 64 40 92 76 78C112 66 140 88 200 78", "20", 50f, 83f, 2f)
    }
}

private fun ArtBuilder.bottom(code: String) = water(code, 50f, 50f + 15f, if (code.length > 2) 40f else 46f)

internal fun sectionJ() = section(Section.J) {
    fun seabed(ref: String, id: String, code: String, tr: Copy, en: Copy) = sym(ref, id, tr, en) { bottom(code) }

    seabed("J1", "sand", "S",
        t("Kum", "Dip kum. Çapa genelde tutar, ama çamur kadar kuvvetli değil.", "S = Sand. Tek harf S kumdur; St taş, Sh kabuk, Si silttir."),
        t("Sand", "Sandy bottom. Usually fair holding, though weaker than mud.", "Single S is sand; St is stones, Sh shells, Si silt."))
    seabed("J2", "mud", "M",
        t("Çamur", "Dip çamur. Çapa iyi gömülür ve iyi tutar; kaldırırken zinciri ve ırgatı kirletir.", "M = Mud. Ms ise midyedir."),
        t("Mud", "Muddy bottom. The anchor digs in and holds well, but chain and windlass come up dirty.", "M is mud. Ms is mussels."))
    seabed("J3", "clay", "Cy",
        t("Kil", "Dip kil ya da balçık. Çapa için en iyi tutan zeminlerden biridir. Bazı haritalarda Cl yazar.", "Cy ve Cl kil, Co mercan, Cb iri çakıl: ikinci harfe bak."),
        t("Clay", "Clay bottom, among the best for holding. Some charts print Cl.", "Cy and Cl are clay, Co coral, Cb cobbles: look at the second letter."))
    seabed("J4", "silt", "Si",
        t("Silt, alüvyon", "Çok ince taneli çökelti. Nehir ağızlarında birikir, haritadaki derinlik zamanla azalmış olabilir.", "Tanesi kumdan ince, kilden iridir. Si = Silt."),
        t("Silt", "Very fine sediment. It collects at river mouths, so the charted depth may have decreased.", "Finer than sand, coarser than clay."))
    seabed("J5", "stones", "St",
        t("Taşlık", "Dip taşlarla kaplı. Çapa tutunamaz, taş arasına sıkışabilir.", "S tek başına kum; yanına t gelince taş."),
        t("Stones", "Bottom covered with stones. The anchor will not bite and may jam between them.", "S alone is sand; add a t and it turns to stone."))
    seabed("J6", "gravel", "G",
        t("İnce çakıl", "Dip ince çakıl (2–4 mm). Çapa tutuşu zayıftır.", "Boy sırası G, P, Cb: ince, orta, iri çakıl."),
        t("Gravel", "Fine gravel, about 2 to 4 mm. Poor holding.", "Size order G, P, Cb: gravel, pebbles, cobbles."))
    seabed("J7", "pebbles", "P",
        t("Orta çakıl", "Dip bezelyeden yumurtaya kadar çakıl (4–64 mm).", "Çakıl ailesinin ortancası: G'den iri, Cb'den küçük."),
        t("Pebbles", "Pebbles from pea to egg size, about 4 to 64 mm.", "The middle one: larger than G, smaller than Cb."))
    seabed("J8", "cobbles", "Cb",
        t("İri çakıl", "Dip yumruk ve üstü boyda taşlar (64–256 mm). Demirlemek için kötü zemindir.", "Cb = Cobbles. Eski arnavut kaldırımı taşlarını düşün: “cobblestone”."),
        t("Cobbles", "Fist-sized stones and larger, about 64 to 256 mm. Bad for anchoring.", "Think of cobblestones in an old street."))
    seabed("J9.1", "rock-bottom", "R",
        t("Kaya zemin", "Dip kaya. Çapa ya hiç tutmaz ya da takılıp kalır. INT haritalarda R, ABD haritalarında Rk yazılır.", "Aynı harf bir rakamın yanındaysa tehlikedir: “35 R” 35 metrede bir kayadır."),
        t("Rock bottom", "Rock bottom. The anchor either will not hold or gets caught. INT charts print R, US charts Rk.", "Next to a depth it is a danger: “35 R” is a rock at 35 metres."))
    seabed("J9.2", "boulders", "Bo",
        t("İri kaya parçaları", "Dip 256 mm'den büyük kaya blokları. Çapa altlarına sıkışabilir.", "Bo = Boulders: çakıl ailesinin üstündeki boy."),
        t("Boulders", "Rock blocks larger than 256 mm. An anchor can jam under them.", "Bo is one size up from cobbles."))
    seabed("J10", "coral-bottom", "Co",
        t("Mercan zemin", "Dip mercan. Serttir, çapa tutmaz; mercana demir atmak birçok yerde yasaktır.", "Co = Coral. Kil Cy, iri çakıl Cb."),
        t("Coral bottom", "Coral bottom. Hard, poor holding, and in many places anchoring on it is prohibited.", "Co is coral. Cy is clay, Cb cobbles."))
    seabed("J11", "shells", "Sh",
        t("Kabuk", "Dip kabuk kalıntılarıyla kaplı. Gevşek zemindir, çapa sürüyebilir.", "Sh = Shells. Canlı midye yatağı ise Ms yazılır."),
        t("Shells", "Bottom covered with shell remains. Loose ground, the anchor may drag.", "Sh is empty shells. A living mussel bed is Ms."))
    seabed("J12", "sand-over-mud", "S/M",
        t("Çamur üstünde kum", "İki katmanlı zemin: üstte kum, altında çamur.", "Kesir gibi oku: çizginin solu üstteki katmandır. Çizgi yoksa karışımdır ve baskın olan önce yazılır."),
        t("Sand over mud", "Two layers: sand on top, mud beneath.", "Read it like a fraction: left of the slash is the top layer. Without a slash it is a mixture, main part first."))
    seabed("J13.1", "weed", "Wd",
        t("Ot, yosun", "Dip otlu ya da yosunlu. Çapa ot tutup kayar, tırnağı zemine ulaşmaz.", "Wd zemin cinsidir. Wk ise batık: tek harf, bambaşka anlam."),
        t("Weed", "Weed on the bottom, including kelp. The anchor clogs with weed and slides.", "Wd is a type of bottom. Wk is a wreck: one letter, a world of difference."))
    seabed("", "mussels", "Ms",
        t("Midye", "Dip midye yatağı. Kısaltma INT 1'in ana listesinde yok, ulusal haritalarda kullanılır.", "M çamur, Ms midye."),
        t("Mussels", "Mussel bed. Not in the main INT 1 list; used on national charts.", "M is mud, Ms is mussels."))
    sym(
        "J13.2", "kelp",
        t("Kelp (deniz yosunu ormanı)", "Yüzeye kadar uzanan iri yosun. Pervaneye dolanır, soğutma suyu emişini tıkar ve çoğu zaman altındaki kayanın habercisidir.", "Dallı, yatık yosun çizimi."),
        t("Kelp", "Large weed reaching the surface. It fouls propellers and cooling intakes and often gives away rocks below.", "A branching frond lying on its side.")
    ) {
        path("M10 58C24 48 36 62 50 54C64 46 76 60 90 50", BLACK, null, 2.6f)
        path("M24 54L18 42M30 56L36 44M46 56L40 68M54 53L52 40M62 51L70 62M74 54L78 42M82 54L88 64", BLACK, null, 2.2f, cap = Cap.ROUND)
    }
    sym(
        "J14", "sandwaves",
        t("Kum dalgaları", "Dipte akıntıyla yer değiştiren kum tepeleri. Haritadaki derinlik son ölçümden beri değişmiş olabilir.", "Yatık S'ler zinciri. Kablonun zikzağından daha iri ve yuvarlaktır."),
        t("Sandwaves", "Sand ridges that move with the stream. The depth may have changed since the last survey.", "A chain of leaning S shapes, larger and rounder than a cable zigzag.")
    ) { path("M8 58C16 56 24 40 32 42C40 44 28 60 38 58C46 56 52 40 60 42C68 44 56 60 66 58C74 56 80 42 92 44", BLACK, null, 2.6f) }
    sym(
        "J15", "seabed-spring",
        t("Deniz tabanında kaynak", "Dipten tatlı su ya da gaz çıkan nokta. Yüzeyde çalkantı ve yoğunluk farkı yaratabilir.", "Noktalarla çizilmiş, ağzından taşan bir fıskiye."),
        t("Spring in seabed", "A point where fresh water or gas comes out of the bottom. It can disturb the surface.", "A small fountain drawn in dots.")
    ) { path("M36 74H64M50 74V34M50 34C44 24 34 28 34 38M50 34C56 24 66 28 66 38", BLACK, null, 3.4f, listOf(0.01f, 5.4f), Cap.ROUND) }
    sym(
        "J21", "rocky-foreshore",
        t("Gelgitle açığa çıkan kayalık kıyı", "Alçak suda ortaya çıkan kaya düzlüğü. Yüksek suda tamamen örtülür.", "Yeşil kıyı tonunun deniz kenarı dişli çizilir; düz kenar kum ya da çamurdur."),
        t("Rocky area which covers and uncovers", "A rock platform that shows at low water and is fully covered at high water.", "The seaward edge of the green foreshore is jagged. A smooth edge is sand or mud."),
        SHALLOW
    ) {
        behind { coastAbove(22f) }
        // Teeth along a bay-shaped edge, each one a short hook pointing seaward.
        val edge = (0..22).map { i ->
            val a = Math.PI * i / 22
            (50 - 40 * kotlin.math.cos(a)).toFloat() to (22 + 42 * kotlin.math.sin(a)).toFloat()
        }
        val teeth = StringBuilder("M10 24")
        for (i in 1 until edge.size - 1) {
            val (x, y) = edge[i]
            teeth.append("L$x ${y}L${x + (x - 50) * 0.13f} ${y + (y - 22) * 0.14f + 1.5f}")
            teeth.append("L${(x + edge[i + 1].first) / 2} ${(y + edge[i + 1].second) / 2}")
        }
        teeth.append("L90 20")
        path("${teeth}C78 14 66 20 55 25C40 33 24 30 10 24Z", null, FORESHORE)
        path(teeth.toString(), BLACK, null, 1.8f)
        sounding("1", "2", 50f, 48f, 17f, underline = true)
    }
}
