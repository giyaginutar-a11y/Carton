package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.party.WATCH_PARTY_REACTIONS
import com.example.data.party.WatchPartyMessage
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun WatchPartyMessageActions(
    message: WatchPartyMessage,
    currentUserId: String,
    onReply: (WatchPartyMessage) -> Unit,
    onReaction: (WatchPartyMessage, String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var showReactionPicker by remember(message.id) { mutableStateOf(false) }
    val selectedEmoji = message.reactions[currentUserId]
    val visibleReactions = if (selectedEmoji == null || showReactionPicker) {
        WATCH_PARTY_REACTIONS
    } else {
        listOf(selectedEmoji)
    }
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Balas",
            color = androidx.compose.ui.graphics.Color(0xFFFFB067),
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(role = Role.Button) { onReply(message) }
                .padding(horizontal = 8.dp, vertical = 5.dp)
        )
        visibleReactions.forEach { emoji ->
            val count = message.reactions.values.count { it == emoji }
            val selected = selectedEmoji == emoji
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) androidx.compose.ui.graphics.Color(0xFF6B3B1B) else androidx.compose.ui.graphics.Color(0xFF2A2635))
                    .clickable(role = Role.Button) {
                        if (selected && !showReactionPicker) {
                            showReactionPicker = true
                        } else {
                            onReaction(message, emoji, emoji != selectedEmoji)
                            showReactionPicker = false
                        }
                    }
                    .padding(horizontal = 7.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(emoji, fontSize = 12.sp, maxLines = 1)
                if (count > 0) {
                    Text(count.toString(), color = androidx.compose.ui.graphics.Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun WatchPartyReplyQuote(
    name: String,
    text: String,
    modifier: Modifier = Modifier
) {
    if (text.isBlank()) return
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.16f))
            .padding(horizontal = 7.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .padding(end = 6.dp)
                .width(2.dp)
                .height(28.dp)
                .background(androidx.compose.ui.graphics.Color(0xFFFFA14A))
        )
        androidx.compose.foundation.layout.Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(name, color = androidx.compose.ui.graphics.Color(0xFFFFB067), fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(text, color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.82f), fontSize = 10.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun WatchPartyFloatingChatNotification(
    message: WatchPartyMessage?,
    unreadCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentMessage = message
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        AnimatedVisibility(
            visible = currentMessage != null,
            enter = fadeIn() + slideInVertically { -it / 2 },
            exit = fadeOut() + slideOutVertically { -it / 2 }
        ) {
            currentMessage?.let { incoming ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .widthIn(max = 420.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(androidx.compose.ui.graphics.Color(0xFFE87519))
                        .clickable(onClick = onClick)
                        .padding(start = 12.dp, end = 9.dp, top = 9.dp, bottom = 9.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.foundation.layout.Column(modifier = Modifier.weight(1f)) {
                        if (!incoming.isReactionNotification) {
                            Text(incoming.name, color = androidx.compose.ui.graphics.Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text(incoming.text, color = androidx.compose.ui.graphics.Color.White, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    if (unreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(androidx.compose.ui.graphics.Color(0xFF8D3E0A))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(unreadCount.coerceAtMost(99).toString(), color = androidx.compose.ui.graphics.Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WatchPartySwipeToReply(
    message: WatchPartyMessage,
    isOwnMessage: Boolean,
    onReply: (WatchPartyMessage) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var dragOffset by remember(message.id) { mutableFloatStateOf(0f) }
    val currentMessage by rememberUpdatedState(message)
    val currentOnReply by rememberUpdatedState(onReply)
    val threshold = with(LocalDensity.current) { 64.dp.toPx() }
    val maxOffset = threshold * 1.5f
    val direction = if (isOwnMessage) -1f else 1f

    Box(
        modifier = modifier
            .pointerInput(message.id, isOwnMessage, threshold) {
                detectHorizontalDragGestures(
                    onHorizontalDrag = { change, dragAmount ->
                        val isMovingTowardReply = dragAmount * direction > 0f
                        val isAlreadySwipingTowardReply = dragOffset * direction > 0f
                        if (isMovingTowardReply || isAlreadySwipingTowardReply) {
                            change.consume()
                            dragOffset = (dragOffset + dragAmount).coerceIn(
                                if (isOwnMessage) -maxOffset else 0f,
                                if (isOwnMessage) 0f else maxOffset
                            )
                        }
                    },
                    onDragEnd = {
                        val shouldReply = abs(dragOffset) >= threshold
                        dragOffset = 0f
                        if (shouldReply) currentOnReply(currentMessage)
                    },
                    onDragCancel = { dragOffset = 0f }
                )
            }
    ) {
        Box(modifier = Modifier.offset { IntOffset(dragOffset.roundToInt(), 0) }) {
            content()
        }
    }
}

@Composable
fun WatchPartyHostBadge(modifier: Modifier = Modifier) {
    Text(
        text = "HOST",
        color = androidx.compose.ui.graphics.Color.White,
        fontSize = 8.sp,
        fontWeight = FontWeight.Bold,
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(androidx.compose.ui.graphics.Color(0xFFE87519))
            .padding(horizontal = 5.dp, vertical = 2.dp)
    )
}