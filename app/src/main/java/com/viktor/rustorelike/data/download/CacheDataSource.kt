package com.viktor.rustorelike.data.download

import android.content.Context
import com.viktor.rustorelike.utils.IoDispatcher
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.withContext
import java.nio.file.Path
import javax.inject.Inject
import kotlin.io.path.deleteIfExists
import kotlin.io.path.exists
import kotlin.io.path.outputStream


class CacheDataSource @Inject constructor(
    @ApplicationContext private var context: Context,
    @IoDispatcher private val dispatcher: CoroutineDispatcher,
) {
    fun getFile(filename: String): Path? {
        return getSavePath(filename).takeIf { it.exists() }
    }

    suspend fun saveFile(name: String, dataFlow: Flow<ByteArray>): Path =
        withContext(dispatcher) {
            val dst = getSavePath(name)

            dst.outputStream().buffered().use { output ->
                dataFlow.onEach { bytes -> output.write(bytes) }.flowOn(Dispatchers.IO).collect()
            }
            dst
        }

    suspend fun deleteFile(filename: String): Boolean = withContext(dispatcher) {
        getSavePath(filename).deleteIfExists()
    }

    private fun getSavePath(fileName: String) = context.cacheDir.toPath().resolve(fileName)
}