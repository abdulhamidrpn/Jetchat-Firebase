package com.pschat.pschatapp.presentation.screen.friend_list

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pschat.pschatapp.data.DemoData
import com.pschat.pschatapp.presentation.screen.friend_list.components.AppDockedSearchBar
import com.pschat.pschatapp.presentation.screen.friend_list.components.FriendListItem
import com.pschat.pschatapp.theme.JetchatTheme


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FriendListScreen(
    uiState: FriendListUiState,
    onEvent: (FriendListEvent) -> Unit,
) {

    var expanded by remember { mutableStateOf(false) }


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Friends") },
                navigationIcon = {
                    IconButton(onClick = { onEvent(FriendListEvent.OnBack) }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(it),
        ) {

            AppDockedSearchBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                users = uiState.friends,
                onSearchItemSelected = { friend ->
                    onEvent(FriendListEvent.OnFriendClicked(friend))
                },
            )

            if (!expanded) {
                if (uiState.isLoading) {
                    Text("Loading friends...")
                } else if (uiState.error != null) {
                    Text("Error: ${uiState.error}")
                } else if (uiState.friends.isEmpty()) {
                    Text("No friends found.")
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        items(uiState.friends) { friend ->
                            FriendListItem(
                                friend = friend,
                                onClick = { user ->
                                    onEvent(FriendListEvent.OnFriendClicked(user))
                                },
                            )

                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewFriendListScreen() {
    JetchatTheme {
        FriendListScreen(
            uiState = FriendListUiState(friends = DemoData.demoUsers),
            onEvent = {},
        )
    }
}