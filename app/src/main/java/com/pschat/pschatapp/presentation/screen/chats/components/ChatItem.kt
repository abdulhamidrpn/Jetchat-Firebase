package com.pschat.pschatapp.presentation.screen.chats.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import com.pschat.pschatapp.data.DemoData
import com.pschat.pschatapp.domain.model.Chat
import com.pschat.pschatapp.domain.model.DeliveryStatus
import com.pschat.pschatapp.presentation.components.Avatar
import com.pschat.pschatapp.presentation.components.AvatarSize
import com.pschat.pschatapp.theme.JetchatTheme


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatList(
    modifier: Modifier = Modifier,
    lazyPagingItems: LazyPagingItems<Chat>?,
    openedChat: Chat? = null,
    selectedChatIds: Set<Long> = emptySet(),
    chatLazyListState: LazyListState,
    onChatClick: (Chat) -> Unit,
    onProfileClick: (String) -> Unit,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 80.dp),
        state = chatLazyListState,
    ) {
        // Render chat items

        val itemCount = lazyPagingItems?.itemCount ?: 0
        items(
            count = itemCount,
            key = { index -> lazyPagingItems?.get(index)?.chatId ?: index },
        ) { index ->
            val chat = lazyPagingItems?.get(index)
            if (chat != null) {

                ChatListItem(
                    chat = chat,
                    onClick = { onChatClick(chat) },
                    onProfileClick = { onProfileClick(chat.otherUser?.userId ?: "") },
                    modifier = Modifier.animateItem(),
                )

            } else {
                // Placeholder while loading
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp))
                }
            }
        }
        // Add extra spacing at the bottom if
        item {
            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.systemBars))
        }
    }
}

