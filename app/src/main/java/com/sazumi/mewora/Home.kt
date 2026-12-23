package com.sazumi.mewora

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class SazumiTab(val sazumi_label: String, @DrawableRes val sazumi_icon: Int) {
    Statuses("Statuses", R.drawable.sazumi_ic_status),
    Saved("Saved", R.drawable.sazumi_ic_save),
    About("About", R.drawable.sazumi_ic_about)
}

@Composable
fun SazumiHome(sazumi_model: SazumiModel, sazumi_source: SazumiSource) {
    val sazumi_context = LocalContext.current
    val sazumi_backdrop = rememberGraphicsLayer()
    val sazumi_status_grid = rememberLazyGridState()
    val sazumi_saved_grid = rememberLazyGridState()
    val sazumi_about_scroll = rememberScrollState()
    var sazumi_tab by rememberSaveable { mutableStateOf(SazumiTab.Statuses) }
    var sazumi_picked by remember { mutableStateOf(emptySet<Uri>()) }
    var sazumi_asking by remember { mutableStateOf(false) }

    val sazumi_owned = sazumi_tab == SazumiTab.Saved
    val sazumi_all = if (sazumi_owned) sazumi_model.sazumi_saved else sazumi_model.sazumi_statuses
    val sazumi_chosen = remember(sazumi_all, sazumi_picked) { sazumi_all.filter { it.sazumi_uri in sazumi_picked } }

    BackHandler {
        when {
            sazumi_chosen.isNotEmpty() -> sazumi_picked = emptySet()
            sazumi_tab != SazumiTab.Statuses -> sazumi_tab = SazumiTab.Statuses
            else -> sazumi_model.sazumi_leave()
        }
    }

    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().sazumi_record(sazumi_backdrop).background(sazumi_base)) {
            val sazumi_safe = WindowInsets.safeDrawing.asPaddingValues()
            val sazumi_direction = LocalLayoutDirection.current
            val sazumi_padding = PaddingValues(
                start = sazumi_safe.calculateStartPadding(sazumi_direction) + 14.dp,
                top = sazumi_safe.calculateTopPadding() + 18.dp,
                end = sazumi_safe.calculateEndPadding(sazumi_direction) + 14.dp,
                bottom = sazumi_safe.calculateBottomPadding() + 104.dp
            )
            AnimatedContent(
                sazumi_tab,
                Modifier.fillMaxSize(),
                transitionSpec = {
                    val sazumi_side = if (targetState.ordinal > initialState.ordinal) 1 else -1
                    (fadeIn(tween(240)) + slideInHorizontally(tween(320)) { it / 6 * sazumi_side }) togetherWith
                        (fadeOut(tween(140)) + slideOutHorizontally(tween(320)) { -it / 6 * sazumi_side })
                },
                label = "sazumi_tab"
            ) { sazumi_shown ->
                if (sazumi_shown == SazumiTab.About) {
                    Column(
                        Modifier.fillMaxSize().verticalScroll(sazumi_about_scroll).padding(sazumi_padding)
                    ) { SazumiAbout() }
                } else {
                    val sazumi_mine = sazumi_shown == SazumiTab.Saved
                    SazumiGallery(
                        sazumi_model,
                        sazumi_source,
                        sazumi_mine,
                        if (sazumi_mine) sazumi_saved_grid else sazumi_status_grid,
                        sazumi_padding,
                        sazumi_picked,
                        sazumi_chosen.isNotEmpty()
                    ) {
                        sazumi_picked = if (it in sazumi_picked) sazumi_picked - it else sazumi_picked + it
                    }
                }
            }
        }

        SazumiGlass(
            Modifier.align(Alignment.BottomCenter),
            sazumi_backdrop,
            {
                listOf(
                    sazumi_status_grid.firstVisibleItemIndex,
                    sazumi_status_grid.firstVisibleItemScrollOffset,
                    sazumi_saved_grid.firstVisibleItemIndex,
                    sazumi_saved_grid.firstVisibleItemScrollOffset,
                    sazumi_about_scroll.value,
                    SazumiThumbs.sazumi_version,
                    sazumi_tab,
                    sazumi_picked.size,
                    sazumi_all.size
                )
            }
        ) {
            AnimatedContent(
                sazumi_chosen.size,
                Modifier.fillMaxWidth().height(80.dp).padding(horizontal = 18.dp),
                transitionSpec = {
                    (fadeIn(tween(200)) + slideInVertically(tween(260)) { it / 2 }) togetherWith
                        (fadeOut(tween(120)) + slideOutVertically(tween(200)) { -it / 2 })
                },
                contentKey = { it == 0 },
                label = "sazumi_bar"
            ) { sazumi_count ->
                if (sazumi_count == 0) {
                    SazumiTabs(sazumi_tab) { sazumi_tab = it }
                } else {
                    Row(
                        Modifier.fillMaxSize(),
                        Arrangement.spacedBy(10.dp),
                        Alignment.CenterVertically
                    ) {
                        SazumiIconButton(R.drawable.sazumi_ic_close, "Clear selection") { sazumi_picked = emptySet() }
                        Text(
                            "$sazumi_count selected",
                            Modifier.weight(1f).padding(start = 4.dp),
                            sazumi_white,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        SazumiIconButton(R.drawable.sazumi_ic_share, "Share") { sazumi_context.sazumi_share(sazumi_chosen) }
                        if (sazumi_owned) {
                            SazumiIconButton(R.drawable.sazumi_ic_delete, "Delete", sazumi_tint = sazumi_red) {
                                sazumi_asking = true
                            }
                        } else {
                            SazumiButton(
                                "Save",
                                sazumi_icon = R.drawable.sazumi_ic_save,
                                sazumi_enabled = !sazumi_model.sazumi_busy
                            ) {
                                sazumi_model.sazumi_save(sazumi_chosen)
                                sazumi_picked = emptySet()
                            }
                        }
                    }
                }
            }
        }
    }

    if (sazumi_asking) {
        SazumiConfirm(sazumi_chosen.size, { sazumi_asking = false }) {
            sazumi_model.sazumi_delete(sazumi_chosen)
            sazumi_picked = emptySet()
            sazumi_asking = false
        }
    }
}

