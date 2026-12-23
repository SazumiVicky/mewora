package com.sazumi.mewora

import android.text.format.DateUtils
import android.text.format.Formatter
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import kotlin.math.abs
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private class SazumiPlayback {
    var sazumi_video by mutableStateOf<VideoView?>(null)
    var sazumi_playing by mutableStateOf(false)
    var sazumi_position by mutableIntStateOf(0)
    var sazumi_length by mutableIntStateOf(0)

    fun sazumi_sync() {
        val sazumi_view = sazumi_video ?: return
        sazumi_playing = sazumi_view.isPlaying
        sazumi_position = sazumi_view.currentPosition
        sazumi_length = sazumi_view.duration.coerceAtLeast(0)
    }

    fun sazumi_toggle() {
        val sazumi_view = sazumi_video ?: return
        if (sazumi_view.isPlaying) sazumi_view.pause() else sazumi_view.start()
        sazumi_playing = sazumi_view.isPlaying
    }

    fun sazumi_seek(sazumi_part: Float) {
        sazumi_position = (sazumi_part * sazumi_length).toInt()
        sazumi_video?.seekTo(sazumi_position)
    }
}

@Composable
fun SazumiViewer(
    sazumi_model: SazumiModel,
    sazumi_preview: SazumiPreview,
    sazumi_open: Boolean,
    sazumi_settled: Boolean
) {
    val sazumi_context = LocalContext.current
    val sazumi_items = sazumi_preview.sazumi_items
    val sazumi_pager = rememberPagerState(sazumi_preview.sazumi_index) { sazumi_items.size }
    val sazumi_playback = remember { SazumiPlayback() }
    var sazumi_bare by remember { mutableStateOf(false) }
    var sazumi_zoomed by remember { mutableStateOf(false) }
    var sazumi_asking by remember { mutableStateOf(false) }
    val sazumi_media = sazumi_items[sazumi_pager.currentPage]

    BackHandler(sazumi_open) { sazumi_model.sazumi_preview = null }

    LaunchedEffect(sazumi_playback.sazumi_video) {
        while (sazumi_playback.sazumi_video != null) {
            sazumi_playback.sazumi_sync()
            delay(250)
        }
    }

    Box(Modifier.fillMaxSize().background(Color.Black).pointerInput(Unit) {}) {
        HorizontalPager(
            sazumi_pager,
            Modifier.fillMaxSize(),
            key = { sazumi_items[it].sazumi_uri.toString() },
            userScrollEnabled = !sazumi_zoomed
        ) { sazumi_page ->
            val sazumi_item = sazumi_items[sazumi_page]
            Box(
                Modifier.fillMaxSize().graphicsLayer {
                    val sazumi_far = abs(sazumi_pager.currentPage - sazumi_page + sazumi_pager.currentPageOffsetFraction)
                    val sazumi_scale = 1f - 0.12f * sazumi_far.coerceAtMost(1f)
                    scaleX = sazumi_scale
                    scaleY = sazumi_scale
                }
            ) {
                if (sazumi_item.sazumi_kind == SazumiKind.Photo) {
                    SazumiPhoto(sazumi_item, { sazumi_zoomed = it }) { sazumi_bare = !sazumi_bare }
                } else {
                    SazumiPlayer(
                        sazumi_item,
                        sazumi_open && sazumi_settled && sazumi_page == sazumi_pager.settledPage,
                        sazumi_playback,
                        { sazumi_model.sazumi_toast("This file can't be played") }
                    ) { sazumi_bare = !sazumi_bare }
                }
            }
        }

        AnimatedVisibility(!sazumi_bare, Modifier.align(Alignment.TopCenter), fadeIn(), fadeOut()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                Arrangement.SpaceBetween,
                Alignment.CenterVertically
            ) {
                SazumiIconButton(
                    R.drawable.sazumi_ic_close,
                    "Close",
                    Modifier.background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(15.dp))
                ) { sazumi_model.sazumi_preview = null }
                Text(
                    "${sazumi_pager.currentPage + 1} of ${sazumi_items.size}",
                    Modifier
                        .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 11.dp, vertical = 6.dp),
                    sazumi_white,
                    13.sp
                )
            }
        }

        AnimatedVisibility(
            !sazumi_bare,
            Modifier.align(Alignment.BottomCenter),
            slideInVertically { it },
            slideOutVertically { it }
        ) {
            SazumiGlass {
                Column(Modifier.padding(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 16.dp)) {
                    if (sazumi_media.sazumi_kind != SazumiKind.Photo) SazumiSeek(sazumi_playback)
                    Row(
                        Modifier.fillMaxWidth(),
                        Arrangement.spacedBy(10.dp),
                        Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                sazumi_media.sazumi_kind.sazumi_one,
                                color = sazumi_white,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                remember(sazumi_media) {
                                    val sazumi_weight = Formatter.formatShortFileSize(sazumi_context, sazumi_media.sazumi_size)
                                    val sazumi_age = DateUtils.getRelativeTimeSpanString(sazumi_media.sazumi_time)
                                    "$sazumi_age, $sazumi_weight"
                                },
                                Modifier.padding(top = 3.dp),
                                sazumi_muted,
                                13.sp
                            )
                        }
                        SazumiIconButton(R.drawable.sazumi_ic_share, "Share") {
                            sazumi_context.sazumi_share(listOf(sazumi_media))
                        }
                        if (sazumi_preview.sazumi_owned) {
                            SazumiIconButton(R.drawable.sazumi_ic_delete, "Delete", sazumi_tint = sazumi_red) {
                                sazumi_asking = true
                            }
                        } else {
                            val sazumi_kept = sazumi_media.sazumi_key in sazumi_model.sazumi_keys
                            SazumiButton(
                                if (sazumi_kept) "Saved" else "Save",
                                sazumi_icon = if (sazumi_kept) R.drawable.sazumi_ic_check else R.drawable.sazumi_ic_save,
                                sazumi_enabled = !sazumi_kept && !sazumi_model.sazumi_busy
                            ) { sazumi_model.sazumi_save(listOf(sazumi_media)) }
                        }
                    }
                }
            }
        }
    }

    if (sazumi_asking) {
        SazumiConfirm(1, { sazumi_asking = false }) {
            sazumi_asking = false
            sazumi_model.sazumi_preview = null
            sazumi_model.sazumi_delete(listOf(sazumi_media))
        }
    }
}

