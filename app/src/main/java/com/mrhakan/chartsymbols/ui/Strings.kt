package com.mrhakan.chartsymbols.ui

import androidx.compose.runtime.staticCompositionLocalOf
import com.mrhakan.chartsymbols.catalog.Lang

/** Interface texts. The language can be changed inside the app, so these are not Android resources. */
class Strings(
    val lang: Lang,
    // Navigation
    val today: String, val practice: String, val chart: String, val symbols: String, val settings: String, val back: String, val close: String,
    // Today
    val knowledgeTitle: String, val knowledgeSub: (met: Int, all: Int) -> String, val knowledgeEmpty: (all: Int) -> String,
    val dueAndNew: (due: Int, new: Int) -> String, val allDone: String, val allDoneSub: (nextDays: Int?) -> String,
    val start: String, val studyAhead: String, val streak: (Int) -> String, val streakNone: String, val sheetTitle: String, val sheetSub: String,
    val learnedOf: (Int, Int) -> String,
    // Study
    val newSymbol: String, val whatIsThis: String, val showAnswer: String, val understood: String, val tellApart: String,
    val again: String, val hard: String, val good: String, val easy: String, val inDays: (Int) -> String,
    val studyDone: String, val studyDoneSub: (Int) -> String, val finish: String, val leaveStudy: String,
    // Practice
    val testMode: String, val testSub: String, val sprint: String, val sprintSub: (Int) -> String, val hunt: String, val huntSub: (Int) -> String,
    val scope: String, val scopeAll: String, val scopeSheet: String, val scopeWeak: String, val scopeStarred: String, val scopeEmptyWeak: String, val scopeEmptyStarred: String,
    val pickSymbol: String, val next: String, val seeResult: String, val correct: String, val wrongWas: (String) -> String,
    val result: (Int, Int) -> String, val resultAll: String, val mistakes: String, val retryMistakes: String, val again2: String,
    val sprintResult: (Int) -> String, val sprintBest: (Int) -> String, val sprintNewBest: String, val secondsLeft: (Int) -> String,
    // Chart
    val chartExplore: String, val startHunt: String, val find: String, val huntWrong: (String) -> String, val huntNothing: String, val huntReveal: String,
    val huntResult: (Int, Int) -> String, val openCard: String, val stopHunt: String, val chartNote: String,
    // Symbols
    val search: String, val clear: String, val filterAll: String, val filterStarred: String, val filterWeak: String, val filterUnseen: String,
    val noResults: (String) -> String, val noResultsSub: String, val noStarred: String, val noWeak: String, val noUnseen: String, val showAll: String,
    // Detail
    val star: String, val unstar: String, val confusedWith: String, val otherLanguage: String, val onSheet: String, val lampOn: String,
    val neverSeen: String, val depthKnown: (Int) -> String, val nextReview: (Int) -> String, val statRight: (Int, Int) -> String, val national: String,
    // Settings
    val language: String, val followSystem: String, val palette: String, val day: String, val dusk: String, val night: String, val nightNote: String,
    val newPerDay: String, val newFrom: String, val fromSheet: String, val fromPaper: String, val fromEcdis: String, val haptics: String, val hapticsSub: String,
    val reset: String, val resetSub: String, val resetAsk: String, val resetConfirm: String, val cancel: String,
    val lettering: String, val letteringText: String, val sources: String, val sourcesText: String, val notForNavigation: String, val version: (String) -> String
)

