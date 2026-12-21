package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.ContinueWatchingItem
import com.example.data.model.MovieItem
import com.example.ui.theme.CartoonAmberLight
import com.example.ui.theme.CartoonBorder
import com.example.ui.theme.CartoonCardBg
import com.example.ui.theme.CartoonDarkBg
import com.example.ui.theme.CartoonGold
import com.example.ui.theme.CartoonOrange
import com.example.ui.theme.CartoonSurfaceVariant
import com.example.ui.theme.CartoonTextPrimary
import com.example.ui.theme.CartoonTextSecondary

@Composable
fun ContinueWatchingSection(
    continueList: List<ContinueWatchingItem>,
    onContinueClick: (ContinueWatchingItem) -> Unit,
    onRemoveClick: (MovieItem) -> Unit,
    modifier: Modifier = Modifier
) {
    if (continueList.isEmpty()) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 18.dp, bottom = 6.dp)
            .testTag("section_continue_watching")
    ) {
        // Section Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(CartoonOrange.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayCircle,
                        contentDescription = "Continue Watching",
                        tint = CartoonOrange,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = "Lanjutkan Menonton",
                    color = CartoonTextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "${continueList.size} tayangan",
                color = CartoonTextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }

        // Horizontal Carousel of Elongated Cards
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(
                items = continueList,
                key = { "continue_${it.movie.idString}_${it.movie.displayTitle}" }
            ) { item ->
                ContinueWatchingCard(
                    item = item,
                    onClick = { onContinueClick(item) },
                    onRemove = { onRemoveClick(item.movie) }
                )
            }
        }
    }
}

@Composable
fun ContinueWatchingCard(
    item: ContinueWatchingItem,
    onClick: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val movie = item.movie
    val isCompleted = item.isCompleted
    val backgroundBannerUrl = movie.backdropUrl?.takeIf { it.isNotBlank() } ?: movie.posterUrl

    Box(
        modifier = modifier
            .width(320.dp)
            .height(154.dp)
            .shadow(2.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(CartoonCardBg)
            .border(0.5.dp, CartoonBorder, RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .testTag("continue_watching_card_${movie.idString}")
    ) {
        // 1. Movie Banner as Background Image
        if (!backgroundBannerUrl.isNullOrBlank()) {
            AsyncImage(
                model = backgroundBannerUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // 2. Deep Gradient Scrim Overlay for high legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            CartoonDarkBg.copy(alpha = 0.96f),
                            CartoonDarkBg.copy(alpha = 0.88f),
                            CartoonDarkBg.copy(alpha = 0.75f)
                        )
                    )
                )
        )

        // 3. Main Content Row: Left (Poster Thumbnail) + Right (Info & Action)
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left: Movie Poster with Play overlay
            Box(
                modifier = Modifier
                    .width(66.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CartoonSurfaceVariant)
                    .border(1.dp, CartoonBorder, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (!movie.posterUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = movie.posterUrl,
                        contentDescription = movie.displayTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Dark vignette on poster
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.28f))
                )

                // Circular Mini Play Badge (or Replay Badge if completed)
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(
                            if (isCompleted) {
                                Brush.linearGradient(listOf(Color(0xFF2E7D32), Color(0xFF4CAF50)))
                            } else {
                                Brush.linearGradient(listOf(CartoonOrange, CartoonGold))
                            },
                            CircleShape
                        )
                        .shadow(4.dp, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isCompleted) Icons.Default.Replay else Icons.Default.PlayArrow,
                        contentDescription = if (isCompleted) "Tonton Lagi" else "Play",
                        tint = if (isCompleted) Color.White else Color.Black,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }

            // Right: Metadata, Progress Bar, and Action
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Row: Tag & Close button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Badge: "SELESAI DITONTON" if completed, else "LANJUTKAN MENONTON"
                    if (isCompleted) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF13361E))
                                .border(0.6.dp, Color(0xFF4CAF50).copy(alpha = 0.65f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF81C784),
                                    modifier = Modifier.size(10.dp)
                                )
                                Text(
                                    text = "SELESAI",
                                    color = Color(0xFF81C784),
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(CartoonOrange.copy(alpha = 0.2f))
                                .border(0.5.dp, CartoonOrange.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "LANJUTKAN MENONTON",
                                color = CartoonAmberLight,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }

                    // Remove item button
                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Hapus",
                            tint = CartoonTextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = movie.displayTitle,
                        color = CartoonTextPrimary,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (movie.isTv) {
                        Text(
                            text = "Season ${item.resumeSeasonNumber} • Episode ${item.resumeEpisodeNumber}",
                            color = CartoonAmberLight,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }

                // Timestamp & Progress
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Outlined.Schedule,
                                contentDescription = null,
                                tint = if (isCompleted) Color(0xFF81C784) else CartoonOrange,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = if (isCompleted) "Selesai ditonton" else item.formattedLabel,
                                color = if (isCompleted) Color(0xFF81C784) else CartoonTextSecondary,
                                fontSize = 10.5.sp,
                                fontWeight = if (isCompleted) FontWeight.SemiBold else FontWeight.Medium
                            )
                        }

                        if (isCompleted) {
                            Text(
                                text = "100%",
                                color = Color(0xFF81C784),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        } else if (item.durationSec > 0f) {
                            Text(
                                text = "${item.progressPercent}%",
                                color = CartoonAmberLight,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Progress Bar
                    LinearProgressIndicator(
                        progress = { if (isCompleted) 1f else item.progressFraction.coerceIn(0.05f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = if (isCompleted) Color(0xFF4CAF50) else CartoonOrange,
                        trackColor = CartoonSurfaceVariant
                    )
                }

                // Bottom Action Pill: "Tonton Lagi" or "Lanjut Nonton"
                Row(
                    modifier = Modifier
                        .align(Alignment.End)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isCompleted) {
                                Brush.linearGradient(
                                    listOf(Color(0xFF2E7D32), Color(0xFF43A047))
                                )
                            } else {
                                Brush.linearGradient(
                                    listOf(CartoonOrange, CartoonGold)
                                )
                            }
                        )
                        .padding(horizontal = 9.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (isCompleted) Icons.Default.Replay else Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = if (isCompleted) Color.White else Color.Black,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = if (isCompleted) "Tonton Lagi" else "Lanjut Nonton",
                        color = if (isCompleted) Color.White else Color.Black,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
