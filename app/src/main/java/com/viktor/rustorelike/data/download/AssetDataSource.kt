package com.viktor.rustorelike.data.download

import android.content.Context
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.nio.file.Path
import javax.inject.Inject
import kotlin.io.path.pathString
import kotlin.time.Duration.Companion.seconds

class AssetDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun readFlow(path: Path): AssetReadingFlow {
        Log.i("Asset", "reading $path, ${path.pathString}")
        val fd = context.assets.openFd(path.pathString)
        val totalBytes = fd.length

        val data = flow {
            fd.createInputStream().use { input ->
                val buffer = ByteArray((totalBytes / 10).toInt()) // от балды
                var bytesRead: Int
                while (input.read(buffer).also { bytesRead = it } != -1) {
                    emit(buffer.copyOf(bytesRead))
                    delay(0.5.seconds) // от балды
                }
            }
        }

        return AssetReadingFlow(totalBytes, data)
    }
}

data class AssetReadingFlow(
    val totalBytes: Long,
    val dataFlow: Flow<ByteArray>,
)