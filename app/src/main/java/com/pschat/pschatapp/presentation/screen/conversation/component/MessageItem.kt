package com.pschat.pschatapp.presentation.screen.conversation.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.paddingFrom
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LastBaseline
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pschat.pschatapp.data.DemoData
import com.pschat.pschatapp.domain.model.Message
import com.pschat.pschatapp.domain.model.MessageType
import com.pschat.pschatapp.presentation.components.Avatar
import com.pschat.pschatapp.presentation.components.AvatarSize
import com.pschat.pschatapp.presentation.components.CachedImage

@Preview
@Composable
private fun MessageItemPreview() {
    MessageItem(
        message = DemoData.demoMessages.random(),
        isFirstMessageByAuthor = true,
        isLastMessageByAuthor = true,
        onAuthorClick = { /* No-op for preview */ },
    )
}

@Composable
fun MessageItem(
    message: Message,
    isFirstMessageByAuthor: Boolean,
    isLastMessageByAuthor: Boolean,
    authorSendingTimeVisibility: Boolean = false,
    onAuthorClick: (String) -> Unit,
    isExpressiveDesign: Boolean = true,
) {
    // Defensive copy to avoid null text crashes in formatters
    val safeMessage = if (message.text == null) message.copy(text = "") else message
    val isUserMe = safeMessage.isFromMe
    val borderColor = if (isUserMe) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.tertiary
    }

    val spaceBetweenAuthors = if (isLastMessageByAuthor) {
        if (isExpressiveDesign) Modifier.padding(top = 12.dp) else Modifier.padding(top = 8.dp)
    } else Modifier
    
    Row(
        modifier = spaceBetweenAuthors.fillMaxWidth(),
        horizontalArrangement = if (isUserMe) Arrangement.End else Arrangement.Start,
    ) {
        if (isLastMessageByAuthor && !isUserMe) {
            // Avatar with expressive design
            val avatarSize = if (isExpressiveDesign) AvatarSize.Medium else AvatarSize.Small
            
            // Animated color for avatar border in expressive design
            val borderColor by animateColorAsState(
                targetValue = if (isExpressiveDesign) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                ),
                label = "avatarBorderColor"
            )
            
            Avatar(
                imageUrl = message.authorImage, // TODO: Get user avatar
                name = message.authorName, // TODO: Get user name
                size = avatarSize,
            )
        } else {
            // Space under avatar - adjusted for expressive design
            Spacer(modifier = Modifier.width(if (isExpressiveDesign) 84.dp else 74.dp))
        }
        AuthorAndTextMessage(
            msg = safeMessage,
            isUserMe = isUserMe,
            isFirstMessageByAuthor = isFirstMessageByAuthor,
            isLastMessageByAuthor = isLastMessageByAuthor,
            authorSendingTimeVisibility = authorSendingTimeVisibility,
            authorClicked = onAuthorClick,
            isExpressiveDesign = isExpressiveDesign,
            modifier = Modifier
                .padding(end = if (isExpressiveDesign) 18.dp else 16.dp)
                .weight(1f),
        )
    }
}

/*


@Composable
fun MessageItemx(
    message: Message,
    onRetryClick: () -> Unit,
    onReactionClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (message.isFromMe) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            },
        ),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
        ) {
            Text(
                text = message.content ?: "",
                style = MaterialTheme.typography.bodyLarge,
                color = if (message.isFromMe) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = message.timestamp,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (message.isFromMe) {
                        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    },
                )

                // Status indicator
                when (message.status) {
                    "sending" -> Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = "Sending",
                        modifier = Modifier.size(16.dp),
                    )

                    "sent" -> Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Sent",
                        modifier = Modifier.size(16.dp),
                    )

                    "delivered" -> Icon(
                        imageVector = Icons.Default.DoneAll,
                        contentDescription = "Delivered",
                        modifier = Modifier.size(16.dp),
                    )

                    "read" -> Icon(
                        imageVector = Icons.Default.DoneAll,
                        contentDescription = "Read",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )

                    "failed" -> IconButton(
                        onClick = onRetryClick,
                        modifier = Modifier.size(16.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Retry",
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }
    }
}

* */

