package com.screenshotbrain.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.screenshotbrain.ui.theme.AppColors
import com.screenshotbrain.ui.theme.AppShapes

/**
 * The glass look without real backdrop blur: translucent graphite, a soft top
 * reflection, a hairline border and a gentle shadow. Cheap enough for scrolling lists.
 */
fun Modifier.glass(
    shape: Shape = AppShapes.Card,
    strong: Boolean = false,
    gold: Boolean = false
): Modifier {
    val fill = if (strong) {
        Brush.verticalGradient(
            listOf(
                AppColors.GraphiteRaised.copy(alpha = 0.92f),
                AppColors.Graphite.copy(alpha = 0.95f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                AppColors.GraphiteHigh.copy(alpha = 0.55f),
                AppColors.GraphiteRaised.copy(alpha = 0.55f),
                AppColors.Graphite.copy(alpha = 0.70f)
            )
        )
    }
    val border = if (gold) {
        Brush.verticalGradient(
            listOf(
                AppColors.Gold.copy(alpha = 0.55f),
                AppColors.GoldMuted.copy(alpha = 0.20f)
            )
        )
    } else {
        Brush.verticalGradient(listOf(Color(0x33FFFFFF), Color(0x0DFFFFFF)))
    }
    return this
        .shadow(6.dp, shape, ambientColor = Color.Black, spotColor = Color.Black)
        .clip(shape)
        .background(fill)
        .border(1.dp, border, shape)
}

/** Click handling with a light press animation. */
@Composable
fun Modifier.pressable(enabled: Boolean = true, onClick: () -> Unit): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.97f else 1f, label = "press")
    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = source,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
}
