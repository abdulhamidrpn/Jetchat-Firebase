@file:OptIn(ExperimentalMaterial3Api::class)

package com.pschat.pschatapp.presentation.screen.chats.components


import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DockedSearchBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pschat.pschatapp.R
import com.pschat.pschatapp.data.DemoData
import com.pschat.pschatapp.data.DemoData.demoChats
import com.pschat.pschatapp.domain.model.Chat
import com.pschat.pschatapp.presentation.activity.NavActivity
import com.pschat.pschatapp.presentation.components.Avatar
import com.pschat.pschatapp.presentation.components.AvatarSize
import com.pschat.pschatapp.presentation.components.CachedImage
import com.pschat.pschatapp.presentation.screen.friend_list.components.ReplyProfileImage


@Preview
@Composable
private fun AppDockedSearchBarPreview() {
    val sampleChats = DemoData.demoChats

    AppDockedSearchBar(
        chats = sampleChats,
        onSearchItemSelected = {},
        onProfileClicked = {},
        modifier = Modifier.fillMaxWidth(),
    )
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDockedSearchBar(
    chats: List<Chat>,
    onSearchItemSelected: (Chat) -> Unit,
    onProfileClicked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    val searchResults = remember { mutableStateListOf<Chat>() }
    val onExpandedChange: (Boolean) -> Unit = {
        expanded = it
    }

    LaunchedEffect(query) {
        searchResults.clear()
        if (query.isNotEmpty()) {
            searchResults.addAll(
                chats.filter {
                    it.chatName.startsWith(
                        prefix = query,
                        ignoreCase = true,
                    ) || it.lastMessageText.startsWith(
                        prefix = query,
                        ignoreCase = true,
                    )
                },
            )
        }
    }

    DockedSearchBar(
        inputField = {
            SearchBarDefaults.InputField(
                query = query,
                onQueryChange = {
                    query = it
                },
                onSearch = { expanded = false },
                expanded = expanded,
                onExpandedChange = onExpandedChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(text = "Search chats & messages") },
                leadingIcon = {
                    if (expanded) {

                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            modifier = Modifier
                                .padding(start = 16.dp)
                                .clickable {
                                    expanded = false
                                    query = ""
                                },
                        )
                    } else {

                        Icon(
                            Icons.Default.Search, contentDescription = "Search",
                            modifier = Modifier.padding(start = 16.dp),
                        )
                    }
                },
                trailingIcon = {
                    Avatar(
                        imageUrl = NavActivity.currentUser.avatarUrl, // TODO: Get user avatar
                        name = NavActivity.currentUser.displayName, // TODO: Get user name
                        size = AvatarSize.Small,
                        modifier = Modifier.clickable(
                            onClick = onProfileClicked
                        )
                    )
                },
            )
        },
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        modifier = modifier,
        content = {
            if (searchResults.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {


                    items(items = searchResults, key = { it.chatId }) { chat ->
                        ListItem(
                            headlineContent = { Text(chat.chatName) },
                            supportingContent = {
                                Text(
                                    chat.lastMessageText, maxLines = 1,
                                )
                            },
                            leadingContent = {
                                Box {

                                    Avatar(
                                        imageUrl = chat.chatImageUrl, // TODO: Get user avatar
                                        name = chat.chatName, // TODO: Get user name
                                        size = AvatarSize.Medium,
                                        showPresence = true,
                                        presence = chat.members.find {
                                            // Show presence of the other user in direct chats
                                            it.userId != NavActivity.currentUser.userId
                                        }?.presence,
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {

                                    onSearchItemSelected.invoke(chat)
                                    query = ""
                                    expanded = false
                                },
                        )
                    }
                }
            } else if (query.isNotEmpty()) {
                EmptySearchState(query = query)
            } else {
                // Show recent searches or suggestions
                RecentSearchesSection()
            }
        },
    )
}


@Composable
private fun RecentSearchesSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
    ) {
        Text(
            text = "Recent searches",
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.SemiBold,
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 12.dp),
        )

        // You can add recent search items here
        Text(
            text = "Start typing to search chats and messages",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
        )
    }
}

@Composable
private fun EmptySearchState(query: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = null,
            modifier = Modifier
                .size(48.dp)
                .padding(bottom = 16.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
        )

        Text(
            text = "No results found",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Medium,
            ),
            color = MaterialTheme.colorScheme.onSurface,
        )

        Text(
            text = "Try searching for \"$query\" with different keywords",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Preview
@Composable
private fun RecentSearchSectionPreview() {
    RecentSearchesSection()
}
