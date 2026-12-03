package zaragoza.mateo.ferpantallas.vistas

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import zaragoza.mateo.ferpantallas.R
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.util.Locale

val AppBackground = Color(0xFFF2F2F7)
internal val DetailBackground = Color(0xFF1A3989)
internal val DividerColor = Color(0xFFB5B5B5)
internal val SpanishLocale: Locale = Locale.forLanguageTag("es-MX")

internal fun UriHandler.openSafely(context: Context, url: String) {
    val failed = context.getString(R.string.link_open_failed)
    if (url.isBlank()) {
        Toast.makeText(context, failed, Toast.LENGTH_SHORT).show()
        return
    }
    try {
        openUri(url)
    } catch (e: Exception) {
        Toast.makeText(context, failed, Toast.LENGTH_SHORT).show()
    }
}

@Composable
internal fun CircleIconButton(
    imageVector: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    tint: Color = MaterialTheme.colorScheme.secondary
) {
    val animatedContainer by animateColorAsState(
        targetValue = containerColor,
        animationSpec = tween(200),
        label = "circleButtonContainer"
    )
    val animatedTint by animateColorAsState(
        targetValue = tint,
        animationSpec = tween(200),
        label = "circleButtonTint"
    )

    Box(
        modifier = modifier
            .size(size)
            .shadow(3.dp, CircleShape)
            .background(animatedContainer, CircleShape)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            tint = animatedTint
        )
    }
}

@Composable
internal fun LikeCircleButton(
    liked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    CircleIconButton(
        imageVector = if (liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
        contentDescription = stringResource(
            if (liked) R.string.cd_remove_like else R.string.cd_like,
        ),
        onClick = onClick,
        modifier = modifier,
        size = size,
        containerColor = if (liked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
        tint = if (liked) Color.White else MaterialTheme.colorScheme.secondary
    )
}

@Composable
fun FerTopBar(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(AppBackground)
            .statusBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(76.dp)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.brand_logo_stacked),
                color = Color.White,
                textAlign = TextAlign.Center,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                lineHeight = 15.sp
            )
        }
    }
}

@Composable
internal fun LoadingMessage(onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator()
        TextButton(onClick = onBack) {
            Text(stringResource(R.string.action_back))
        }
    }
}

@Composable
internal fun NotFoundMessage(text: String, onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = text, style = MaterialTheme.typography.titleMedium)
        TextButton(onClick = onBack) {
            Text(stringResource(R.string.action_back))
        }
    }
}


@Composable
internal fun DetailLayout(
    imageUrl: String?,
    imageDescription: String?,
    shareText: String,
    liked: Boolean,
    onBack: () -> Unit,
    onLikeClick: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val context = LocalContext.current
    val hasImage = !imageUrl.isNullOrBlank()
    val sheetTop = if (hasImage) 360.dp else 130.dp

    val onShareClick = {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(Intent.createChooser(sendIntent, null))
    }

    // Buttons row: status bar + 12.dp padding + 44.dp buttons.
    // The sheet stops `gapBelowButtons` under them.
    val buttonSize = 44.dp
    val buttonsVerticalPadding = 12.dp
    val gapBelowButtons = 12.dp
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val clipTop: Dp = statusBarHeight + buttonsVerticalPadding + buttonSize + gapBelowButtons

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(DetailBackground)
    ) {
        // Distance from where the scroll area starts to where the sheet rests
        val spacerHeight = (sheetTop - clipTop).coerceAtLeast(0.dp)
        val minSheetHeight = maxHeight - clipTop - spacerHeight

        // Fixed image
        if (hasImage) {
            AsyncImage(
                model = imageUrl,
                contentDescription = imageDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(sheetTop + 40.dp)
                    .graphicsLayer { alpha = 0.7f }
            )
        }

        // Scroll area: starts below the buttons, the sheet is clipped at its top edge
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = clipTop)
                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .verticalScroll(rememberScrollState())
        ) {
            // Transparent gap so the image shows through until the sheet starts
            Spacer(Modifier.height(spacerHeight))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minSheetHeight)
                    .background(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
                    )
                    .navigationBarsPadding()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                content = content
            )
        }

        // Fixed buttons, drawn on top
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = buttonsVerticalPadding),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            CircleIconButton(
                imageVector = Icons.Default.ChevronLeft,
                contentDescription = stringResource(R.string.cd_go_back),
                onClick = onBack
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CircleIconButton(
                    imageVector = Icons.Default.Share,
                    contentDescription = stringResource(R.string.cd_share),
                    onClick = onShareClick
                )
                LikeCircleButton(
                    liked = liked,
                    onClick = onLikeClick
                )
            }
        }
    }
}