@Composable
private fun SazumiPhoto(sazumi_media: SazumiMedia, sazumi_zoom: (Boolean) -> Unit, sazumi_tap: () -> Unit) {
    val sazumi_small by sazumi_image(sazumi_media, 360)
    val sazumi_large by sazumi_image(sazumi_media, 1440)
    var sazumi_scale by remember { mutableFloatStateOf(1f) }
    var sazumi_offset by remember { mutableStateOf(Offset.Zero) }
    var sazumi_bounds by remember { mutableStateOf(IntSize.Zero) }
    val sazumi_scope = rememberCoroutineScope()

    fun sazumi_apply(sazumi_next: Float, sazumi_move: Offset) {
        sazumi_scale = sazumi_next.coerceIn(1f, 5f)
        val sazumi_x = sazumi_bounds.width * (sazumi_scale - 1f) / 2f
        val sazumi_y = sazumi_bounds.height * (sazumi_scale - 1f) / 2f
        sazumi_offset = Offset(
            sazumi_move.x.coerceIn(-sazumi_x, sazumi_x),
            sazumi_move.y.coerceIn(-sazumi_y, sazumi_y)
        )
        sazumi_zoom(sazumi_scale > 1f)
    }

    val sazumi_gesture = rememberTransformableState { sazumi_factor, sazumi_pan, _ ->
        sazumi_apply(sazumi_scale * sazumi_factor, sazumi_offset + sazumi_pan)
    }

    Box(
        Modifier
            .fillMaxSize()
            .onSizeChanged { sazumi_bounds = it }
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        val sazumi_goal = if (sazumi_scale > 1f) 1f else 2.5f
                        sazumi_scope.launch {
                            animate(sazumi_scale, sazumi_goal, animationSpec = tween(260)) { sazumi_value, _ ->
                                sazumi_apply(sazumi_value, sazumi_offset)
                            }
                        }
                    },
                    onTap = { sazumi_tap() }
                )
            }
            .transformable(sazumi_gesture, canPan = { sazumi_scale > 1f })
    ) {
        (sazumi_large ?: sazumi_small)?.let {
            Image(
                it,
                "Photo",
                Modifier.fillMaxSize().graphicsLayer {
                    scaleX = sazumi_scale
                    scaleY = sazumi_scale
                    translationX = sazumi_offset.x
                    translationY = sazumi_offset.y
                },
                contentScale = ContentScale.Fit
            )
        }
    }
}

