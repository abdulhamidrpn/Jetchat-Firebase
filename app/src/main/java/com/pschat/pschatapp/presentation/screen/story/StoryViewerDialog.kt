package com.pschat.pschatapp.presentation.screen.story

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.pschat.pschatapp.domain.model.Story
import com.pschat.pschatapp.domain.model.StoryType
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun StoryViewerDialog(
    stories: List<Story>,
    initialStoryIndex: Int = 0,
    onDismiss: () -> Unit,
    onReaction: (String, String) -> Unit
) {
    if (stories.isEmpty()) {
        onDismiss()
        return
    }

    var currentStoryIndex by remember { mutableStateOf(initialStoryIndex.coerceIn(0, stories.size - 1)) }
    var isPaused by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    
    // Progress tracking
    val storyDuration = 5000L // 5 seconds per story
    var progress by remember { mutableStateOf(0f) }
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        label = "StoryProgress"
    )
    
    // Auto-advance timer
    LaunchedEffect(currentStoryIndex, isPaused) {
        if (!isPaused) {
            progress = 0f
            val startTime = System.currentTimeMillis()
            while (progress < 1f && !isPaused) {
                val currentTime = System.currentTimeMillis()
                progress = ((currentTime - startTime).toFloat() / storyDuration).coerceIn(0f, 1f)
                delay(16) // Approximately 60fps
                
                if (progress >= 1f) {
                    if (currentStoryIndex < stories.size - 1) {
                        currentStoryIndex++
                    } else {
                        onDismiss()
                    }
                }
            }
        }
    }
    
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        val currentStory = stories[currentStoryIndex]
        
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { position ->
                            val width = size.width
                            if (position.x < width / 3) {
                                // Tap on left third - go to previous story
                                if (currentStoryIndex > 0) {
                                    currentStoryIndex--
                                }
                            } else if (position.x > width * 2 / 3) {
                                // Tap on right third - go to next story
                                if (currentStoryIndex < stories.size - 1) {
                                    currentStoryIndex++
                                } else {
                                    onDismiss()
                                }
                            } else {
                                // Tap in middle - pause/resume
                                isPaused = !isPaused
                            }
                        },
                        onLongPress = {
                            isPaused = true
                        }
                    )
                }
        ) {
            // Story content
            when (currentStory.type) {
                StoryType.Image -> {
                    AsyncImage(
                        model = currentStory.mediaUrl,
                        contentDescription = "Story Image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                StoryType.Video -> {
                    // Video player would go here
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.DarkGray),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Video Story", color = Color.White)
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
                            text = currentStory.caption ?: "",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(32.dp)
                        )
                    }
                }
            }
            
            // Progress indicators
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                stories.forEachIndexed { index, _ ->
                    val indicatorProgress = when {
                        index < currentStoryIndex -> 1f
                        index > currentStoryIndex -> 0f
                        else -> animatedProgress
                    }
                    
                    LinearProgressIndicator(
                        progress = { indicatorProgress },
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp),
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.3f)
                    )
                }
            }
            
            // Top bar with user info and close button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .padding(top = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // User avatar placeholder
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                )
                
                Spacer(modifier = Modifier.width(12.dp))
                
                // User name and timestamp
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "User Name", // Replace with actual user name
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    
                    val dateFormat = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
                    val timeString = dateFormat.format(Date(currentStory.createdAtEpochMs))
                    
                    Text(
                        text = timeString,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
                
                // Close button
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White
                    )
                }
            }
            
            // Bottom bar with caption and reactions
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            ) {
                // Caption
                if (!currentStory.caption.isNullOrBlank() && currentStory.type != StoryType.Text) {
                    Text(
                        text = currentStory.caption,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }
                
                // Reaction bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(32.dp))
                        .background(Color.Black.copy(alpha = 0.5f))
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Reaction buttons
                    listOf("❤️", "👍", "😮", "😂", "😢").forEach { emoji ->
                        IconButton(
                            onClick = {
                                onReaction(currentStory.storyId, emoji)
                                scope.launch {
                                    isPaused = false
                                }
                            },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Text(
                                text = emoji,
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.weight(1f))
                    
                    // More options
                    IconButton(onClick = { /* Show more options */ }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "More Options",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}