package com.sazumi.mewora

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val sazumi_base = Color(0xFF0C0C0E)
val sazumi_raised = Color(0xFF1B1B1E)
val sazumi_white = Color(0xFFF5F5F3)
val sazumi_muted = Color(0xFF9A9AA0)
val sazumi_green = Color(0xFF2BD46B)
val sazumi_red = Color(0xFFFF6B60)

private fun sazumi_font(sazumi_weight: FontWeight) = Font(
    R.font.roboto,
    sazumi_weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(sazumi_weight.weight))
)

private val sazumi_roboto = FontFamily(
    sazumi_font(FontWeight.Normal),
    sazumi_font(FontWeight.Medium),
    sazumi_font(FontWeight.Bold)
)

private val sazumi_colors = darkColorScheme(
    primary = sazumi_white,
    onPrimary = sazumi_base,
    background = sazumi_base,
    onBackground = sazumi_white,
    surface = sazumi_base,
    onSurface = sazumi_white,
    onSurfaceVariant = sazumi_muted,
    surfaceContainerHigh = sazumi_raised
)

private val sazumi_type = Typography().run {
    copy(
        headlineSmall = headlineSmall.copy(fontFamily = sazumi_roboto, fontSize = 20.sp, fontWeight = FontWeight.Bold),
        bodyLarge = TextStyle(fontFamily = sazumi_roboto, fontSize = 15.sp),
        bodyMedium = bodyMedium.copy(fontFamily = sazumi_roboto),
        labelLarge = labelLarge.copy(fontFamily = sazumi_roboto)
    )
}

@Composable
fun SazumiTheme(sazumi_content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = sazumi_colors, typography = sazumi_type, content = sazumi_content)

@Composable
fun Modifier.sazumi_press(sazumi_touch: InteractionSource, sazumi_depth: Float = 0.94f): Modifier {
    val sazumi_pressed by sazumi_touch.collectIsPressedAsState()
    val sazumi_scale by animateFloatAsState(
        if (sazumi_pressed) sazumi_depth else 1f,
        spring(dampingRatio = 0.55f, stiffness = 500f),
        label = "sazumi_press"
    )
    return graphicsLayer {
        scaleX = sazumi_scale
        scaleY = sazumi_scale
    }
}

@Composable
fun SazumiIconButton(
    @DrawableRes sazumi_icon: Int,
    sazumi_label: String,
    sazumi_modifier: Modifier = Modifier,
    sazumi_tint: Color = sazumi_white,
    sazumi_click: () -> Unit
) {
    val sazumi_touch = remember { MutableInteractionSource() }
    Box(
        Modifier
            .sazumi_press(sazumi_touch, 0.88f)
            .then(sazumi_modifier)
            .size(48.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .clickable(sazumi_touch, LocalIndication.current, role = Role.Button, onClick = sazumi_click),
        Alignment.Center
    ) {
        Icon(painterResource(sazumi_icon), sazumi_label, Modifier.size(21.dp), sazumi_tint)
    }
}

@Composable
fun SazumiButton(
    sazumi_text: String,
    sazumi_modifier: Modifier = Modifier,
    @DrawableRes sazumi_icon: Int? = null,
    sazumi_enabled: Boolean = true,
    sazumi_click: () -> Unit
) {
    val sazumi_touch = remember { MutableInteractionSource() }
    val sazumi_ink by animateColorAsState(if (sazumi_enabled) sazumi_base else sazumi_muted, label = "sazumi_ink")
    val sazumi_fill by animateColorAsState(
        if (sazumi_enabled) sazumi_white else Color.White.copy(alpha = 0.08f),
        label = "sazumi_fill"
    )
    Row(
        Modifier
            .sazumi_press(sazumi_touch)
            .then(sazumi_modifier)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(sazumi_fill)
            .clickable(sazumi_touch, LocalIndication.current, sazumi_enabled, role = Role.Button, onClick = sazumi_click)
            .animateContentSize()
            .padding(horizontal = 20.dp),
        Arrangement.spacedBy(9.dp, Alignment.CenterHorizontally),
        Alignment.CenterVertically
    ) {
        if (sazumi_icon != null) Icon(painterResource(sazumi_icon), null, Modifier.size(19.dp), sazumi_ink)
        Text(sazumi_text, color = sazumi_ink, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}

@Composable
fun SazumiConfirm(sazumi_count: Int, sazumi_cancel: () -> Unit, sazumi_accept: () -> Unit) = AlertDialog(
    onDismissRequest = sazumi_cancel,
    title = { Text(if (sazumi_count == 1) "Delete this item?" else "Delete $sazumi_count items?") },
    text = { Text("It will be removed from your gallery for good.") },
    confirmButton = { TextButton(sazumi_accept) { Text("Delete", color = sazumi_red) } },
    dismissButton = { TextButton(sazumi_cancel) { Text("Keep", color = sazumi_white) } }
)

fun Context.sazumi_share(sazumi_items: List<SazumiMedia>) {
    if (sazumi_items.isEmpty()) return
    val sazumi_types = sazumi_items.map { it.sazumi_mime }.distinct()
    val sazumi_intent = if (sazumi_items.size == 1) {
        Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_STREAM, sazumi_items[0].sazumi_uri)
    } else {
        Intent(Intent.ACTION_SEND_MULTIPLE)
            .putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(sazumi_items.map { it.sazumi_uri }))
    }
    sazumi_intent
        .setType(sazumi_types.singleOrNull() ?: "*/*")
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    runCatching { startActivity(Intent.createChooser(sazumi_intent, null)) }
}

fun Context.sazumi_launch(sazumi_source: SazumiSource) {
    packageManager.getLaunchIntentForPackage(sazumi_source.sazumi_package)?.let { startActivity(it) }
}

fun Context.sazumi_web() {
    runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://sazu.me"))) }
}
