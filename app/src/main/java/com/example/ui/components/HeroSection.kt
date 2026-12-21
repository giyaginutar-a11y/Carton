package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.MovieItem
import com.example.ui.theme.CartoonAmberLight
import com.example.ui.theme.CartoonDarkBg
import com.example.ui.theme.CartoonOrange
import com.example.ui.theme.CartoonTextSecondary
import com.example.ui.util.AppStrings
import com.example.ui.util.EnglishStrings
import kotlinx.coroutines.delay

@Composable
fun HeroSection(
    heroItems: List<MovieItem>,
    onPlayClick: (MovieItem) -> Unit,
    onInfoClick: (MovieItem) -> Unit,
    modifier: Modifier = Modifier,
    strings: AppStrings = EnglishStrings
) {
    if (heroItems.isEmpty()) return

    var currentIndex by remember { mutableIntStateOf(0) }

    // Auto-cycle hero banner every 7 seconds
    LaunchedEffect(heroItems.size) {
        if (heroItems.size > 1) {
            while (true) {
                delay(7000)
                currentIndex = (currentIndex + 1) % heroItems.size
            }
        }
    }

    val currentMovie = heroItems.getOrNull(currentIndex) ?: heroItems.first()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(440.dp)
            .background(CartoonDarkBg)
            .testTag("hero_banner_section")
    ) {
        // High-res backdrop image spanning behind the header
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(currentMovie.backdropUrl ?: currentMovie.posterUrl)
                .crossfade(true)
                .build(),
            contentDescription = currentMovie.displayTitle,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Multi-layer cinematic vignette & gradient scrims
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.65f),
                            Color.Transparent,
                            Color.Transparent,
                            CartoonDarkBg.copy(alpha = 0.80f),
                            CartoonDarkBg
                        ),
                        startY = 0f,
                        endY = Float.POSITIVE_INFINITY
                    )
                )
        )

        // Left-side subtle shadow for readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.5f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Hero Content Overlay
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Badges row (Type, Rating, Year)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (currentMovie.type != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(CartoonOrange)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = currentMovie.type.uppercase(),
                            color = Color.Black,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                RatingBadge(rating = currentMovie.displayRating)

                if (currentMovie.displayYear.isNotEmpty()) {
                    Text(
                        text = currentMovie.displayYear,
                        color = CartoonAmberLight,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (currentMovie.genres?.isNotEmpty() == true) {
                    Text(
                        text = "• ${currentMovie.genres.take(2).joinToString(" • ")}",
                        color = CartoonTextSecondary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Movie Title
            Text(
                text = currentMovie.displayTitle,
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 34.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // Short Overview
            currentMovie.overview?.let { overview ->
                if (overview.isNotBlank()) {
                    Text(
                        text = overview,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        maxLines = 2,
                        lineHeight = 16.sp,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Action Buttons (Play & More Info)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { onPlayClick(currentMovie) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CartoonOrange,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("hero_play_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play",
                        tint = Color.Black,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.play,
                        color = Color.Black,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = { onInfoClick(currentMovie) },
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.Transparent
                    ),
                    border = null,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .liquidGlass(shape = RoundedCornerShape(22.dp))
                        .testTag("hero_info_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = strings.moreInfo,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.moreInfo,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Pager Indicators if multiple banners
            if (heroItems.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    heroItems.take(6).forEachIndexed { index, _ ->
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .height(3.dp)
                                .width(if (index == currentIndex) 18.dp else 6.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(if (index == currentIndex) CartoonOrange else Color.Gray.copy(alpha = 0.5f))
                                .clickable { currentIndex = index }
                        )
                    }
                }
            }
        }
    }
}