val TurkishStrings = Strings(
    lang = Lang.TR,
    today = "Bugün", practice = "Alıştırma", chart = "Harita", symbols = "Semboller", settings = "Ayarlar", back = "Geri", close = "Kapat",
    knowledgeTitle = "BİLGİ HARİTAM",
    knowledgeSub = { met, all -> "$all sembolün $met tanesi ölçüldü. Sayılar ne kadar derin bildiğini gösterir." },
    knowledgeEmpty = { all -> "$all sembolün hepsi hâlâ kara. Öğrendikçe deniz içeri girer ve derinleşir." },
    dueAndNew = { due, new -> listOfNotNull(if (due > 0) "$due tekrar" else null, if (new > 0) "$new yeni sembol" else null).joinToString(", ") },
    allDone = "Bugünlük tamam", allDoneSub = { d -> if (d == null) "Öğrenilecek yeni sembol kalmadı." else if (d <= 1) "Sıradaki tekrar yarın." else "Sıradaki tekrar $d gün sonra." },
    start = "Çalışmaya başla", studyAhead = "Yeni sembollerle devam et", streak = { "$it gündür aralıksız" }, streakNone = "Bugün başla, seri başlasın",
    sheetTitle = "Ezber listeleri", sheetSub = "Ezberlenecek.pdf sayfasındaki sırayla", learnedOf = { a, b -> "$a / $b öğrenildi" },
    newSymbol = "Yeni sembol", whatIsThis = "Bu ne anlatıyor?", showAnswer = "Cevabı göster", understood = "Anladım", tellApart = "Ayırt et",
    again = "Bilemedim", hard = "Zor", good = "Bildim", easy = "Kolay", inDays = { if (it <= 0) "birazdan" else if (it == 1) "yarın" else "$it gün" },
    studyDone = "Çalışma bitti", studyDoneSub = { "$it kart tamamlandı. Haritan derinleşti." }, finish = "Bitir", leaveStudy = "Çalışmadan çık",
    testMode = "Test", testSub = "10 soru: sembolden ada, addan sembole. Şıklar en çok karıştırılanlardan gelir.",
    sprint = "60 saniye", sprintSub = { if (it > 0) "Bir dakikada kaç sembol tanırsın? En iyin $it." else "Bir dakikada kaç sembol tanırsın?" },
    hunt = "Haritada bul", huntSub = { if (it > 0) "Adı söylenen sembolü haritada göster. En iyin 10 üzerinden $it." else "Adı söylenen sembolü haritada göster." },
    scope = "Hangi semboller", scopeAll = "Hepsi", scopeSheet = "Ezber listeleri", scopeWeak = "Zorlandıklarım", scopeStarred = "Yıldızlılar",
    scopeEmptyWeak = "Henüz zorlandığın sembol yok. Bir test çözünce burada birikirler.", scopeEmptyStarred = "Yıldızlı sembolün yok. Bir sembol kartında yıldıza dokun.",
    pickSymbol = "Hangisi?", next = "Sonraki", seeResult = "Sonucu gör", correct = "Doğru", wrongWas = { "Doğrusu: $it" },
    result = { a, b -> "$b soruda $a doğru" }, resultAll = "Hepsi doğru", mistakes = "Yanlışların", retryMistakes = "Yanlışları tekrar çöz", again2 = "Yeni tur",
    sprintResult = { "$it sembol" }, sprintBest = { "En iyin $it" }, sprintNewBest = "Yeni rekor", secondsLeft = { "$it sn" },
    chartExplore = "Bir sembole dokun, adını gör.", startHunt = "Haritada bul", find = "Bul:", huntWrong = { "O değil. Dokunduğun: $it" }, huntNothing = "Orada bir şey yok.",
    huntReveal = "İşte burada.", huntResult = { a, b -> "$b sembolden $a tanesini ilk dokunuşta buldun" }, openCard = "Kartı aç", stopHunt = "Bırak",
    chartNote = "Hayalî bir koy. Seyirde kullanılamaz.",
    search = "Ad, kısaltma ya da numara ara", clear = "Temizle", filterAll = "Hepsi", filterStarred = "Yıldızlı", filterWeak = "Zorlandıklarım", filterUnseen = "Görmediklerim",
    noResults = { "“$it” için sonuç yok" }, noResultsSub = "Türkçe ya da İngilizce ad, Wk gibi kısaltma veya K28 gibi numara yazabilirsin.",
    noStarred = "Yıldızlı sembolün yok. Kartı açıp yıldıza dokununca burada görünür.", noWeak = "Zorlandığın sembol yok.", noUnseen = "Görmediğin sembol kalmadı.", showAll = "Hepsini göster",
    star = "Yıldızla", unstar = "Yıldızı kaldır", confusedWith = "En çok bunlarla karışır", otherLanguage = "İngilizce", onSheet = "Ezber listesinde", lampOn = "Işığın ritmi",
    neverSeen = "Henüz çalışılmadı", depthKnown = { "Bilgi haritanda derinliği $it m" }, nextReview = { if (it <= 0) "Bugün sorulacak" else if (it == 1) "Yarın sorulacak" else "$it gün sonra sorulacak" },
    statRight = { r, w -> "$r doğru, $w yanlış" }, national = "Ulusal kısaltma",
    language = "Dil", followSystem = "Sistem", palette = "Palet", day = "Gündüz", dusk = "Alacakaranlık", night = "Gece",
    nightNote = "Gece paleti karanlık köprü üstünde göz uyumunu bozmayacak kadar loştur.",
    newPerDay = "Günde yeni sembol", newFrom = "Yeniler nereden gelsin", fromSheet = "Önce ezber listeleri", fromPaper = "Kâğıt harita, sırayla", fromEcdis = "Önce ECDIS",
    haptics = "Titreşim", hapticsSub = "Doğru ve yanlış cevapta hafif titreşim",
    reset = "İlerlemeyi sıfırla", resetSub = "Tekrar takvimi, sayılar ve rekorlar silinir. Yıldızlar kalır.",
    resetAsk = "İlerleme sıfırlansın mı?", resetConfirm = "Sıfırla", cancel = "Vazgeç",
    lettering = "Yazı kuralı", letteringText = "Haritada suya ait ve yüzen her şey eğik, karadaki ve sabit olan her şey dik yazılır. Bu uygulamadaki sembol adları da öyle.",
    sources = "Kaynak", sourcesText = "Numaralar ve biçimler IHO INT 1 düzenini izler; NOAA'nın kamuya açık U.S. Chart No. 1 kitabıyla karşılaştırılarak bu uygulama için yeniden çizildi. Resmî IHO ya da UKHO çizimi değildir.",
    notForNavigation = "Öğrenmek içindir, seyirde kullanılamaz.", version = { "Sürüm $it" }
)