@Composable
private fun SazumiGallery(
    sazumi_model: SazumiModel,
    sazumi_source: SazumiSource,
    sazumi_owned: Boolean,
    sazumi_grid: LazyGridState,
    sazumi_padding: PaddingValues,
    sazumi_picked: Set<Uri>,
    sazumi_selecting: Boolean,
    sazumi_toggle: (Uri) -> Unit
) {
    val sazumi_context = LocalContext.current
    val sazumi_column = if (LocalConfiguration.current.screenWidthDp >= 600) 148.dp else 104.dp
    var sazumi_filter by rememberSaveable { mutableStateOf<SazumiKind?>(null) }
    val sazumi_all = if (sazumi_owned) sazumi_model.sazumi_saved else sazumi_model.sazumi_statuses
    val sazumi_items = remember(sazumi_all, sazumi_filter) {
        sazumi_all.filter { sazumi_filter == null || it.sazumi_kind == sazumi_filter }
    }

    PullToRefreshBox(
        sazumi_model.sazumi_pulling,
        { sazumi_model.sazumi_refresh(true) },
        Modifier.fillMaxSize()
    ) {
        LazyVerticalGrid(
            GridCells.Adaptive(sazumi_column),
            Modifier.fillMaxSize(),
            sazumi_grid,
            sazumi_padding,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item("sazumi_header", { GridItemSpan(maxLineSpan) }) {
                Column {
                    SazumiHeader(
                        if (sazumi_owned) "Saved" else sazumi_source.sazumi_title,
                        if (sazumi_owned) "In your gallery, Mewora album" else "Viewed in the last 24 hours",
                        sazumi_all,
                        sazumi_filter,
                        { sazumi_filter = it },
                        sazumi_model::sazumi_leave
                    )
                    if (!sazumi_owned && sazumi_all.isNotEmpty()) {
                        SazumiHint(sazumi_source) { sazumi_context.sazumi_launch(sazumi_source) }
                    }
                }
            }
            if (sazumi_items.isEmpty() && (sazumi_owned || sazumi_model.sazumi_ready)) {
                item("sazumi_empty", { GridItemSpan(maxLineSpan) }) {
                    SazumiEmpty(
                        sazumi_owned,
                        sazumi_source,
                        sazumi_filter.takeIf { sazumi_all.isNotEmpty() }
                    ) { sazumi_context.sazumi_launch(sazumi_source) }
                }
            }
            itemsIndexed(
                sazumi_items,
                { _, sazumi_media -> sazumi_media.sazumi_uri.toString() },
                contentType = { _, _ -> "sazumi_tile" }
            ) { sazumi_index, sazumi_media ->
                SazumiTile(
                    sazumi_media,
                    sazumi_media.sazumi_uri in sazumi_picked,
                    !sazumi_owned && sazumi_media.sazumi_key in sazumi_model.sazumi_keys,
                    Modifier.animateItem(),
                    {
                        if (sazumi_selecting) {
                            sazumi_toggle(sazumi_media.sazumi_uri)
                        } else {
                            sazumi_model.sazumi_preview = SazumiPreview(sazumi_items, sazumi_index, sazumi_owned)
                        }
                    },
                    { sazumi_toggle(sazumi_media.sazumi_uri) }
                )
            }
        }
    }
}

