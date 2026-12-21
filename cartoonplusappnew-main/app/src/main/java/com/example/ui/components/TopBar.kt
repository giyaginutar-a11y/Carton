package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserProfile
import com.example.ui.theme.CartoonAmberLight
import com.example.ui.theme.CartoonOrange
import com.example.ui.theme.CartoonTextPrimary
import com.example.ui.util.AppStrings
import java.util.Calendar

fun getGreeting(strings: AppStrings): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 4..11 -> strings.greetingMorning
        in 12..15 -> strings.greetingAfternoon
        in 16..18 -> strings.greetingEvening
        else -> strings.greetingNight
    }
}

@Composable
fun CartoonTopBar(
    userProfile: UserProfile,
    onProfileClick: () -> Unit,
    onSearchClick: () -> Unit,
    onWatchPartyClick: () -> Unit,
    strings: AppStrings,
    modifier: Modifier = Modifier
) {
    val greeting = getGreeting(strings)

    // Elegant gradient black from top with translucent blur/scrim fade
    val headerGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF21140D).copy(alpha = 0.96f),
            Color(0xFF17120F).copy(alpha = 0.90f),
            Color(0xFF121116).copy(alpha = 0.76f),
            Color(0xFF0F0F13).copy(alpha = 0.45f),
            Color.Transparent
        )
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(headerGradient)
            .statusBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 14.dp)
            .testTag("cartoon_top_bar")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Profile & Greeting Section
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .weight(1f, fill = false)
                    .clickable { onProfileClick() }
                    .padding(vertical = 5.dp)
            ) {
                UserAvatarImage(
                    avatarType = userProfile.avatarType,
                    customAvatarPath = userProfile.customAvatarPath,
                    size = 40.dp,
                    onClick = onProfileClick
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = "$greeting,",
                        color = CartoonAmberLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = userProfile.name,
                        color = CartoonTextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .liquidGlass(shape = CircleShape, accented = true)
                        .clickable { onWatchPartyClick() }
                        .testTag("topbar_watch_party_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Groups,
                        contentDescription = "Nonton Bareng",
                        tint = CartoonOrange,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .liquidGlass(shape = CircleShape)
                        .clickable { onSearchClick() }
                        .testTag("topbar_search_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = strings.search,
                        tint = CartoonOrange,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
