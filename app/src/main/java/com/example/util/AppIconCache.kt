package com.example.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Thread-safe bounded LRU cache for app launcher bitmaps so scrolling lists
 * never re-rasterize Drawables repeatedly on the main thread.
 */
object AppIconCache {
    private val cache = object : LruCache<String, Bitmap>(4 * 1024) { // ~4 MB in KB units
        override fun sizeOf(key: String, value: Bitmap): Int {
            return (value.byteCount / 1024).coerceAtLeast(1)
        }
    }

    fun getOrCreate(key: String, drawable: Drawable?, targetSizePx: Int = 112): Bitmap? {
        if (drawable == null) return null
        cache.get(key)?.let { cached ->
            if (!cached.isRecycled) return cached
        }
        val bitmap = drawableToBitmap(drawable, targetSizePx) ?: return null
        cache.put(key, bitmap)
        return bitmap
    }

    private fun drawableToBitmap(drawable: Drawable, targetSizePx: Int): Bitmap? {
        return try {
            if (drawable is BitmapDrawable && drawable.bitmap != null && !drawable.bitmap.isRecycled) {
                drawable.bitmap
            } else {
                val width = drawable.intrinsicWidth.takeIf { it > 0 }?.coerceAtMost(targetSizePx) ?: targetSizePx
                val height = drawable.intrinsicHeight.takeIf { it > 0 }?.coerceAtMost(targetSizePx) ?: targetSizePx
                val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                drawable.setBounds(0, 0, canvas.width, canvas.height)
                drawable.draw(canvas)
                bmp
            }
        } catch (_: Throwable) {
            null
        }
    }
}

@Composable
fun CachedAppIcon(
    packageName: String,
    appName: String,
    drawable: Drawable?,
    modifier: Modifier = Modifier,
    fallbackAccent: Color = Color(0xFF2563EB),
    size: Dp = 40.dp,
    cornerRadius: Dp = 12.dp
) {
    val imageBitmap = remember(packageName, drawable) {
        AppIconCache.getOrCreate(packageName, drawable)?.asImageBitmap()
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(fallbackAccent.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
    ) {
        if (imageBitmap != null) {
            Image(
                bitmap = imageBitmap,
                contentDescription = appName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(2.dp)
                    .clip(RoundedCornerShape((cornerRadius - 2.dp).coerceAtLeast(4.dp)))
            )
        } else {
            Text(
                text = appName.firstOrNull()?.uppercaseChar()?.toString() ?: "A",
                color = fallbackAccent,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
    }
}