val EnglishStrings = Strings(
    lang = Lang.EN,
    today = "Today", practice = "Practice", chart = "Chart", symbols = "Symbols", settings = "Settings", back = "Back", close = "Close",
    knowledgeTitle = "MY SURVEY",
    knowledgeSub = { met, all -> "$met of $all symbols surveyed. The figures show how deep you know them." },
    knowledgeEmpty = { all -> "All $all symbols are still land. As you learn, the sea comes in and deepens." },
    dueAndNew = { due, new -> listOfNotNull(if (due > 0) "$due to review" else null, if (new > 0) "$new new" else null).joinToString(", ") },
    allDone = "Done for today", allDoneSub = { d -> if (d == null) "There are no new symbols left." else if (d <= 1) "Next review tomorrow." else "Next review in $d days." },
    start = "Start studying", studyAhead = "Go on with new symbols", streak = { if (it == 1) "1 day in a row" else "$it days in a row" }, streakNone = "Start a streak today",
    sheetTitle = "Study sheet", sheetSub = "In the order of Ezberlenecek.pdf", learnedOf = { a, b -> "$a of $b learned" },
    newSymbol = "New symbol", whatIsThis = "What does this mean?", showAnswer = "Show answer", understood = "Got it", tellApart = "Tell it apart",
    again = "Missed", hard = "Hard", good = "Knew it", easy = "Easy", inDays = { if (it <= 0) "shortly" else if (it == 1) "tomorrow" else "$it days" },
    studyDone = "Session finished", studyDoneSub = { if (it == 1) "1 card done. Your chart got deeper." else "$it cards done. Your chart got deeper." }, finish = "Finish", leaveStudy = "Leave session",
    testMode = "Test", testSub = "10 questions, symbol to name and back. The options are the ones most often confused.",
    sprint = "60 seconds", sprintSub = { if (it > 0) "How many can you name in a minute? Your best is $it." else "How many can you name in a minute?" },
    hunt = "Find on the chart", huntSub = { if (it > 0) "Point to the named symbol on a chart. Your best is $it out of 10." else "Point to the named symbol on a chart." },
    scope = "Which symbols", scopeAll = "All", scopeSheet = "Study sheet", scopeWeak = "My weak ones", scopeStarred = "Starred",
    scopeEmptyWeak = "No weak symbols yet. They collect here once you have taken a test.", scopeEmptyStarred = "No starred symbols. Tap the star on a symbol card.",
    pickSymbol = "Which one?", next = "Next", seeResult = "See result", correct = "Correct", wrongWas = { "It is: $it" },
    result = { a, b -> "$a of $b correct" }, resultAll = "All correct", mistakes = "Your mistakes", retryMistakes = "Retry the mistakes", again2 = "New round",
    sprintResult = { if (it == 1) "1 symbol" else "$it symbols" }, sprintBest = { "Your best is $it" }, sprintNewBest = "New best", secondsLeft = { "$it s" },
    chartExplore = "Tap a symbol to see its name.", startHunt = "Find on the chart", find = "Find:", huntWrong = { "Not that one. You tapped: $it" }, huntNothing = "Nothing there.",
    huntReveal = "Here it is.", huntResult = { a, b -> "You found $a of $b on the first tap" }, openCard = "Open card", stopHunt = "Stop",
    chartNote = "An invented bay. Not for navigation.",
    search = "Search name, abbreviation or number", clear = "Clear", filterAll = "All", filterStarred = "Starred", filterWeak = "Weak", filterUnseen = "Not seen",
    noResults = { "Nothing found for “$it”" }, noResultsSub = "Try a Turkish or English name, an abbreviation such as Wk or a number such as K28.",
    noStarred = "No starred symbols. Open a card and tap the star to see it here.", noWeak = "No weak symbols.", noUnseen = "You have seen every symbol.", showAll = "Show all",
    star = "Star", unstar = "Remove star", confusedWith = "Easily confused with", otherLanguage = "Turkish", onSheet = "On the study sheet", lampOn = "Rhythm of the light",
    neverSeen = "Not studied yet", depthKnown = { "$it m deep on your chart" }, nextReview = { if (it <= 0) "Due today" else if (it == 1) "Due tomorrow" else "Due in $it days" },
    statRight = { r, w -> "$r right, $w wrong" }, national = "National abbreviation",
    language = "Language", followSystem = "System", palette = "Palette", day = "Day", dusk = "Dusk", night = "Night",
    nightNote = "The night palette is dim enough to keep your eyes adapted on a dark bridge.",
    newPerDay = "New symbols a day", newFrom = "Take new ones from", fromSheet = "Study sheet first", fromPaper = "Paper chart, in order", fromEcdis = "ECDIS first",
    haptics = "Vibration", hapticsSub = "A light tap on right and wrong answers",
    reset = "Reset progress", resetSub = "Deletes the review schedule, counts and records. Stars are kept.",
    resetAsk = "Reset your progress?", resetConfirm = "Reset", cancel = "Cancel",
    lettering = "Lettering", letteringText = "On charts, water features and anything afloat are written in sloping type, and everything on land or fixed is upright. Symbol names in this app follow the same rule.",
    sources = "Source", sourcesText = "Numbers and shapes follow IHO INT 1. They were redrawn for this app and checked against NOAA's public U.S. Chart No. 1. This is not official IHO or UKHO artwork.",
    notForNavigation = "For learning only, not for navigation.", version = { "Version $it" }
)

val LocalStrings = staticCompositionLocalOf { TurkishStrings }