@Composable
fun AuthorAndTextMessage(
    msg: Message,
    isUserMe: Boolean,
    isFirstMessageByAuthor: Boolean,
    isLastMessageByAuthor: Boolean,
    authorSendingTimeVisibility: Boolean = false,
    authorClicked: (String) -> Unit,
    modifier: Modifier = Modifier,
    isExpressiveDesign: Boolean = true,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = if (isUserMe) Alignment.End else Alignment.Start,
    ) {
        //
        if (isLastMessageByAuthor || authorSendingTimeVisibility) {
            AuthorNameTimestamp(msg)
        }
        ChatItemBubble(
            msg, isUserMe,
            isFirstMessageByAuthor,
            isLastMessageByAuthor,
            authorClicked = authorClicked,
            isExpressiveDesign = isExpressiveDesign,
        )
        if (isFirstMessageByAuthor) {
            // Last bubble before next author
            Spacer(modifier = Modifier.height(if (isExpressiveDesign) 12.dp else 8.dp))
        } else {
            // Between bubbles
            Spacer(modifier = Modifier.height(if (isExpressiveDesign) 6.dp else 4.dp))
        }
    }
}

@Composable
private fun AuthorNameTimestamp(msg: Message) {
    // Combine author and timestamp for a11y.
    Row(modifier = Modifier.semantics(mergeDescendants = true) {}) {
        Text(
            text = msg.authorName,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .alignBy(LastBaseline)
                .paddingFrom(LastBaseline, after = 8.dp), // Space to 1st bubble
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = msg.timestamp,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.alignBy(LastBaseline),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun DayHeader(dayString: String) {
    Row(
        modifier = Modifier
            .padding(vertical = 8.dp, horizontal = 16.dp)
            .height(16.dp),
    ) {
        DayHeaderLine()
        Text(
            text = dayString,
            modifier = Modifier.padding(horizontal = 16.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        DayHeaderLine()
    }
}

@Composable
private fun RowScope.DayHeaderLine() {
    Divider(
        modifier = Modifier
            .weight(1f)
            .align(Alignment.CenterVertically),
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
    )
}

@Composable
fun ChatItemBubble(
    message: Message,
    isUserMe: Boolean,
    isFirstMessageByAuthor: Boolean,
    isLastMessageByAuthor: Boolean,
    authorClicked: (String) -> Unit,
    isExpressiveDesign: Boolean = true,
) {
    val backgroundBubbleColor = if (isUserMe) {
        if (isExpressiveDesign) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.primary
        }
    } else {
        if (isExpressiveDesign) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        }
    }
    
    // Expressive design uses larger corner radius
    val cornerRadius = if (isExpressiveDesign) 20.dp else 16.dp
    val smallCornerRadius = if (isExpressiveDesign) 8.dp else 4.dp
    
    // Define expressive bubble shapes
    val expressiveBubbleShapeReceivedFirst = RoundedCornerShape(
        topStart = smallCornerRadius, topEnd = cornerRadius, bottomEnd = cornerRadius, bottomStart = cornerRadius
    )
    val expressiveBubbleShapeReceivedLast = RoundedCornerShape(
        topStart = cornerRadius, topEnd = cornerRadius, bottomEnd = cornerRadius, bottomStart = smallCornerRadius
    )
    val expressiveBubbleShapeReceivedMiddle = RoundedCornerShape(
        topStart = smallCornerRadius, topEnd = cornerRadius, bottomEnd = cornerRadius, bottomStart = smallCornerRadius
    )
    val expressiveBubbleShapeSentFirst = RoundedCornerShape(
        topStart = cornerRadius, topEnd = smallCornerRadius, bottomEnd = cornerRadius, bottomStart = cornerRadius
    )
    val expressiveBubbleShapeSentLast = RoundedCornerShape(
        topStart = cornerRadius, topEnd = cornerRadius, bottomEnd = smallCornerRadius, bottomStart = cornerRadius
    )
    val expressiveBubbleShapeSentMiddle = RoundedCornerShape(
        topStart = cornerRadius, topEnd = smallCornerRadius, bottomEnd = smallCornerRadius, bottomStart = cornerRadius
    )

    Column(
        horizontalAlignment = if (isUserMe) Alignment.End else Alignment.Start,
    ) {
        Surface(
            color = backgroundBubbleColor,
            shape = when {
                // Single bubble
                isFirstMessageByAuthor && isLastMessageByAuthor -> RoundedCornerShape(cornerRadius)
                // In reverse layout, "first" is visually bottom, "last" is visually top
                isFirstMessageByAuthor -> if (isUserMe) {
                    if (isExpressiveDesign) expressiveBubbleShapeSentFirst else ChatBubbleShapeSentFirst
                } else {
                    if (isExpressiveDesign) expressiveBubbleShapeReceivedFirst else ChatBubbleShapeReceivedFirst
                }
                isLastMessageByAuthor -> if (isUserMe) {
                    if (isExpressiveDesign) expressiveBubbleShapeSentLast else ChatBubbleShapeSentLast
                } else {
                    if (isExpressiveDesign) expressiveBubbleShapeReceivedLast else ChatBubbleShapeReceivedLast
                }
                else -> if (isUserMe) {
                    if (isExpressiveDesign) expressiveBubbleShapeSentMiddle else ChatBubbleShapeSentMiddle
                } else {
                    if (isExpressiveDesign) expressiveBubbleShapeReceivedMiddle else ChatBubbleShapeReceivedMiddle
                }
            },
            tonalElevation = if (isExpressiveDesign) 4.dp else 0.dp,
            shadowElevation = if (isExpressiveDesign) 2.dp else 0.dp,
        ) {
            when (message.messageType) {
                MessageType.Text -> ClickableMessage(
                    message = message,
                    isUserMe = isUserMe,
                    authorClicked = authorClicked,
                    isExpressiveDesign = isExpressiveDesign,
                )
                MessageType.Image -> ImageMessageContent(message)
                else -> ClickableMessage(
                    message = message,
                    isUserMe = isUserMe,
                    authorClicked = authorClicked,
                    isExpressiveDesign = isExpressiveDesign,
                )
            }
        }
    }
}


@Composable
fun ClickableMessage(
    message: Message,
    isUserMe: Boolean,
    authorClicked: (String) -> Unit,
    isExpressiveDesign: Boolean = true,
) {
    val uriHandler = LocalUriHandler.current

    val styledMessage = messageFormatter(
        text = message.text ?: "",
        primary = isUserMe,
    )
    
    val textColor = if (isUserMe) {
        if (isExpressiveDesign) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onPrimary
        }
    } else {
        if (isExpressiveDesign) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        }
    }
    
    ClickableText(
        text = styledMessage,
        style = MaterialTheme.typography.bodyLarge.copy(
            color = textColor,
        ),
        modifier = Modifier.padding(
            horizontal = if (isExpressiveDesign) 18.dp else 16.dp,
            vertical = if (isExpressiveDesign) 12.dp else 16.dp
        ),
        onClick = {
            styledMessage
                .getStringAnnotations(start = it, end = it)
                .firstOrNull()
                ?.let { annotation ->
                    when (annotation.tag) {
                        SymbolAnnotationType.LINK.name -> uriHandler.openUri(annotation.item)
                        SymbolAnnotationType.PERSON.name -> authorClicked(annotation.item)
                        else -> Unit
                    }
                }
        },
    )
}

@Composable
private fun ImageMessageContent(message: Message) {
    val url = message.mediaUrl
    if (url.isNullOrEmpty()) {
        Text(
            text = "[Image not available]",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp),
        )
        return
    }
    CachedImage(
        url = url,
        modifier = Modifier
            .padding(4.dp),
        contentScale = ContentScale.Crop,
        contentDescription = null,
    )
}


// ----- RECEIVED (left side) -----
private val ChatBubbleShapeReceivedFirst = RoundedCornerShape(
    topStart = 4.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 16.dp,
)

private val ChatBubbleShapeReceivedLast = RoundedCornerShape(
    topStart = 16.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 4.dp,
)

private val ChatBubbleShapeReceivedMiddle = RoundedCornerShape(
    topStart = 4.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 4.dp,
)

// ----- SENT (right side) -----
private val ChatBubbleShapeSentFirst = RoundedCornerShape(
    topStart = 16.dp, topEnd = 4.dp, bottomEnd = 16.dp, bottomStart = 16.dp,
)

private val ChatBubbleShapeSentLast = RoundedCornerShape(
    topStart = 16.dp, topEnd = 16.dp, bottomEnd = 4.dp, bottomStart = 16.dp,
)

private val ChatBubbleShapeSentMiddle = RoundedCornerShape(
    topStart = 16.dp, topEnd = 4.dp, bottomEnd = 4.dp, bottomStart = 16.dp,
)