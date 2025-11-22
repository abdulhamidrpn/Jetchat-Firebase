package com.pschat.pschatapp.presentation.screen.friend_list.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pschat.pschatapp.domain.model.Presence
import com.pschat.pschatapp.domain.model.PresenceState
import com.pschat.pschatapp.domain.model.User
import com.pschat.pschatapp.presentation.components.Avatar
import com.pschat.pschatapp.theme.JetchatTheme

@Composable
fun FriendListItem(
    friend: User,
    onClick: (User) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick(friend) }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {

        Avatar(
            imageUrl = friend.avatarUrl ?: "",
            name = friend.displayName,
            showPresence = true,
            presence = friend.presence,
        )

        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = friend.displayName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = friend.statusMessage ?: "", // Assuming userId can be email or unique identifier
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewFriendListItem() {
    JetchatTheme {
        FriendListItem(
            friend = User(
                userId = "john.doe@example.com",
                displayName = "John Doe",
                avatarUrl = "https://example.com/avatar.jpg",
                statusMessage = "Hi, I'm using Ps Chat",
                presence = Presence(state = PresenceState.Online),
            ),
            onClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewFriendListItemOffline() {
    JetchatTheme {
        FriendListItem(
            friend = User(
                userId = "jane.doe@example.com",
                displayName = "Jane Doe",
                avatarUrl = "https://example.com/avatar2.jpg",
                statusMessage = "Hi, I'm using Ps Chat",
                presence = Presence(state = PresenceState.Offline),
            ),
            onClick = {},
        )
    }
}
