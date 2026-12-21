package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CartoonDarkBg
import com.example.ui.theme.CartoonOrange
import com.example.ui.theme.CartoonSurface

fun Modifier.liquidGlass(
    shape: Shape = RoundedCornerShape(22.dp),
    accented: Boolean = false
): Modifier {
    val accentAlpha = if (accented) 0.18f else 0.08f
    return clip(shape)
        .background(
            Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.07f),
                    CartoonSurface.copy(alpha = 0.88f)
                )
            ),
            shape
        )
        .border(
            width = 0.5.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.18f),
                    CartoonOrange.copy(alpha = accentAlpha),
                    Color.White.copy(alpha = 0.04f)
                )
            ),
            shape = shape
        )
}

fun Modifier.ambientOrangeGlow(strength: Float = 0.10f): Modifier = drawBehind {
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(CartoonOrange.copy(alpha = strength), Color.Transparent),
            center = Offset(size.width * 0.82f, size.height * 0.08f),
            radius = size.maxDimension * 0.9f
        )
    )
}
