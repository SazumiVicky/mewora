package com.sazumi.mewora

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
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
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding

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
    var sazumi_filter by rememberSaveable { mutableStateOf<SazumiKind?>(null) }
    var sazumi_picked by remember { mutableStateOf(emptySet<Uri>()) }
    var sazumi_asking by remember { mutableStateOf(false) }

    val sazumi_owned = sazumi_tab == SazumiTab.Saved
    val sazumi_all = if (sazumi_owned) sazumi_model.sazumi_saved else sazumi_model.sazumi_statuses
    val sazumi_items = remember(sazumi_all, sazumi_filter) {
        sazumi_all.filter { sazumi_filter == null || it.sazumi_kind == sazumi_filter }
    }
    val sazumi_chosen = remember(sazumi_all, sazumi_picked) { sazumi_all.filter { it.sazumi_uri in sazumi_picked } }
    val sazumi_grid = if (sazumi_owned) sazumi_saved_grid else sazumi_status_grid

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
            if (sazumi_tab == SazumiTab.About) {
                Column(
                    Modifier.fillMaxSize().verticalScroll(sazumi_about_scroll).padding(sazumi_padding)
                ) { SazumiAbout() }
            } else {
                PullToRefreshBox(
                    sazumi_model.sazumi_pulling,
                    { sazumi_model.sazumi_refresh(true) },
                    Modifier.fillMaxSize()
                ) {
                    LazyVerticalGrid(
                        GridCells.Adaptive(108.dp),
                        Modifier.fillMaxSize(),
                        sazumi_grid,
                        sazumi_padding,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        item("sazumi_header", { GridItemSpan(maxLineSpan) }) {
                            SazumiHeader(
                                if (sazumi_owned) "Saved" else sazumi_source.sazumi_title,
                                if (sazumi_owned) "In your gallery, Mewora album" else "Viewed in the last 24 hours",
                                sazumi_all,
                                sazumi_filter,
                                { sazumi_filter = it },
                                { sazumi_picked = emptySet(); sazumi_model.sazumi_leave() }
                            )
                        }
                        if (sazumi_items.isEmpty() && (sazumi_owned || sazumi_model.sazumi_ready)) {
                            item("sazumi_empty", { GridItemSpan(maxLineSpan) }) {
                                SazumiEmpty(sazumi_owned, sazumi_source) { sazumi_context.sazumi_launch(sazumi_source) }
                            }
                        }
                        itemsIndexed(
                            sazumi_items,
                            { _, sazumi_media -> sazumi_media.sazumi_uri.toString() },
                            contentType = { _, _ -> "sazumi_tile" }
                        ) { sazumi_index, sazumi_media ->
                            val sazumi_uri = sazumi_media.sazumi_uri
                            val sazumi_toggle = {
                                sazumi_picked =
                                    if (sazumi_uri in sazumi_picked) sazumi_picked - sazumi_uri else sazumi_picked + sazumi_uri
                            }
                            SazumiTile(
                                sazumi_media,
                                sazumi_uri in sazumi_picked,
                                !sazumi_owned && sazumi_media.sazumi_key in sazumi_model.sazumi_keys,
                                {
                                    if (sazumi_chosen.isNotEmpty()) {
                                        sazumi_toggle()
                                    } else {
                                        sazumi_model.sazumi_preview = SazumiPreview(sazumi_items, sazumi_index, sazumi_owned)
                                    }
                                },
                                sazumi_toggle
                            )
                        }
                    }
                }
            }
        }

        SazumiGlass(
            Modifier.align(Alignment.BottomCenter),
            sazumi_backdrop,
            {
                sazumi_grid.firstVisibleItemIndex
                sazumi_grid.firstVisibleItemScrollOffset
                sazumi_about_scroll.value
                SazumiThumbs.sazumi_version
            }
        ) {
            Row(
                Modifier.fillMaxWidth().height(80.dp).padding(horizontal = 18.dp),
                Arrangement.spacedBy(10.dp),
                Alignment.CenterVertically
            ) {
                if (sazumi_chosen.isEmpty()) {
                    SazumiTab.entries.forEach {
                        SazumiTabItem(it, it == sazumi_tab) {
                            sazumi_tab = it
                            sazumi_filter = null
                        }
                    }
                } else {
                    SazumiIconButton(R.drawable.sazumi_ic_close, "Clear selection") { sazumi_picked = emptySet() }
                    Text(
                        "${sazumi_chosen.size} selected",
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
                        SazumiButton("Save", sazumi_icon = R.drawable.sazumi_ic_save, sazumi_enabled = !sazumi_model.sazumi_busy) {
                            sazumi_model.sazumi_save(sazumi_chosen)
                            sazumi_picked = emptySet()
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
private fun RowScope.SazumiTabItem(sazumi_tab: SazumiTab, sazumi_active: Boolean, sazumi_click: () -> Unit) {
    val sazumi_tint = if (sazumi_active) sazumi_white else sazumi_muted
    Column(
        Modifier
            .weight(1f)
            .height(64.dp)
            .clip(RoundedCornerShape(20.dp))
            .selectable(sazumi_active, role = Role.Tab, onClick = sazumi_click),
        Arrangement.Center,
        Alignment.CenterHorizontally
    ) {
        Icon(painterResource(sazumi_tab.sazumi_icon), null, Modifier.size(23.dp), sazumi_tint)
        Spacer(Modifier.height(5.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(sazumi_tab.sazumi_label, color = sazumi_tint, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1)
            if (sazumi_active) {
                Spacer(Modifier.width(4.dp))
                Box(Modifier.size(5.dp).background(sazumi_green))
            }
        }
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
            Arrangement.spacedBy(20.dp)
        ) {
            SazumiFilter("All", sazumi_all.size, sazumi_filter == null) { sazumi_change(null) }
            SazumiKind.entries.forEach {
                SazumiFilter(it.sazumi_many, sazumi_counts[it] ?: 0, sazumi_filter == it) { sazumi_change(it) }
            }
        }
    }
}

@Composable
private fun SazumiFilter(sazumi_label: String, sazumi_count: Int, sazumi_active: Boolean, sazumi_click: () -> Unit) {
    Row(
        Modifier
            .height(48.dp)
            .selectable(sazumi_active, role = Role.Tab, onClick = sazumi_click),
        Arrangement.spacedBy(5.dp),
        Alignment.CenterVertically
    ) {
        Text(
            sazumi_label,
            color = if (sazumi_active) sazumi_white else sazumi_muted,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
        Text("$sazumi_count", color = if (sazumi_active) sazumi_green else sazumi_muted, fontSize = 13.sp)
    }
}

@Composable
private fun SazumiTile(
    sazumi_media: SazumiMedia,
    sazumi_selected: Boolean,
    sazumi_kept: Boolean,
    sazumi_click: () -> Unit,
    sazumi_hold: () -> Unit
) {
    val sazumi_picture by sazumi_image(sazumi_media, 360)
    val sazumi_corner = RoundedCornerShape(12.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(0.75f)
            .clip(sazumi_corner)
            .background(sazumi_raised)
            .combinedClickable(onLongClick = sazumi_hold, onClick = sazumi_click)
            .semantics {
                contentDescription = sazumi_media.sazumi_kind.sazumi_one + if (sazumi_kept) ", saved" else ""
                selected = sazumi_selected
            }
    ) {
        sazumi_picture?.let { Image(it, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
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
        if (sazumi_selected || sazumi_kept) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(20.dp)
                    .background(if (sazumi_selected) sazumi_white else sazumi_green),
                Alignment.Center
            ) { Icon(painterResource(R.drawable.sazumi_ic_check), null, Modifier.size(14.dp), sazumi_base) }
        }
    }
}

@Composable
private fun SazumiEmpty(sazumi_owned: Boolean, sazumi_source: SazumiSource, sazumi_launch: () -> Unit) {
    Column(Modifier.padding(start = 4.dp, top = 56.dp, end = 4.dp).widthIn(max = 420.dp)) {
        Text(
            if (sazumi_owned) "Nothing saved yet" else "No statuses here yet",
            color = sazumi_white,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            if (sazumi_owned) {
                "Open a status and tap Save. It goes straight to your gallery and stays there."
            } else {
                "Watch a status in ${sazumi_source.sazumi_title} first, then come back. It will be waiting here."
            },
            color = sazumi_muted,
            lineHeight = 22.sp
        )
        if (!sazumi_owned) {
            Spacer(Modifier.height(20.dp))
            SazumiButton("Open ${sazumi_source.sazumi_title}", sazumi_click = sazumi_launch)
        }
    }
}

@Composable
private fun SazumiAbout() {
    Column(Modifier.padding(horizontal = 4.dp).widthIn(max = 520.dp)) {
        Spacer(Modifier.height(24.dp))
        Image(
            painterResource(R.drawable.sazumi_mark),
            null,
            Modifier.width(156.dp).aspectRatio(57.5f / 24f)
        )
        Spacer(Modifier.height(28.dp))
        Text("Mewora", color = sazumi_white, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(3.dp))
        Text("Version ${BuildConfig.VERSION_NAME}", color = sazumi_muted, fontSize = 14.sp)
        Spacer(Modifier.height(28.dp))
        SazumiFact("Made by", "Viki")
        SazumiFact("Published by", "PT Sazumi Cloud Inc.")
        SazumiFact("Saves to", "Pictures, Movies and Music, in a Mewora folder")
        SazumiFact("Privacy", "Works offline. Mewora has no internet access and only reads the folder you allow.")
        Spacer(Modifier.height(20.dp))
        Text(
            "Ask the owner before you repost their status. Mewora is not affiliated with WhatsApp or Meta.",
            color = sazumi_muted,
            fontSize = 13.sp,
            lineHeight = 19.sp
        )
    }
}

@Composable
private fun SazumiFact(sazumi_label: String, sazumi_value: String) {
    Column(Modifier.padding(vertical = 10.dp)) {
        Text(sazumi_label, color = sazumi_muted, fontSize = 13.sp)
        Spacer(Modifier.height(3.dp))
        Text(sazumi_value, color = sazumi_white, fontSize = 16.sp, lineHeight = 22.sp)
    }
}
