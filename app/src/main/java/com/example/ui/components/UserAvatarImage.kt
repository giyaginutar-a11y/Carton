package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.ui.theme.CartoonAmber
import com.example.ui.theme.CartoonOrange
import com.example.ui.theme.CartoonOrangeDark
import java.io.File

@Composable
fun UserAvatarImage(
    avatarType: String,
    customAvatarPath: String? = null,
    size: Dp = 40.dp,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isCustom = avatarType.equals("custom", ignoreCase = true) && !customAvatarPath.isNullOrEmpty() && File(customAvatarPath).exists()

    val fallbackDrawable = when (avatarType.lowercase()) {
        "boy" -> R.drawable.avatar_boy
        "girl" -> R.drawable.avatar_girl
        "fox" -> R.drawable.avatar_fox
        else -> R.drawable.avatar_fox
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(CartoonOrange, CartoonAmber)
                )
            )
            .border(2.dp, CartoonOrange.copy(alpha = 0.9f), CircleShape)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        contentAlignment = Alignment.Center
    ) {
        if (isCustom && customAvatarPath != null) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(File(customAvatarPath))
                    .crossfade(true)
                    .build(),
                contentDescription = "User Profile Picture",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
            )
        } else {
            Image(
                painter = painterResource(id = fallbackDrawable),
                contentDescription = "User Avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
            )
        }
    }
}