@Composable
private fun SazumiPlayer(
    sazumi_media: SazumiMedia,
    sazumi_active: Boolean,
    sazumi_playback: SazumiPlayback,
    sazumi_error: () -> Unit,
    sazumi_tap: () -> Unit
) {
    val sazumi_poster by sazumi_image(sazumi_media, 360)
    Box(Modifier.fillMaxSize(), Alignment.Center) {
        sazumi_poster?.let { Image(it, null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit) }
        if (sazumi_active) {
            AndroidView(
                factory = { sazumi_context ->
                    val sazumi_view = VideoView(sazumi_context)
                    sazumi_view.setOnPreparedListener { sazumi_playback.sazumi_sync() }
                    sazumi_view.setOnCompletionListener { sazumi_playback.sazumi_sync() }
                    sazumi_view.setOnErrorListener { _, _, _ -> sazumi_error(); true }
                    sazumi_view.setVideoURI(sazumi_media.sazumi_uri)
                    sazumi_view.start()
                    sazumi_playback.sazumi_video = sazumi_view
                    FrameLayout(sazumi_context).apply {
                        addView(sazumi_view, FrameLayout.LayoutParams(-1, -1, Gravity.CENTER))
                    }
                },
                modifier = Modifier.fillMaxSize(),
                onRelease = {
                    val sazumi_view = it.getChildAt(0) as VideoView
                    sazumi_view.stopPlayback()
                    if (sazumi_playback.sazumi_video === sazumi_view) sazumi_playback.sazumi_video = null
                }
            )
        }
        if (sazumi_media.sazumi_kind == SazumiKind.Audio) {
            Icon(painterResource(R.drawable.sazumi_ic_audio), null, Modifier.size(96.dp), sazumi_white)
        }
        Box(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { sazumi_tap() } })
    }
}

@Composable
private fun SazumiSeek(sazumi_playback: SazumiPlayback) {
    val sazumi_length = sazumi_playback.sazumi_length
    Row(
        Modifier.fillMaxWidth().padding(bottom = 12.dp),
        Arrangement.spacedBy(12.dp),
        Alignment.CenterVertically
    ) {
        SazumiIconButton(
            if (sazumi_playback.sazumi_playing) R.drawable.sazumi_ic_pause else R.drawable.sazumi_ic_play,
            if (sazumi_playback.sazumi_playing) "Pause" else "Play",
            sazumi_click = sazumi_playback::sazumi_toggle
        )
        Slider(
            value = if (sazumi_length > 0) (sazumi_playback.sazumi_position.toFloat() / sazumi_length).coerceIn(0f, 1f) else 0f,
            onValueChange = sazumi_playback::sazumi_seek,
            modifier = Modifier.weight(1f),
            thumb = { Box(Modifier.size(14.dp).background(sazumi_white)) },
            track = { sazumi_state ->
                Box(Modifier.fillMaxWidth().height(3.dp).background(Color.White.copy(alpha = 0.2f))) {
                    Box(Modifier.fillMaxWidth(sazumi_state.value).fillMaxHeight().background(sazumi_white))
                }
            }
        )
        Text(
            DateUtils.formatElapsedTime((sazumi_length - sazumi_playback.sazumi_position).coerceAtLeast(0) / 1000L),
            color = sazumi_muted,
            fontSize = 13.sp
        )
    }
}
