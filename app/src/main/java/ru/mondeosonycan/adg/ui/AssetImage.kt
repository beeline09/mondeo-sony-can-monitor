package ru.mondeosonycan.adg.ui

import android.content.Context
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.MaterialTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

/** A picture from the assets of the app, like the arrows the cluster shows. Missing files leave an empty frame. */
@Composable
fun AssetImage(assetPath: String, contentDescription: String?, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val image by produceState<ImageBitmap?>(initialValue = null, key1 = assetPath) {
        value = AssetImages.load(context, assetPath)
    }
    val bitmap = image
    if (bitmap == null) {
        Box(modifier.background(MaterialTheme.colorScheme.surfaceVariant))
    } else {
        Image(bitmap = bitmap, contentDescription = contentDescription, modifier = modifier, contentScale = ContentScale.Fit)
    }
}

/** Decodes asset pictures off the main thread and keeps the recent ones in memory. */
private object AssetImages {
    private val cache = LruCache<String, ImageBitmap>(64)

    suspend fun load(context: Context, assetPath: String): ImageBitmap? = withContext(Dispatchers.IO) {
        cache[assetPath] ?: try {
            context.assets.open(assetPath).use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
        } catch (e: IOException) {
            null
        }?.also { cache.put(assetPath, it) }
    }
}
