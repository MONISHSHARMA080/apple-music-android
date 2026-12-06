package com.applemusic.android.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.applemusic.android.core.model.Artwork

/**
 * Renders real Apple Music artwork via Coil 3 AsyncImage when a URL is available,
 * gracefully falling back to a deterministic vibrant gradient + icon when offline or in mock mode.
 */
@Composable
fun ArtworkImage(
    seedId: String,
    artwork: Artwork?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    sizePx: Int = 600,
    fallbackIcon: ImageVector = Icons.Rounded.MusicNote,
    fallbackIconSize: Dp = 36.dp,
) {
    Box(
        modifier = modifier.background(artworkBrushFor(seedId)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = fallbackIcon,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.82f),
            modifier = Modifier.size(fallbackIconSize),
        )
        val url = artwork?.resolvedUrl(sizePx)
        if (!url.isNullOrBlank()) {
            AsyncImage(
                model = url,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
