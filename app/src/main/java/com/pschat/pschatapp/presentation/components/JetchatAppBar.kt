@file:OptIn(ExperimentalMaterial3Api::class)

package com.pschat.pschatapp.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pschat.pschatapp.R
import com.pschat.pschatapp.theme.JetchatTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JetchatAppBar(
    modifier: Modifier = Modifier,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    onNavIconPressed: () -> Unit = { },
    title: @Composable () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
    isExpressiveDesign: Boolean = true,
) {
    val containerColor = if (isExpressiveDesign) {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.95f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    
    val elevation = if (isExpressiveDesign) {
        4.dp
    } else {
        0.dp
    }
    
    CenterAlignedTopAppBar(
        modifier = modifier,
        actions = actions,
        title = title,
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = containerColor,
            scrolledContainerColor = containerColor,
            navigationIconContentColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            actionIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        navigationIcon = {
            JetchatIcon(
                contentDescription = stringResource(id = R.string.navigation_drawer_open),
                modifier = Modifier
                    .size(if (isExpressiveDesign) 68.dp else 64.dp)
                    .clickable(onClick = onNavIconPressed)
                    .padding(16.dp),
            )
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(name = "Light Theme - Standard")
@Composable
fun JetchatAppBarPreview() {
    JetchatTheme(isExpressiveDesign = false) {
        JetchatAppBar(
            title = { Text("Preview!") },
            isExpressiveDesign = false
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(name = "Light Theme - Expressive")
@Composable
fun JetchatAppBarPreviewExpressive() {
    JetchatTheme(isExpressiveDesign = true) {
        JetchatAppBar(
            title = { Text("Preview!") },
            isExpressiveDesign = true
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(name = "Dark Theme - Standard")
@Composable
fun JetchatAppBarPreviewDark() {
    JetchatTheme(isDarkTheme = true, isExpressiveDesign = false) {
        JetchatAppBar(
            title = { Text("Preview!") },
            isExpressiveDesign = false
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(name = "Dark Theme - Expressive")
@Composable
fun JetchatAppBarPreviewDarkExpressive() {
    JetchatTheme(isDarkTheme = true, isExpressiveDesign = true) {
        JetchatAppBar(
            title = { Text("Preview!") },
            isExpressiveDesign = true
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationAppBar(
    modifier: Modifier = Modifier,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    onNavIconPressed: () -> Unit = { },
    title: @Composable () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
    isExpressiveDesign: Boolean = true,
) {
    val containerColor = if (isExpressiveDesign) {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.95f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    
    TopAppBar(
        modifier = modifier,
        actions = actions,
        title = title,
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = containerColor,
            scrolledContainerColor = containerColor,
            navigationIconContentColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            actionIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        navigationIcon = {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(if (isExpressiveDesign) 68.dp else 64.dp)
                    .clickable(onClick = onNavIconPressed)
                    .padding(16.dp)
            )
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(name = "Conversation Light - Standard")
@Composable
fun ConversationAppBarPreview() {
    JetchatTheme(isExpressiveDesign = false) {
        ConversationAppBar(
            title = { Text("Preview!") },
            isExpressiveDesign = false
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(name = "Conversation Light - Expressive")
@Composable
fun ConversationAppBarPreviewExpressive() {
    JetchatTheme(isExpressiveDesign = true) {
        ConversationAppBar(
            title = { Text("Preview!") },
            isExpressiveDesign = true
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(name = "Conversation Dark - Standard")
@Composable
fun ConversationAppBarPreviewDark() {
    JetchatTheme(isDarkTheme = true, isExpressiveDesign = false) {
        ConversationAppBar(
            title = { Text("Preview!") },
            isExpressiveDesign = false
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(name = "Conversation Dark - Expressive")
@Composable
fun ConversationAppBarPreviewDarkExpressive() {
    JetchatTheme(isDarkTheme = true, isExpressiveDesign = true) {
        ConversationAppBar(
            title = { Text("Preview!") },
            isExpressiveDesign = true
        )
    }
}