@Composable
fun ChatListItem(
    chat: Chat,
    onClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
    isExpressiveDesign: Boolean = true,
) {
    val surfaceColor = if (isExpressiveDesign) {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    } else {
        Color.Transparent
    }
    
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val animatedColor by animateColorAsState(
        targetValue = if (isPressed && isExpressiveDesign) 
            MaterialTheme.colorScheme.surfaceVariant 
        else 
            surfaceColor,
        label = "backgroundColorAnimation"
    )
    
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = animatedColor,
                shape = MaterialTheme.shapes.medium
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true),
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Profile Picture + Status
        Avatar(
            imageUrl = chat.chatImageUrl,
            name = chat.chatName,
            size = AvatarSize.Medium,
            onClick = onProfileClick,
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f),
        ) {
            Text(
                chat.chatName, 
                style = MaterialTheme.typography.titleMedium, 
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Spacer(modifier = Modifier.height(2.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                when (chat.lastMessage.deliveryStatus) {
                    DeliveryStatus.Queued -> Icon(
                        Icons.Default.AccessTime, 
                        contentDescription = null, 
                        Modifier.size(14.dp), 
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    DeliveryStatus.Sent -> Text(
                        "✓", 
                        color = MaterialTheme.colorScheme.onSurfaceVariant, 
                        style = MaterialTheme.typography.bodySmall
                    )
                    DeliveryStatus.Read -> Text(
                        "✓✓", 
                        color = MaterialTheme.colorScheme.primary, 
                        style = MaterialTheme.typography.bodySmall
                    )
                    DeliveryStatus.Failed -> Text(
                        "❌", 
                        color = MaterialTheme.colorScheme.error, 
                        style = MaterialTheme.typography.bodySmall
                    )
                    else -> Text(
                        "❌", 
                        color = MaterialTheme.colorScheme.error, 
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                
                Spacer(modifier = Modifier.width(4.dp))
                
                if (chat.isFromMe) {
                    Text(
                        "Me: ", 
                        style = MaterialTheme.typography.bodySmall, 
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Text(
                    chat.lastMessageText,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = if (!chat.isChatSeen) FontWeight.Bold else FontWeight.Normal,
                    color = if (!chat.isChatSeen) 
                        MaterialTheme.colorScheme.onSurface 
                    else 
                        MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.End
        ) {
            // Timestamp
            Text(
                chat.timestamp,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            // Unread badge
            if (!chat.isChatSeen) {
                Badge(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Text(
                        text = "1",
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        }
    }
}


@Composable
fun ChatItem(
    chat: Chat,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isExpressiveDesign: Boolean = true,
) {
    val cardShape = if (isExpressiveDesign) {
        MaterialTheme.shapes.medium
    } else {
        MaterialTheme.shapes.small
    }
    
    val cardElevation = if (isExpressiveDesign) 4.dp else 1.dp
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        onClick = onClick,
        shape = cardShape,
        elevation = CardDefaults.cardElevation(defaultElevation = cardElevation),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f),
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Avatar(
                imageUrl = chat.chatImageUrl,
                name = chat.chatName,
                size = AvatarSize.Medium,
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = chat.chatName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = chat.timestamp,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        // Message delivery status
                        when (chat.lastMessage?.deliveryStatus) {
                            DeliveryStatus.Queued -> Icon(
                                Icons.Default.AccessTime, 
                                contentDescription = null, 
                                Modifier.size(14.dp), 
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            DeliveryStatus.Sent -> Text(
                                "✓", 
                                color = MaterialTheme.colorScheme.onSurfaceVariant, 
                                style = MaterialTheme.typography.bodySmall
                            )
                            DeliveryStatus.Read -> Text(
                                "✓✓", 
                                color = MaterialTheme.colorScheme.primary, 
                                style = MaterialTheme.typography.bodySmall
                            )
                            DeliveryStatus.Failed -> Text(
                                "❌", 
                                color = MaterialTheme.colorScheme.error, 
                                style = MaterialTheme.typography.bodySmall
                            )
                            else -> {}
                        }
                        
                        Spacer(modifier = Modifier.width(4.dp))
                        
                        // Last message text
                        Text(
                            text = chat.lastMessage?.text ?: "No messages",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (!chat.isChatSeen) 
                                MaterialTheme.colorScheme.onSurface 
                            else 
                                MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (!chat.isChatSeen) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    if (chat.unreadCountByUserId.isNotEmpty()) {
                        Badge(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ) {
                            Text(
                                text = chat.unreadCountByUserId.values.sum().toString(),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Chat Item - Light")
@Composable
private fun ChatItemPreview() {
    JetchatTheme(isDarkTheme = false, isExpressiveDesign = true) {
        ChatItem(
            chat = DemoData.groupChat,
            onClick = { },
            isExpressiveDesign = true
        )
    }
}

@Preview(name = "Chat Item - Dark")
@Composable
private fun ChatItemDarkPreview() {
    JetchatTheme(isDarkTheme = true, isExpressiveDesign = true) {
        ChatItem(
            chat = DemoData.groupChat,
            onClick = { },
            isExpressiveDesign = true
        )
    }
}

@Preview(name = "Chat List Item - Light")
@Composable
private fun ChatListItemPreview() {
    JetchatTheme(isDarkTheme = false, isExpressiveDesign = true) {
        Column {
            ChatListItem(
                chat = DemoData.directChat,
                onClick = {},
                onProfileClick = {},
                isExpressiveDesign = true
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            ChatListItem(
                chat = DemoData.directChat,
                onClick = {},
                onProfileClick = {},
                isExpressiveDesign = true
            )
        }
    }
}

@Preview(name = "Chat List Item - Dark")
@Composable
private fun ChatListItemDarkPreview() {
    JetchatTheme(isDarkTheme = true, isExpressiveDesign = true) {
        Column {
            ChatListItem(
                chat = DemoData.directChat,
                onClick = {},
                onProfileClick = {},
                isExpressiveDesign = true
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            ChatListItem(
                chat = DemoData.directChat,
                onClick = {},
                onProfileClick = {},
                isExpressiveDesign = true
            )
        }
    }
}


