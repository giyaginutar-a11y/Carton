package com.example.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wexpa.liquidglass.Glass
import com.wexpa.liquidglass.GlassStyle
import com.wexpa.liquidglass.glassEffect
import com.example.ui.theme.CartoonOrange
import com.example.ui.theme.CartoonDarkBg

private val CartoonGlass = Glass(GlassStyle.Regular.copy(fallbackSurface = CartoonDarkBg))

fun Modifier.liquidGlass(
    shape: Shape = RoundedCornerShape(22.dp),
    accented: Boolean = false,
    interactive: Boolean = true
): Modifier {
    val tintedGlass = if (accented) {
        CartoonGlass.tint(CartoonOrange)
    } else {
        CartoonGlass
    }
    val glass = if (interactive) tintedGlass.interactive() else tintedGlass
    return glassEffect(glass = glass, shape = shape)
}

fun Modifier.ambientOrangeGlow(strength: Float = 0.10f): Modifier = drawBehind {
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(CartoonOrange.copy(alpha = strength), Color.Transparent),
            center = Offset(size.width * 0.9f, size.height * 0.04f),
            radius = size.maxDimension * 0.85f
        )
    )
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF7583A0).copy(alpha = 0.045f), Color.Transparent),
            center = Offset(size.width * 0.05f, size.height * 0.72f),
            radius = size.maxDimension * 0.72f
        )
    )
}
