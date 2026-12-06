package com.bunkguru.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.bunkguru.app.core.ui.theme.BunkTextStyles
import com.bunkguru.app.core.ui.theme.BunkTheme

/**
 * Top bar matching `lib/widgets/bunk_app_bar.dart` (Outfit brand header + 1dp subtle bottom divider).
 */
@Composable
fun BunkAppBar(
    modifier: Modifier = Modifier,
    title: String = "Bunk Guru",
    showBackButton: Boolean = false,
    onBackClick: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    centerTitle: Boolean = true,
    showLogo: Boolean = true,
    isLoading: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val colors = BunkTheme.colors
    val view = LocalView.current
    val shouldShowLogo = showLogo && (title == "Bunk Guru" || title == "Bunk Mitra")
    val dividerColor = if (colors.isDark) {
        Color.White.copy(alpha = 0.05f)
    } else {
        Color(0xFF3F51B5).copy(alpha = 0.05f)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
        ) {
            // Leading slot
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = if (leading != null) 16.dp else 4.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                when {
                    leading != null -> leading()
                    showBackButton -> {
                        IconButton(
                            onClick = {
                                view.performBunkHaptic(BunkHapticEffect.TAP)
                                onBackClick?.invoke()
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowBackIosNew,
                                contentDescription = "Back",
                                tint = colors.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            // Title slot (centered or start-aligned)
            val titleAlignment = if (centerTitle) Alignment.Center else Alignment.CenterStart
            val hasLeading = leading != null || showBackButton
            val startOffset = when {
                centerTitle -> 0.dp
                hasLeading -> 56.dp
                else -> 20.dp
            }

            Row(
                modifier = Modifier
                    .align(titleAlignment)
                    .padding(start = startOffset),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                if (shouldShowLogo) {
                    BunkMark(
                        isLoading = isLoading,
                        height = 26.dp,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = title,
                    style = BunkTextStyles.AppBarBrand,
                    color = colors.brandAppBarTitle,
                )
            }

            // Trailing actions slot
            Row(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = actions,
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(dividerColor),
        )
    }
}
