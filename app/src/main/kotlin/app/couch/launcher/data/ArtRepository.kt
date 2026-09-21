package app.couch.launcher.data

import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import app.couch.launcher.domain.CoverColors
import app.couch.launcher.model.LibraryEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class Art(val icon: ImageBitmap?, val banner: ImageBitmap?, val color: Int)

/** Loads and caches per-entry icon, banner and dominant colour. */
class ArtRepository(private val source: AppSource) {
    private val cache = LruCache<String, Art>(256)

    fun cached(id: String): Art? = cache.get(id)

    suspend fun load(entry: LibraryEntry): Art = cache.get(entry.id) ?: withContext(Dispatchers.IO) {
        val iconDrawable = when {
            entry.shortcutId != null -> source.shortcutIcon(entry.packageName, entry.shortcutId)
            entry.activityName != null -> source.icon(entry.packageName, entry.activityName)
            else -> null
        }
        val bannerDrawable = entry.activityName?.let { source.banner(entry.packageName, it) }
        val icon = iconDrawable?.render(192)
        val color = iconDrawable?.render(32)?.let { small ->
            val px = IntArray(small.width * small.height)
            small.getPixels(px, 0, small.width, 0, 0, small.width, small.height)
            CoverColors.dominant(px)
        } ?: CoverColors.DEFAULT
        Art(
            icon = icon?.asImageBitmap(),
            banner = bannerDrawable?.let { it.toBitmap(it.intrinsicWidth.coerceIn(1, 640), it.intrinsicHeight.coerceIn(1, 360)) }?.asImageBitmap(),
            color = color,
        ).also { cache.put(entry.id, it) }
    }

    private fun Drawable.render(size: Int): Bitmap? = runCatching { toBitmap(size, size, Bitmap.Config.ARGB_8888) }.getOrNull()
}
