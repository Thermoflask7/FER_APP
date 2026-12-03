package zaragoza.mateo.ferpantallas.vistas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import zaragoza.mateo.ferpantallas.R
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import zaragoza.mateo.ferpantallas.modelos.Event
import zaragoza.mateo.ferpantallas.modelos.Post
import zaragoza.mateo.ferpantallas.modelos.UserProfile
import zaragoza.mateo.ferpantallas.modelos.matchesProfile
import zaragoza.mateo.ferpantallas.viewmodels.EventVM
import zaragoza.mateo.ferpantallas.viewmodels.PostVM
import java.time.LocalDateTime

internal sealed class FeedItem {
    abstract val id: String
    abstract val dateTime: LocalDateTime
    abstract val searchText: String
    abstract val audiences: Set<String>
    abstract val levels: Set<String>

    data class PostItem(val post: Post) : FeedItem() {
        override val id: String = "post_${post.id}"
        override val dateTime: LocalDateTime = post.createdAt
        override val searchText: String =
            listOfNotNull(post.title, post.description, post.body).joinToString(" ")
        override val audiences: Set<String> = post.audiences
        override val levels: Set<String> = post.levels
    }

    data class EventItem(val event: Event) : FeedItem() {
        override val id: String = "event_${event.id}"
        override val dateTime: LocalDateTime = event.createdAt
        override val searchText: String =
            listOfNotNull(event.title, event.description, event.location, event.address)
                .joinToString(" ")
        override val audiences: Set<String> = event.audiences
        override val levels: Set<String> = event.levels
    }
}

internal fun buildFeedItems(posts: List<Post>, events: List<Event>): List<FeedItem> =
    buildList<FeedItem> {
        addAll(posts.map { FeedItem.PostItem(it) })
        addAll(events.map { FeedItem.EventItem(it) })
    }.sortedByDescending { it.dateTime }

internal fun FeedItem.matches(query: String): Boolean {
    val q = query.trim()
    return q.isEmpty() || searchText.contains(q, ignoreCase = true)
}

internal fun FeedItem.visibleTo(profile: UserProfile): Boolean =
    matchesProfile(audiences, levels, profile)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainFeed(
    modifier: Modifier = Modifier,
    postViewModel: PostVM = viewModel(),
    eventViewModel: EventVM = viewModel(),
    onPostClick: (Int) -> Unit = {},
    onEventClick: (Int) -> Unit = {},
    profile: UserProfile = UserProfile(),
    bottomPadding: Dp = 0.dp,
) {
    val posts by postViewModel.posts.collectAsStateWithLifecycle()
    val events by eventViewModel.events.collectAsStateWithLifecycle()
    val postsLoading by postViewModel.isLoading.collectAsStateWithLifecycle()
    val eventsLoading by eventViewModel.isLoading.collectAsStateWithLifecycle()
    val postsError by postViewModel.error.collectAsStateWithLifecycle()
    val eventsError by eventViewModel.error.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }

    val items = remember(posts, events, query, profile) {
        buildFeedItems(posts, events)
            .filter { it.visibleTo(profile) && it.matches(query) }
    }
    val error = postsError ?: eventsError
    val loading = postsLoading || eventsLoading

    Column(modifier = modifier.fillMaxSize()) {
        PullToRefreshBox(
            isRefreshing = loading,
            onRefresh = {
                postViewModel.refresh()
                eventViewModel.refresh()
            },
            modifier = Modifier.weight(1f)
        ) {
            FeedList(
                items = items,
                onPostClick = onPostClick,
                onEventClick = onEventClick,
                onPostLike = postViewModel::toggleLike,
                onEventLike = eventViewModel::toggleLike,
                isLoading = loading && items.isEmpty(),
                emptyMessage = when {
                    error != null && items.isEmpty() ->
                        stringResource(R.string.feed_error_retry, error)
                    query.isBlank() -> stringResource(R.string.feed_empty)
                    else -> stringResource(R.string.feed_no_results, query)
                },
                modifier = Modifier.fillMaxSize(),
                header = {
                    Column {
                        SearchField(
                            query = query,
                            onQueryChange = { query = it }
                        )
                        if (error != null && items.isNotEmpty()) {
                            Text(
                                text = error,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    }
                },
                bottomPadding = bottomPadding
            )
        }
    }
}

@Composable
fun LikesScreen(
    modifier: Modifier = Modifier,
    postViewModel: PostVM = viewModel(),
    eventViewModel: EventVM = viewModel(),
    onPostClick: (Int) -> Unit = {},
    onEventClick: (Int) -> Unit = {},
    bottomPadding: Dp = 0.dp,
) {
    val likedPosts by postViewModel.likedPosts.collectAsStateWithLifecycle()
    val likedEvents by eventViewModel.likedEvents.collectAsStateWithLifecycle()
    val postsLoading by postViewModel.isLoading.collectAsStateWithLifecycle()
    val eventsLoading by eventViewModel.isLoading.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }

    val items = remember(likedPosts, likedEvents, query) {
        buildFeedItems(likedPosts, likedEvents)
            .filter { it.matches(query) }
    }

    Column(modifier = modifier.fillMaxSize()) {
        FeedList(
            items = items,
            onPostClick = onPostClick,
            onEventClick = onEventClick,
            onPostLike = postViewModel::toggleLike,
            onEventLike = eventViewModel::toggleLike,
            isLoading = (postsLoading || eventsLoading) && items.isEmpty(),
            emptyMessage = if (query.isBlank()) {
                stringResource(R.string.likes_empty)
            } else {
                stringResource(R.string.feed_no_results, query)
            },
            modifier = Modifier.weight(1f),
            header = {
                Column {
                    Text(
                        text = stringResource(R.string.likes_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                    SearchField(
                        query = query,
                        onQueryChange = { query = it }
                    )
                }
            },
            bottomPadding = bottomPadding
        )
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .shadow(4.dp, RoundedCornerShape(50)),
        singleLine = true,
        shape = RoundedCornerShape(50),
        placeholder = { Text(stringResource(R.string.feed_search_hint)) },
        leadingIcon = {
            Icon(imageVector = Icons.Default.Search, contentDescription = null)
        },
        trailingIcon = if (query.isNotEmpty()) {
            {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.cd_clear_search)
                    )
                }
            }
        } else {
            null
        },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent
        )
    )
}

