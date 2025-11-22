package com.pschat.pschatapp.presentation.screen.conversation.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import com.pschat.pschatapp.domain.model.Message
import com.pschat.pschatapp.domain.utils.formatDayDivider
import com.pschat.pschatapp.domain.utils.formatMessageTimestamp
import com.pschat.pschatapp.domain.utils.toDayKey
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

const val ConversationTestTag = "ConversationTestTag"
private val JumpToBottomThreshold = 56.dp

@Composable
fun MessageList(
    pagingMessages: LazyPagingItems<Message>?,
    navigateToProfile: (String) -> Unit,
    scrollState: LazyListState,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()

    // Small helper to safely peek without OOB or negative index
    fun <T : Any> LazyPagingItems<T>.safePeek(idx: Int): T? =
        if (idx in 0 until this.itemCount) this.peek(idx) else null

    Box(modifier = modifier) {
        LazyColumn(
            reverseLayout = true,
            state = scrollState,
            modifier = Modifier
                .testTag(ConversationTestTag)
                .fillMaxSize(),
        ) {
            val itemCount = pagingMessages?.itemCount ?: 0

            // Render paged items by index (safe for Paging)
            items(count = itemCount) { index ->
                // Obtain item (may be null while loading)
                val contentMessage = pagingMessages?.get(index)
                val content = pagingMessages?.get(index)?.copy(text = "$index = ${contentMessage?.text}")

                if (content == null) {
                    // Placeholder while item is being loaded
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    )
                    return@items
                }


                // Peek neighbors (reverseLayout means newer messages have lower indices)
                val prevMessage = pagingMessages.safePeek(index - 1) // Older message (below in UI)
                val nextMessage = pagingMessages.safePeek(index + 1) // Newer message (above in UI)

                // Determine if time divider should be shown (for last message in a time group)
                val shouldShowTimeDivider = nextMessage?.let {
                    val diffMinutes = TimeUnit.MILLISECONDS.toMinutes(
                        kotlin.math.abs(content.createdAt - it.createdAt),
                    )
                    diffMinutes > 5 // Show time if > 5 minutes gap to next message
                } ?: false // Always show for the newest message (first in reverse layout)

                // Determine if this is the last message of the day
                val currentDate = formatMessageTimestamp(content.createdAt)
                val nextDate = formatMessageTimestamp(nextMessage?.createdAt ?: 0L)
                val isLastMessageOfDay = nextDate != currentDate // Last message if day changes or it's the newest

                // Determine author grouping for message bubble styling
                val prevAuthor = prevMessage?.authorName
                val nextAuthor = nextMessage?.authorName
                val isFirstMessageByAuthor = prevAuthor != content.authorName
                val isLastMessageByAuthor = nextAuthor != content.authorName

                // ----- Day divider -----
                val currentDateKey = content.createdAt.toDayKey()
                val nextDateKey = nextMessage?.createdAt?.toDayKey()
                val shouldShowDayDivider = currentDateKey != nextDateKey || index == itemCount - 1


                // Render the message
                MessageItem(
                    onAuthorClick = { name -> navigateToProfile(name) },
                    message = content,
                    isFirstMessageByAuthor = isFirstMessageByAuthor,
                    isLastMessageByAuthor = isLastMessageByAuthor,
                    authorSendingTimeVisibility = shouldShowTimeDivider,
                )


                if (shouldShowDayDivider) {
                    DayHeader(formatDayDivider(content.createdAt))
                }
            }

            // Loading / error indicators
            when {
                pagingMessages?.loadState?.refresh is LoadState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }

                pagingMessages?.loadState?.append is LoadState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }

                pagingMessages?.loadState?.refresh is LoadState.Error -> {
                    val e = (pagingMessages.loadState.refresh as LoadState.Error).error
                    item {
                        Text("Error: ${e.localizedMessage}", modifier = Modifier.padding(8.dp))
                    }
                }
            }
        }

        // Jump to bottom button logic
        val jumpThreshold = with(LocalDensity.current) { JumpToBottomThreshold.toPx() }
        val jumpToBottomButtonEnabled by remember {
            derivedStateOf {
                scrollState.firstVisibleItemIndex != 0 ||
                        scrollState.firstVisibleItemScrollOffset > jumpThreshold
            }
        }

        JumpToBottom(
            enabled = jumpToBottomButtonEnabled,
            onClicked = {
                scope.launch {
                    scrollState.animateScrollToItem(0)
                }
            },
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}
