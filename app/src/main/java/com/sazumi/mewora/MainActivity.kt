package com.sazumi.mewora

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier

class MainActivity : ComponentActivity() {
    private val sazumi_model by viewModels<SazumiModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sazumi_bars = SystemBarStyle.dark(Color.TRANSPARENT)
        enableEdgeToEdge(sazumi_bars, sazumi_bars)
        setContent {
            SazumiTheme {
                Box(Modifier.fillMaxSize().background(sazumi_base)) {
                    AnimatedContent(
                        sazumi_model.sazumi_source,
                        transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
                        label = "sazumi_screen"
                    ) { sazumi_source ->
                        if (sazumi_source == null) SazumiPicker(sazumi_model) else SazumiHome(sazumi_model, sazumi_source)
                    }
                    AnimatedContent(
                        sazumi_model.sazumi_preview,
                        Modifier.fillMaxSize(),
                        transitionSpec = {
                            (fadeIn(tween(200)) + scaleIn(tween(280), 0.9f)) togetherWith
                                (fadeOut(tween(180)) + scaleOut(tween(220), 0.92f))
                        },
                        label = "sazumi_preview"
                    ) { sazumi_preview ->
                        if (sazumi_preview != null) {
                            SazumiViewer(
                                sazumi_model,
                                sazumi_preview,
                                transition.targetState == EnterExitState.Visible,
                                transition.currentState == EnterExitState.Visible
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        sazumi_model.sazumi_refresh()
    }
}
