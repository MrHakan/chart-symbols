package com.mrhakan.chartsymbols.store

import androidx.datastore.core.CorruptionException
import com.mrhakan.chartsymbols.study.CardState
import com.mrhakan.chartsymbols.study.DayLog
import com.mrhakan.chartsymbols.study.LanguageChoice
import com.mrhakan.chartsymbols.study.Palette
import com.mrhakan.chartsymbols.study.Progress
import com.mrhakan.chartsymbols.study.Settings
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.ByteArrayOutputStream

class ProgressStoreTest {
    private fun read(json: String) = runBlocking { ProgressSerializer.readFrom(json.byteInputStream()) }

    @Test
    fun whatIsSavedIsReadBack() {
        val p = Progress(
            mapOf("sand" to CardState(3, 20_010, 4, 1, 20_003)), setOf("mud"), mapOf(20_003L to DayLog(5, 4)), mapOf(20_003L to 2), 12, 7,
            Settings(LanguageChoice.EN, Palette.NIGHT, 20)
        )
        val out = ByteArrayOutputStream()
        runBlocking { ProgressSerializer.writeTo(p, out) }
        assertEquals(p, read(out.toString()))
    }

    @Test
    fun filesFromOtherVersionsStillOpen() {
        val p = read("""{"cards":{"sand":{"stage":2,"mood":"good"}},"future":[1,2],"settings":{"palette":"SEPIA","newPerDay":15}}""")
        assertEquals(2, p.cards.getValue("sand").stage); assertEquals(15, p.settings.newPerDay); assertEquals(Palette.SYSTEM, p.settings.palette)
    }

    @Test
    fun damagedFilesAreReported() {
        assertThrows(CorruptionException::class.java) { read("""{"cards":{""") }
        assertThrows(CorruptionException::class.java) { read("") }
    }
}
