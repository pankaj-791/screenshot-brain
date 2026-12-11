package com.screenshotbrain.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.screenshotbrain.ui.theme.AppColors
import com.screenshotbrain.ui.theme.AppShapes
import com.screenshotbrain.ui.theme.AppSpacing

private val GoldFill = Brush.horizontalGradient(listOf(AppColors.Gold, AppColors.Champagne))

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = AppShapes.Card,
    onClick: (() -> Unit)? = null,
    strong: Boolean = false,
    gold: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val clickable = if (onClick != null) modifier.pressable(onClick = onClick) else modifier
    Box(modifier = clickable.glass(shape, strong, gold), content = content)
}

@Composable
fun GlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    primary: Boolean = true,
    enabled: Boolean = true
) {
    val shape = AppShapes.Button
    val contentColor = if (primary) AppColors.OnGold else AppColors.Gold
    val surface = if (primary) {
        Modifier.clip(shape).background(GoldFill)
    } else {
        Modifier.glass(shape, gold = true)
    }
    Row(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.45f)
            .pressable(enabled = enabled, onClick = onClick)
            .then(surface)
            .heightIn(min = AppSpacing.MinTouch)
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, color = contentColor, maxLines = 1)
    }
}

@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = AppColors.Gold
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .pressable(onClick = onClick)
            .glass(CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(22.dp))
    }
}

@Composable
fun GlassFloatingActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(60.dp)
            .pressable(onClick = onClick)
            .shadow(
                8.dp, CircleShape,
                ambientColor = AppColors.Gold.copy(alpha = 0.35f),
                spotColor = AppColors.Gold.copy(alpha = 0.35f)
            )
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(AppColors.GoldHighlight, AppColors.Gold)))
            .border(1.dp, AppColors.GoldHighlight.copy(alpha = 0.6f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDescription, tint = AppColors.OnGold, modifier = Modifier.size(28.dp))
    }
}

@Composable
fun GlassChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = AppShapes.Chip
    val surface = if (selected) {
        Modifier.clip(shape).background(GoldFill)
    } else {
        Modifier.glass(shape)
    }
    Box(
        modifier = modifier
            .pressable(onClick = onClick)
            .then(surface)
            .heightIn(min = 40.dp)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) AppColors.OnGold else AppColors.TextSecondary,
            maxLines = 1
        )
    }
}

@Composable
fun GlassCategoryCard(
    label: String,
    count: Int,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier, shape = AppShapes.Tile, onClick = onClick) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AppColors.Gold.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = AppColors.Gold, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$count",
                    style = MaterialTheme.typography.bodySmall,
                    color = AppColors.TextSecondary
                )
            }
        }
    }
}