@Composable
private fun SazumiHint(sazumi_source: SazumiSource, sazumi_launch: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 2.dp, bottom = 10.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(sazumi_raised)
            .padding(start = 18.dp, top = 14.dp, end = 14.dp, bottom = 14.dp),
        Arrangement.spacedBy(14.dp),
        Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("Missing something?", color = sazumi_white, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(4.dp))
            Text(
                "Watch the photo, video or voice status in ${sazumi_source.sazumi_title} first. It then shows up here to download.",
                color = sazumi_muted,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
        }
        SazumiButton("Open", sazumi_click = sazumi_launch)
    }
}

@Composable
private fun SazumiTabs(sazumi_tab: SazumiTab, sazumi_change: (SazumiTab) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize(), Alignment.CenterStart) {
        val sazumi_step = maxWidth / SazumiTab.entries.size
        val sazumi_slide by animateDpAsState(
            sazumi_step * sazumi_tab.ordinal,
            spring(dampingRatio = 0.72f, stiffness = 380f),
            label = "sazumi_slide"
        )
        Box(
            Modifier
                .offset { IntOffset(sazumi_slide.roundToPx(), 0) }
                .width(sazumi_step)
                .height(64.dp)
                .padding(horizontal = 4.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White.copy(alpha = 0.09f))
        ) {
            Box(Modifier.align(Alignment.TopEnd).padding(11.dp).size(6.dp).background(sazumi_green))
        }
        Row(Modifier.fillMaxWidth()) {
            SazumiTab.entries.forEach { SazumiTabItem(it, it == sazumi_tab) { sazumi_change(it) } }
        }
    }
}

