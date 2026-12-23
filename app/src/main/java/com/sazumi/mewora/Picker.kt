package com.sazumi.mewora

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp

private val sazumi_echo = listOf(1f, 0.34f, 0.24f, 0.17f, 0.12f, 0.08f, 0.05f)

@Composable
fun SazumiPicker(sazumi_model: SazumiModel) {
    val sazumi_backdrop = rememberGraphicsLayer()
    var sazumi_waiting by rememberSaveable { mutableStateOf(SazumiSource.Personal) }
    val sazumi_folder = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) {
        if (it != null) sazumi_model.sazumi_grant(sazumi_waiting, it)
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val sazumi_width = min(maxWidth - 48.dp, 420.dp)
        val sazumi_limit = maxHeight * 0.86f

        Column(
            Modifier
                .fillMaxSize()
                .sazumi_record(sazumi_backdrop)
                .background(sazumi_base)
                .clipToBounds()
                .statusBarsPadding()
                .padding(start = 24.dp, top = 40.dp)
                .wrapContentHeight(Alignment.Top, unbounded = true),
            Arrangement.spacedBy(26.dp)
        ) {
            sazumi_echo.forEachIndexed { sazumi_index, sazumi_alpha ->
                Image(
                    painterResource(R.drawable.sazumi_mark),
                    if (sazumi_index == 0) "Mewora" else null,
                    Modifier.width(sazumi_width).aspectRatio(57.5f / 24f),
                    alpha = sazumi_alpha
                )
            }
        }

        SazumiGlass(
            Modifier.align(Alignment.BottomCenter).heightIn(max = sazumi_limit),
            sazumi_backdrop
        ) {
            Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(start = 20.dp, top = 28.dp, end = 20.dp, bottom = 18.dp)
            ) {
                Text(
                    "Which app do you use?",
                    Modifier.padding(horizontal = 4.dp),
                    sazumi_white,
                    26.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Mewora opens its status folder for you. The first time, tap Use this folder and then Allow.",
                    Modifier.padding(horizontal = 4.dp),
                    sazumi_muted,
                    lineHeight = 21.sp
                )
                Spacer(Modifier.height(20.dp))
                SazumiSource.entries.forEach { sazumi_source ->
                    val sazumi_linked = sazumi_source in sazumi_model.sazumi_linked
                    SazumiChoice(
                        sazumi_source.sazumi_title,
                        when {
                            sazumi_linked -> "Ready"
                            sazumi_source in sazumi_model.sazumi_installed -> "Tap to connect"
                            else -> "Not installed"
                        },
                        sazumi_linked,
                        sazumi_linked || sazumi_source in sazumi_model.sazumi_installed
                    ) {
                        if (sazumi_linked) {
                            sazumi_model.sazumi_open(sazumi_source)
                        } else {
                            sazumi_waiting = sazumi_source
                            runCatching { sazumi_folder.launch(sazumi_source.sazumi_start) }
                                .onFailure { sazumi_model.sazumi_toast("No file picker found on this phone") }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
                Text(
                    "Made by Viki, PT Sazumi Cloud Inc.",
                    Modifier.padding(start = 4.dp, top = 8.dp),
                    sazumi_muted,
                    13.sp
                )
            }
        }
    }
}

@Composable
private fun SazumiChoice(
    sazumi_title: String,
    sazumi_note: String,
    sazumi_linked: Boolean,
    sazumi_enabled: Boolean,
    sazumi_click: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = if (sazumi_enabled) 0.09f else 0.04f))
            .clickable(sazumi_enabled, role = Role.Button, onClick = sazumi_click)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                sazumi_title,
                color = if (sazumi_enabled) sazumi_white else sazumi_muted,
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(3.dp))
            Text(sazumi_note, color = if (sazumi_linked) sazumi_green else sazumi_muted, fontSize = 13.sp)
        }
        if (sazumi_enabled) {
            Icon(painterResource(R.drawable.sazumi_ic_next), null, Modifier.size(22.dp), sazumi_white)
        }
    }
}
