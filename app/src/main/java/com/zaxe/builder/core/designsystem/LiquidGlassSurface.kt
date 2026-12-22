package com.zaxe.builder.core.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeGlass

/**
 * Reusable Liquid Glass components using Haze 2.2.0.
 */

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    cornerRadius: Dp = 20.dp,
    containerColor: Color = ZaxeCardDark.copy(alpha = 0.75f),
    borderColor: Color = ZaxeGlassBorder,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val baseModifier = modifier
        .clip(shape)
        .border(BorderStroke(1.dp, borderColor), shape)

    val finalModifier = if (hazeState != null) {
        baseModifier.hazeGlass(
            state = hazeState,
            shape = shape,
            tint = containerColor
        )
    } else {
        baseModifier.background(containerColor)
    }

    Box(modifier = finalModifier) {
        content()
    }
}

@Composable
fun GlassPill(
    text: String,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    onClick: () -> Unit = {}
) {
    val shape = RoundedCornerShape(50)
    val bgColor = if (isSelected) ZaxeAccentCyan.copy(alpha = 0.2f) else ZaxeSurfaceDark.copy(alpha = 0.8f)
    val borderColor = if (isSelected) ZaxeAccentCyan else ZaxeGlassBorder

    Surface(
        modifier = modifier
            .clip(shape)
            .border(BorderStroke(1.dp, borderColor), shape)
            .clickable(onClick = onClick),
        color = bgColor,
        shape = shape
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (isSelected) ZaxeAccentCyan else ZaxeTextPrimary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
        )
    }
}