@Composable
private fun RowScope.SazumiTabItem(sazumi_tab: SazumiTab, sazumi_active: Boolean, sazumi_click: () -> Unit) {
    val sazumi_touch = remember { MutableInteractionSource() }
    val sazumi_tint by animateColorAsState(if (sazumi_active) sazumi_white else sazumi_muted, label = "sazumi_tint")
    Column(
        Modifier
            .weight(1f)
            .height(64.dp)
            .selectable(sazumi_active, sazumi_touch, null, role = Role.Tab, onClick = sazumi_click)
            .sazumi_press(sazumi_touch, 0.9f),
        Arrangement.Center,
        Alignment.CenterHorizontally
    ) {
        Icon(painterResource(sazumi_tab.sazumi_icon), null, Modifier.size(23.dp), sazumi_tint)
        Spacer(Modifier.height(5.dp))
        Text(sazumi_tab.sazumi_label, color = sazumi_tint, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}

@Composable
private fun SazumiHeader(
    sazumi_title: String,
    sazumi_note: String,
    sazumi_all: List<SazumiMedia>,
    sazumi_filter: SazumiKind?,
    sazumi_change: (SazumiKind?) -> Unit,
    sazumi_switch: () -> Unit
) {
    val sazumi_counts = remember(sazumi_all) { sazumi_all.groupingBy { it.sazumi_kind }.eachCount() }
    Column(Modifier.padding(horizontal = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    sazumi_title,
                    color = sazumi_white,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Text(sazumi_note, color = sazumi_muted, fontSize = 14.sp)
            }
            Spacer(Modifier.width(12.dp))
            SazumiIconButton(R.drawable.sazumi_ic_swap, "Switch app", sazumi_click = sazumi_switch)
        }
        Row(
            Modifier.padding(top = 12.dp, bottom = 6.dp).horizontalScroll(rememberScrollState()),
            Arrangement.spacedBy(8.dp)
        ) {
            SazumiFilter("All", sazumi_all.size, sazumi_filter == null) { sazumi_change(null) }
            SazumiKind.entries.filter { it in sazumi_counts || it == sazumi_filter }.forEach {
                SazumiFilter(it.sazumi_many, sazumi_counts[it] ?: 0, sazumi_filter == it) { sazumi_change(it) }
            }
        }
    }
}

@Composable
private fun SazumiFilter(sazumi_label: String, sazumi_count: Int, sazumi_active: Boolean, sazumi_click: () -> Unit) {
    val sazumi_touch = remember { MutableInteractionSource() }
    val sazumi_fill by animateColorAsState(if (sazumi_active) sazumi_white else sazumi_raised, label = "sazumi_fill")
    val sazumi_ink by animateColorAsState(if (sazumi_active) sazumi_base else sazumi_white, label = "sazumi_ink")
    Row(
        Modifier
            .sazumi_press(sazumi_touch)
            .height(44.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(sazumi_fill)
            .selectable(sazumi_active, sazumi_touch, LocalIndication.current, role = Role.Tab, onClick = sazumi_click)
            .padding(horizontal = 16.dp),
        Arrangement.spacedBy(7.dp),
        Alignment.CenterVertically
    ) {
        Text(sazumi_label, color = sazumi_ink, fontWeight = FontWeight.Medium)
        Text("$sazumi_count", color = sazumi_ink.copy(alpha = 0.65f), fontSize = 13.sp)
    }
}

@Composable
private fun SazumiTile(
    sazumi_media: SazumiMedia,
    sazumi_selected: Boolean,
    sazumi_kept: Boolean,
    sazumi_modifier: Modifier,
    sazumi_click: () -> Unit,
    sazumi_hold: () -> Unit
) {
    val sazumi_picture by sazumi_image(sazumi_media, 360)
    val sazumi_corner = RoundedCornerShape(14.dp)
    val sazumi_touch = remember { MutableInteractionSource() }
    val sazumi_reveal by animateFloatAsState(if (sazumi_picture != null) 1f else 0f, tween(320), label = "sazumi_reveal")
    val sazumi_shrink by animateFloatAsState(
        if (sazumi_selected) 0.9f else 1f,
        spring(dampingRatio = 0.6f, stiffness = 450f),
        label = "sazumi_shrink"
    )
    Box(
        sazumi_modifier
            .sazumi_press(sazumi_touch, 0.95f)
            .graphicsLayer {
                scaleX = sazumi_shrink
                scaleY = sazumi_shrink
            }
            .fillMaxWidth()
            .aspectRatio(0.75f)
            .clip(sazumi_corner)
            .background(sazumi_raised)
            .combinedClickable(sazumi_touch, LocalIndication.current, onLongClick = sazumi_hold, onClick = sazumi_click)
            .semantics {
                contentDescription = sazumi_media.sazumi_kind.sazumi_one + if (sazumi_kept) ", saved" else ""
                selected = sazumi_selected
            }
    ) {
        sazumi_picture?.let {
            Image(
                it,
                null,
                Modifier.fillMaxSize().graphicsLayer {
                    alpha = sazumi_reveal
                    scaleX = 1.12f - 0.12f * sazumi_reveal
                    scaleY = 1.12f - 0.12f * sazumi_reveal
                },
                contentScale = ContentScale.Crop
            )
        }
        when (sazumi_media.sazumi_kind) {
            SazumiKind.Photo -> Unit
            SazumiKind.Video -> Box(
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(7.dp)
                    .size(26.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.6f)),
                Alignment.Center
            ) { Icon(painterResource(R.drawable.sazumi_ic_play), null, Modifier.size(12.dp), Color.White) }
            SazumiKind.Audio -> Icon(
                painterResource(R.drawable.sazumi_ic_audio),
                null,
                Modifier.align(Alignment.Center).size(34.dp),
                sazumi_white
            )
        }
        if (sazumi_selected) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .border(3.dp, sazumi_white, sazumi_corner)
            )
        }
        AnimatedVisibility(
            sazumi_selected || sazumi_kept,
            Modifier.align(Alignment.TopEnd),
            scaleIn(spring(dampingRatio = 0.5f, stiffness = 500f)),
            scaleOut()
        ) {
            Box(
                Modifier
                    .padding(8.dp)
                    .size(20.dp)
                    .background(if (sazumi_selected) sazumi_white else sazumi_green),
                Alignment.Center
            ) { Icon(painterResource(R.drawable.sazumi_ic_check), null, Modifier.size(14.dp), sazumi_base) }
        }
    }
}

