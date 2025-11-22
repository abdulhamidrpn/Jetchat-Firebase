package com.pschat.pschatapp.presentation.screen.chats

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import com.pschat.pschatapp.data.DemoData.demoChats
import com.pschat.pschatapp.presentation.activity.NavActivity
import com.pschat.pschatapp.presentation.screen.chats.components.AppDockedSearchBar
import com.pschat.pschatapp.presentation.screen.chats.components.ChatAppBar
import com.pschat.pschatapp.presentation.screen.chats.components.ChatList
import com.pschat.pschatapp.presentation.screen.chats.components.NewMessageFab
import kotlinx.coroutines.flow.flowOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatsScreen(
    uiState: ChatsUiState,
    onEvent: (ChatsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lazyPagingItems = uiState.chats?.collectAsLazyPagingItems()
    val scrollState = rememberLazyListState()

    Scaffold(
        topBar = {
            ChatAppBar(
                openDrawer = { onEvent(ChatsEvent.OnNavIconClicked) },
                openProfile = { onEvent(ChatsEvent.OnProfileClicked(NavActivity.currentUser.userId)) },
                openUserSearch = { onEvent(ChatsEvent.OnUserSearchClicked) }
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            val fabExtended by remember { derivedStateOf { scrollState.firstVisibleItemIndex == 0 } }
            NewMessageFab(
                extended = fabExtended,
                modifier = Modifier.navigationBarsPadding(),
                onFabClicked = {
                    onEvent(ChatsEvent.OnNewChatClicked)
                },
            )
        },
    ) { padding ->
        Surface(
            modifier = modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Box(modifier = modifier) {

                AppDockedSearchBar(
                    chats = uiState.searchChats,
                    onSearchItemSelected = { onEvent(ChatsEvent.OnChatClicked(chat = it)) },
                    onProfileClicked = { onEvent(ChatsEvent.OnProfileClicked(NavActivity.currentUser.userId)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                )

                ChatList(
                    lazyPagingItems = lazyPagingItems,
                    openedChat = null,
                    selectedChatIds = emptySet(),
                    onChatClick = { onEvent(ChatsEvent.OnChatClicked(chat = it)) },
                    onProfileClick = { onEvent(ChatsEvent.OnProfileClicked(userId = it)) },
                    chatLazyListState = scrollState,
                )
            }
        }
    }
}


@Preview
@Composable
fun ChatsScreenPreview() {

    val demoFlow = flowOf(PagingData.from(demoChats))

    ChatsScreen(
        uiState = ChatsUiState(
            searchQuery = "",
            chats = demoFlow,
        ),
        onEvent = {},
    )
}

