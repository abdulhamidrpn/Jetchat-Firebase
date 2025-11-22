package com.pschat.pschatapp.presentation.screen.story

import android.Manifest
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.pschat.pschatapp.domain.model.Story
import com.pschat.pschatapp.domain.model.StoryType
import com.pschat.pschatapp.presentation.components.PermissionHandler
import com.pschat.pschatapp.presentation.components.PermissionStatus
import com.pschat.pschatapp.presentation.components.PermissionUtils
import com.pschat.pschatapp.presentation.components.openAppSettings
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun StoryScreen(
    state: StoryUiState,
    onPublish: (StoryDraft) -> Unit,
    onBack: () -> Unit,
    onReactToStory: (String, String) -> Unit = { _, _ -> },
) {
    var showStoryCreation by remember { mutableStateOf(false) }
    var showStoryViewer by remember { mutableStateOf(false) }
    var selectedStoryIndex by remember { mutableStateOf(0) }
    var selectedStoryList by remember { mutableStateOf<List<Story>>(emptyList()) }
    
    val context = LocalContext.current
    
    // Permission handling
    var cameraPermissionStatus by remember { mutableStateOf<PermissionStatus?>(null) }
    
    if (showStoryCreation) {
        StoryCreationScreen(
            onBack = { showStoryCreation = false },
            onPublish = { draft ->
                onPublish(draft)
                showStoryCreation = false
            }
        )
    } else if (showStoryViewer && selectedStoryList.isNotEmpty()) {
        StoryViewerDialog(
            stories = selectedStoryList,
            initialStoryIndex = selectedStoryIndex,
            onDismiss = { showStoryViewer = false },
            onReaction = { storyId, reaction -> 
                onReactToStory(storyId, reaction)
            }
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Create Story Button
            CreateStoryButton(
                onClick = {
                    showStoryCreation = true
                }
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // My Stories
            if (state.myStories.isNotEmpty()) {
                Text(
                    "My Stories", 
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(state.myStories) { story ->
                        StoryCard(
                            story = story,
                            onClick = {
                                selectedStoryList = state.myStories
                                selectedStoryIndex = state.myStories.indexOf(story)
                                showStoryViewer = true
                            }
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
            }
            
            // Friends' Stories
            if (state.friendsStories.isNotEmpty()) {
                Text(
                    "Friends' Stories", 
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(state.friendsStories) { story ->
                        StoryCard(
                            story = story,
                            onClick = {
                                selectedStoryList = state.friendsStories
                                selectedStoryIndex = state.friendsStories.indexOf(story)
                                showStoryViewer = true
                            }
                        )
                    }
                }
            }
            
            // If no stories
            if (state.myStories.isEmpty() && state.friendsStories.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No stories yet. Create your first story!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
    
    // Handle camera permission if needed
    if (cameraPermissionStatus == PermissionStatus.DENIED) {
        PermissionHandler(
            permission = PermissionUtils.CAMERA_PERMISSION,
            rationale = "Camera permission is needed to create photo stories",
            onPermissionResult = { status ->
                cameraPermissionStatus = status
            }
        )
    }
}

@Composable
private fun CreateStoryButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(80.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(
                width = 2.dp,
                color = MaterialTheme.colorScheme.primary,
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Create Story",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(32.dp)
        )
    }
}

@Composable
private fun StoryCard(story: Story, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(80.dp)
    ) {
        // Story preview
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .border(
                    width = 2.dp,
                    color = MaterialTheme.colorScheme.primary,
                    shape = CircleShape
                )
                .clickable(onClick = onClick)
        ) {
            when (story.type) {
                StoryType.Image -> {
                    AsyncImage(
                        model = story.mediaUrl,
                        contentDescription = "Story Image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                StoryType.Video -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.DarkGray),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Video", color = Color.White)
                    }
                }
                StoryType.Text -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = story.caption?.take(1) ?: "T",
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
        
        // Time ago
        Spacer(modifier = Modifier.height(4.dp))
        val timeAgo = getTimeAgo(story.createdAtEpochMs)
        Text(
            text = timeAgo,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun getTimeAgo(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    
    return when {
        diff < 60 * 1000 -> "Just now"
        diff < 60 * 60 * 1000 -> "${diff / (60 * 1000)}m"
        diff < 24 * 60 * 60 * 1000 -> "${diff / (60 * 60 * 1000)}h"
        else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(timestamp))
    }
}


