package com.pschat.pschatapp.presentation.components

import com.pschat.pschatapp.R
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.pschat.pschatapp.domain.model.Presence
import com.pschat.pschatapp.domain.model.PresenceState


@Composable
fun Avatar(
    imageUrl: String?,
    name: String,
    modifier: Modifier = Modifier,
    size: AvatarSize = AvatarSize.Medium,
    showPresence: Boolean = false,
    presence: Presence? = null,
    onClick: () -> Unit = {},
) {
    Box(modifier = modifier.clickable(onClick = onClick)) {
        Box(
            modifier = Modifier
                .size(size.size)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .border(
                    width = if (showPresence) 2.dp else 0.dp,
                    color = if (presence?.state == PresenceState.Online) Color.Green else Color.Gray,
                    shape = CircleShape,
                ),
        ) {
            if (!imageUrl.isNullOrEmpty()) {
                // TODO: Update it with Cached Image when it supports compose
                if (LocalInspectionMode.current) {
                    // In Preview mode -> show placeholder
                    Image(
                        painter = painterResource(id = R.drawable.someone_else),
                        contentDescription = name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                }

            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = name.take(1).uppercase(),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontSize = size.textSize,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        if (showPresence && presence != null ) {
            PresenceIndicator(
                presence = presence,
                modifier = Modifier.align(Alignment.BottomEnd),
            )
        }
    }
}

@Composable
private fun PresenceIndicator(
    presence: Presence,
    modifier: Modifier = Modifier,
) {
    val color = when (presence.state) {
        PresenceState.Online -> Color.Green
        PresenceState.Offline -> Color.Gray
        PresenceState.Away -> Color.Red
    }

    Box(
        modifier = modifier
            .size(14.dp)
            .clip(CircleShape)
            .background(color)
            .border(
                width = 2.dp,
                color = MaterialTheme.colorScheme.surface,
                shape = CircleShape,
            ),
    )
}

enum class AvatarSize(val size: Dp, val textSize: TextUnit) {
    Small(32.dp, 12.sp),
    Medium(48.dp, 16.sp),
    Large(64.dp, 20.sp),
    ExtraLarge(96.dp, 24.sp)
}



@Preview(showBackground = true)
@Composable
fun AvatarPreviewWithImage() {
    MaterialTheme {
        Avatar(
            imageUrl = "https://api.dicebear.com/9.x/lorelei/svg?seed=Fatima%20Zahra",
            name = "Fatima Zahra",
            showPresence = true,
            presence = Presence(state = PresenceState.Online),
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AvatarPreviewWithoutImage() {
    MaterialTheme {
        Avatar(
            imageUrl = null,
            name = "Ali",
            showPresence = true,
            presence = Presence(state = PresenceState.Offline),
        )
    }
}
