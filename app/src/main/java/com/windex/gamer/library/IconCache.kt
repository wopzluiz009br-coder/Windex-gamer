package com.windex.gamer.library

import android.content.Context
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap

/** Cache LRU de ícones de apps, limitado para não pesar na memória. */
object IconCache {
    private const val ICON_PX = 128
    private const val MAX_ENTRIES = 96

    private val cache = LruCache<String, ImageBitmap>(MAX_ENTRIES)

    fun get(context: Context, packageName: String): ImageBitmap? {
        cache.get(packageName)?.let { return it }
        val bitmap = try {
            context.packageManager.getApplicationIcon(packageName)
                .toBitmap(width = ICON_PX, height = ICON_PX)
                .asImageBitmap()
        } catch (e: Exception) {
            return null
        }
        cache.put(packageName, bitmap)
        return bitmap
    }

    fun clear() {
        cache.evictAll()
    }
}