@Composable
internal fun FeedList(
    items: List<FeedItem>,
    onPostClick: (Int) -> Unit,
    onEventClick: (Int) -> Unit,
    onPostLike: (Int) -> Unit,
    onEventLike: (Int) -> Unit,
    emptyMessage: String,
    isLoading: Boolean = false,
    modifier: Modifier = Modifier,
    header: (@Composable () -> Unit)? = null,
    bottomPadding: Dp = 0.dp,
) {
    if (items.isEmpty()) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            if (header != null) {
                Box(Modifier.padding(horizontal = 20.dp)) { header() }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 40.dp, start = 24.dp, end = 24.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                if (isLoading) {
                    CircularProgressIndicator()
                } else {
                    Text(
                        text = emptyMessage,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.secondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    } else {
        LazyColumn(
            modifier = modifier,
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 4.dp,
                bottom = 20.dp + bottomPadding
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            if (header != null) {
                item(key = "header") { header() }
            }
            items(
                items = items,
                key = { it.id }
            ) { item ->
                when (item) {
                    is FeedItem.PostItem -> PostCard(
                        post = item.post,
                        onClick = { onPostClick(item.post.id) },
                        onLikeClick = { onPostLike(item.post.id) }
                    )

                    is FeedItem.EventItem -> EventCard(
                        event = item.event,
                        onClick = { onEventClick(item.event.id) },
                        onLikeClick = { onEventLike(item.event.id) }
                    )
                }
            }
        }
    }
}
@Composable
fun PostCard(
    post: Post,
    onClick: () -> Unit,
    onLikeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FeedCard(
        imageUrl = post.thumbnail,
        title = post.title,
        description = post.description ?: post.body,
        liked = post.hasLiked,
        onClick = onClick,
        onLikeClick = onLikeClick,
        modifier = modifier
    )
}

@Composable
fun EventCard(
    event: Event,
    onClick: () -> Unit,
    onLikeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FeedCard(
        imageUrl = event.photo,
        title = event.title,
        description = event.description,
        liked = event.hasLiked,
        onClick = onClick,
        onLikeClick = onLikeClick,
        modifier = modifier,
        badge = stringResource(R.string.feed_event_badge)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FeedCard(
    imageUrl: String?,
    title: String?,
    description: String?,
    liked: Boolean,
    onClick: () -> Unit,
    onLikeClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: String? = null
) {
    val hasImage = !imageUrl.isNullOrBlank()

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            if (hasImage) {
                Box {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .background(Color.Gray.copy(alpha = 0.15f))
                    )

                    if (badge != null) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.85f))
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }

                    LikeCircleButton(
                        liked = liked,
                        onClick = onLikeClick,
                        size = 48.dp,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!title.isNullOrBlank()) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (!description.isNullOrBlank()) {
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}