@Composable
private fun SazumiEmpty(
    sazumi_owned: Boolean,
    sazumi_source: SazumiSource,
    sazumi_filter: SazumiKind?,
    sazumi_launch: () -> Unit
) {
    Column(Modifier.padding(start = 4.dp, top = 40.dp, end = 4.dp).widthIn(max = 460.dp)) {
        Text(
            when {
                sazumi_filter != null -> "No ${sazumi_filter.sazumi_many.lowercase()} here"
                sazumi_owned -> "Nothing saved yet"
                else -> "Watch a status first"
            },
            color = sazumi_white,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        if (sazumi_owned) {
            Text(
                "Open a status and tap Save. It goes straight to your gallery and stays there.",
                color = sazumi_muted,
                lineHeight = 22.sp
            )
        } else {
            Text(
                "Mewora can only show what you have already viewed.",
                color = sazumi_muted,
                lineHeight = 22.sp
            )
            Spacer(Modifier.height(18.dp))
            SazumiStep("1", "Open ${sazumi_source.sazumi_title} and go to Updates.")
            SazumiStep("2", "Watch the photo, video or voice status you want.")
            SazumiStep("3", "Come back here. It shows up, ready to download.")
            Spacer(Modifier.height(20.dp))
            SazumiButton("Open ${sazumi_source.sazumi_title}", sazumi_click = sazumi_launch)
        }
    }
}

@Composable
private fun SazumiStep(sazumi_number: String, sazumi_text: String) {
    Row(Modifier.padding(vertical = 8.dp), Arrangement.spacedBy(14.dp)) {
        Text(sazumi_number, color = sazumi_green, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold)
        Text(sazumi_text, color = sazumi_white, fontSize = 16.sp, lineHeight = 22.sp)
    }
}

@Composable
private fun SazumiAbout() {
    Column(Modifier.widthIn(max = 560.dp), Arrangement.spacedBy(10.dp)) {
        Row(
            Modifier.padding(start = 4.dp, top = 6.dp, bottom = 14.dp),
            Arrangement.spacedBy(16.dp),
            Alignment.CenterVertically
        ) {
            Image(painterResource(R.drawable.sazumi_mark), null, Modifier.size(76.dp))
            Column {
                Text("Mewora", color = sazumi_white, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(3.dp))
                Text("Version ${BuildConfig.VERSION_NAME}", color = sazumi_muted, fontSize = 14.sp)
            }
        }
        SazumiMaker()
        SazumiPanel("How it works") {
            SazumiStep("1", "Watch a photo, video or voice status in WhatsApp.")
            SazumiStep("2", "Open Mewora. The status is already here.")
            SazumiStep("3", "Tap Save to keep it in your gallery.")
        }
        SazumiPanel("Good to know") {
            SazumiFact("Saved files", "Pictures, Movies and Music, in a Mewora folder")
            SazumiFact("Privacy", "Mewora has no internet access and only reads the folder you allow")
            SazumiFact("Reposting", "Ask the owner before you share their status")
        }
        Text(
            "Not affiliated with WhatsApp or Meta.",
            Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
            sazumi_muted,
            13.sp
        )
    }
}

@Composable
private fun SazumiMaker() {
    val sazumi_context = LocalContext.current
    val sazumi_touch = remember { MutableInteractionSource() }
    Row(
        Modifier
            .sazumi_press(sazumi_touch, 0.97f)
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(sazumi_white)
            .clickable(
                sazumi_touch,
                LocalIndication.current,
                onClickLabel = "Open sazu.me",
                role = Role.Button
            ) { sazumi_context.sazumi_web() }
            .padding(horizontal = 20.dp, vertical = 18.dp),
        Arrangement.spacedBy(14.dp),
        Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("Made by Viki", color = sazumi_base, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("PT Sazumi Cloud Inc.", color = sazumi_base.copy(alpha = 0.7f), fontSize = 14.sp)
        }
        Text("sazu.me", color = sazumi_base, fontWeight = FontWeight.Medium)
        Icon(painterResource(R.drawable.sazumi_ic_out), null, Modifier.size(22.dp), sazumi_base)
    }
}

@Composable
private fun SazumiPanel(sazumi_title: String, sazumi_content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(sazumi_raised)
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Text(sazumi_title, color = sazumi_white, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        sazumi_content()
    }
}

@Composable
private fun SazumiFact(sazumi_label: String, sazumi_value: String) {
    Column(Modifier.padding(vertical = 8.dp)) {
        Text(sazumi_label, color = sazumi_muted, fontSize = 13.sp)
        Spacer(Modifier.height(3.dp))
        Text(sazumi_value, color = sazumi_white, lineHeight = 21.sp)
    }
}
