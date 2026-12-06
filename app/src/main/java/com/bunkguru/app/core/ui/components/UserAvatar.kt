package com.bunkguru.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.bunkguru.app.core.ui.theme.BunkPalette
import com.bunkguru.app.core.ui.theme.InterFontFamily
import com.bunkguru.app.core.ui.theme.rememberReducedMotion

/**
 * Circular user avatar matching `lib/widgets/user_avatar.dart`.
 * Renders network avatar via Coil 3 with initial fallback.
 */
@Composable
fun UserAvatar(
    displayName: String?,
    avatarUrl: String?,
    modifier: Modifier = Modifier,
    radius: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
) {
    val initial = displayName
        ?.trim()
        ?.firstOrNull()
        ?.uppercaseChar()
        ?.toString()
        ?: "S"
    val hasUrl = !avatarUrl.isNullOrBlank() && avatarUrl.startsWith("http")
    val diameter = radius * 2
    val context = LocalContext.current
    val diameterPx = with(LocalDensity.current) { diameter.roundToPx() }.coerceAtLeast(1)
    val reducedMotion = rememberReducedMotion()
    val imageRequest = remember(avatarUrl, diameterPx, reducedMotion, context) {
        if (!hasUrl) {
            null
        } else {
            ImageRequest.Builder(context)
                .data(avatarUrl)
                .size(diameterPx, diameterPx)
                .crossfade(if (reducedMotion) 0 else 180)
                .build()
        }
    }

    Box(
        modifier = modifier
            .size(diameter)
            .clip(CircleShape)
            .background(
                if (hasUrl) {
                    BunkPalette.PrimaryContainer.copy(alpha = 0.2f)
                } else {
                    BunkPalette.PrimaryContainer
                },
            )
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initial,
            color = Color.White,
            fontFamily = InterFontFamily,
            fontSize = (radius.value * 0.8f).sp,
            fontWeight = FontWeight.Medium,
        )

        if (imageRequest != null) {
            AsyncImage(
                model = imageRequest,
                contentDescription = "$initial avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
