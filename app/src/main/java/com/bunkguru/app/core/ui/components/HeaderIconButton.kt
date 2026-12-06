package com.bunkguru.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bunkguru.app.core.ui.theme.BunkTheme

/**
 * Rounded-square header action icon button matching `lib/widgets/header_icon_button.dart`.
 */
@Composable
fun HeaderIconButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp,
) {
    val colors = BunkTheme.colors
    val view = LocalView.current
    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(colors.headerBtnBg)
            .border(width = 1.dp, color = colors.headerBtnBorder, shape = shape)
            .clickable {
                view.performBunkHaptic(BunkHapticEffect.TAP)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = colors.headerBtnIcon,
            modifier = Modifier.size(iconSize),
        )
    }
}
