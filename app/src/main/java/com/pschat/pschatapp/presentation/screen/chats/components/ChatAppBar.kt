package com.pschat.pschatapp.presentation.screen.chats.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pschat.pschatapp.R
import com.pschat.pschatapp.presentation.components.JetchatIcon


@Preview
@Composable
private fun ChatAppBarPreview() {
    ChatAppBar(
        openDrawer = {},
        openProfile = { },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatAppBar(
    openDrawer: () -> Unit,
    openProfile: () -> Unit,
    openUserSearch: () -> Unit = {},
) {

    TopAppBar(
        title = {
            Text(
                "Chats",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                ),
            )
        },
        navigationIcon = {
            JetchatIcon(
                contentDescription = stringResource(id = R.string.navigation_drawer_open),
                modifier = Modifier
                    .size(64.dp)
                    .clickable(onClick = openDrawer)
                    .padding(16.dp),
            )
        },
        actions = {
            IconButton(onClick = openUserSearch) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_search),
                    contentDescription = "Search Users",
                    modifier = Modifier.size(24.dp),
                )
            }
            IconButton(onClick = openProfile) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_baseline_person_24),
                    contentDescription = "My Profile",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = { /* TODO: Open settings */ }) {
                Icon(
                    Icons.Default.MoreVert,
                    contentDescription = "More options",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
    )
}