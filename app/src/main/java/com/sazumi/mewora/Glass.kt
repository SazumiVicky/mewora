package com.sazumi.mewora

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.collectLatest

private val sazumi_shape = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp)

@RequiresApi(Build.VERSION_CODES.S)
private fun sazumi_frost(sazumi_radius: Float) = RenderEffect.createChainEffect(
    RenderEffect.createColorFilterEffect(
        ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(1.7f) })
    ),
    RenderEffect.createBlurEffect(sazumi_radius, sazumi_radius, Shader.TileMode.CLAMP)
).asComposeRenderEffect()

fun Modifier.sazumi_record(sazumi_layer: GraphicsLayer) = drawWithContent {
    sazumi_layer.record { this@drawWithContent.drawContent() }
    drawLayer(sazumi_layer)
}

@Composable
fun SazumiGlass(
    sazumi_modifier: Modifier = Modifier,
    sazumi_backdrop: GraphicsLayer? = null,
    sazumi_watch: () -> Any? = { null },
    sazumi_content: @Composable ColumnScope.() -> Unit
) {
    val sazumi_density = LocalDensity.current
    val sazumi_layer = rememberGraphicsLayer()
    val sazumi_effect = remember(sazumi_density) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            sazumi_frost(with(sazumi_density) { 24.dp.toPx() })
        } else {
            null
        }
    }
    val sazumi_blurred = sazumi_backdrop != null && sazumi_effect != null
    var sazumi_origin by remember { mutableStateOf(Offset.Zero) }
    var sazumi_frame by remember { mutableLongStateOf(0L) }
    val sazumi_latest by rememberUpdatedState(sazumi_watch)

    if (sazumi_blurred) {
        LaunchedEffect(Unit) {
            snapshotFlow { sazumi_latest() }.collectLatest {
                val sazumi_begin = withFrameNanos { it }
                do {
                    sazumi_frame = withFrameNanos { it }
                } while (sazumi_frame - sazumi_begin < 700_000_000L)
            }
        }
    }

    Column(
        sazumi_modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .onGloballyPositioned { sazumi_origin = it.positionInRoot() }
            .clip(sazumi_shape)
            .drawWithCache {
                val sazumi_tint = Color(0xFF18181A).copy(alpha = if (sazumi_blurred) 0.72f else 0.93f)
                val sazumi_sheen = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.05f), Color.Transparent),
                    endY = 42.dp.toPx()
                )
                val sazumi_rim = Brush.verticalGradient(
                    0f to Color.White.copy(alpha = 0.34f),
                    0.16f to Color.White.copy(alpha = 0.15f),
                    0.85f to Color.Transparent
                )
                val sazumi_outline = sazumi_shape.createOutline(size, layoutDirection, this)
                val sazumi_stroke = Stroke(2.dp.toPx())
                onDrawBehind {
                    sazumi_latest()
                    sazumi_frame
                    if (sazumi_backdrop != null && sazumi_effect != null) {
                        sazumi_layer.clip = true
                        sazumi_layer.renderEffect = sazumi_effect
                        sazumi_layer.record {
                            translate(-sazumi_origin.x, -sazumi_origin.y) { drawLayer(sazumi_backdrop) }
                        }
                        drawLayer(sazumi_layer)
                    }
                    drawRect(sazumi_tint)
                    drawRect(sazumi_sheen)
                    drawOutline(sazumi_outline, sazumi_rim, style = sazumi_stroke)
                }
            }
            .pointerInput(Unit) {}
            .windowInsetsPadding(WindowInsets.navigationBars),
        content = sazumi_content
    )
}
