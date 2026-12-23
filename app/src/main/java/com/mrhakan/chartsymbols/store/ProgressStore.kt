package com.mrhakan.chartsymbols.store

import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.Serializer
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.dataStoreFile
import com.mrhakan.chartsymbols.study.Progress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream

interface ProgressStore {
    val progress: Flow<Progress>
    suspend fun update(change: (Progress) -> Progress)
}

/** Unknown fields are ignored and missing ones get their defaults, so old and new versions can read each other's file. */
internal val ProgressJson = Json { ignoreUnknownKeys = true; coerceInputValues = true }

internal object ProgressSerializer : Serializer<Progress> {
    override val defaultValue = Progress()

    override suspend fun readFrom(input: InputStream): Progress = try {
        ProgressJson.decodeFromString(Progress.serializer(), input.readBytes().decodeToString())
    } catch (e: SerializationException) {
        throw CorruptionException("Progress file cannot be read", e)
    } catch (e: IllegalArgumentException) {
        throw CorruptionException("Progress file cannot be read", e)
    }

    override suspend fun writeTo(t: Progress, output: OutputStream) {
        output.write(ProgressJson.encodeToString(Progress.serializer(), t).encodeToByteArray())
    }
}

class FileProgressStore private constructor(private val store: DataStore<Progress>) : ProgressStore {
    override val progress: Flow<Progress> = store.data
    override suspend fun update(change: (Progress) -> Progress) { store.updateData { change(it) } }

    companion object {
        private const val FILE = "progress.json"

        @Volatile private var instance: FileProgressStore? = null

        fun get(context: Context): FileProgressStore = instance ?: synchronized(this) {
            instance ?: FileProgressStore(
                DataStoreFactory.create(
                    serializer = ProgressSerializer,
                    corruptionHandler = ReplaceFileCorruptionHandler {
                        // Keep the unreadable file aside instead of losing it.
                        val file = context.applicationContext.dataStoreFile(FILE)
                        runCatching { file.copyTo(java.io.File(file.path + ".damaged"), overwrite = true) }
                        Progress()
                    },
                    produceFile = { context.applicationContext.dataStoreFile(FILE) }
                )
            ).also { instance = it }
        }
    }
}

/** For tests and previews. */
class MemoryProgressStore(initial: Progress = Progress()) : ProgressStore {
    override val progress = MutableStateFlow(initial)
    override suspend fun update(change: (Progress) -> Progress) = progress.update(change)
}
