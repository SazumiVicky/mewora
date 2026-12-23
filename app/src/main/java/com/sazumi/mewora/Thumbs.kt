package com.sazumi.mewora

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.media.MediaMetadataRetriever
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.min
import kotlin.math.roundToInt

object SazumiThumbs {
    private val sazumi_gate = Dispatchers.IO.limitedParallelism(4)
    private val sazumi_cache = object : LruCache<String, ImageBitmap>((Runtime.getRuntime().maxMemory() / 6).toInt()) {
        override fun sizeOf(key: String, value: ImageBitmap) = value.width * value.height * 4
    }

    var sazumi_version by mutableIntStateOf(0)
        private set

    fun sazumi_peek(sazumi_media: SazumiMedia, sazumi_side: Int): ImageBitmap? =
        sazumi_cache.get("${sazumi_media.sazumi_uri}#$sazumi_side")

    suspend fun sazumi_load(sazumi_context: Context, sazumi_media: SazumiMedia, sazumi_side: Int): ImageBitmap? {
        sazumi_peek(sazumi_media, sazumi_side)?.let { return it }
        val sazumi_image = withContext(sazumi_gate) {
            runCatching {
                when (sazumi_media.sazumi_kind) {
                    SazumiKind.Photo -> sazumi_photo(sazumi_context, sazumi_media, sazumi_side)
                    SazumiKind.Video -> sazumi_frame(sazumi_context, sazumi_media, sazumi_side)
                    SazumiKind.Audio -> null
                }
            }.getOrNull()?.asImageBitmap()
        } ?: return null
        sazumi_cache.put("${sazumi_media.sazumi_uri}#$sazumi_side", sazumi_image)
        sazumi_version++
        return sazumi_image
    }

    private fun sazumi_photo(sazumi_context: Context, sazumi_media: SazumiMedia, sazumi_side: Int): Bitmap =
        ImageDecoder.decodeBitmap(
            ImageDecoder.createSource(sazumi_context.contentResolver, sazumi_media.sazumi_uri)
        ) { sazumi_decoder, sazumi_info, _ ->
            val sazumi_width = sazumi_info.size.width
            val sazumi_height = sazumi_info.size.height
            val sazumi_scale = min(1f, sazumi_side.toFloat() / min(sazumi_width, sazumi_height))
            sazumi_decoder.setTargetSize(
                (sazumi_width * sazumi_scale).roundToInt().coerceAtLeast(1),
                (sazumi_height * sazumi_scale).roundToInt().coerceAtLeast(1)
            )
        }

    private fun sazumi_frame(sazumi_context: Context, sazumi_media: SazumiMedia, sazumi_side: Int): Bitmap? {
        val sazumi_reader = MediaMetadataRetriever()
        return try {
            sazumi_reader.setDataSource(sazumi_context, sazumi_media.sazumi_uri)
            sazumi_reader.getScaledFrameAtTime(
                0,
                MediaMetadataRetriever.OPTION_CLOSEST_SYNC,
                sazumi_side * 2,
                sazumi_side * 2
            )
        } finally {
            sazumi_reader.release()
        }
    }
}

@Composable
fun sazumi_image(sazumi_media: SazumiMedia, sazumi_side: Int): State<ImageBitmap?> {
    val sazumi_context = LocalContext.current
    return produceState(SazumiThumbs.sazumi_peek(sazumi_media, sazumi_side), sazumi_media.sazumi_uri, sazumi_side) {
        value = SazumiThumbs.sazumi_load(sazumi_context, sazumi_media, sazumi_side)
    }
}
