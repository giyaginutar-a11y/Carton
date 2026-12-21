package com.example.ui.components

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp

@Composable
fun WatchPartyAvatar(
    avatarType: String,
    avatarData: String,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val bitmap = remember(avatarData) {
        runCatching {
            if (!avatarData.startsWith("data:image/jpeg;base64,")) return@runCatching null
            val bytes = Base64.decode(avatarData.substringAfter(','), Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }.getOrNull()
    }

    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = "Foto profil",
            contentScale = ContentScale.Crop,
            modifier = modifier.size(size).clip(CircleShape)
        )
    } else {
        UserAvatarImage(avatarType = avatarType, size = size, modifier = modifier)
    }
}
