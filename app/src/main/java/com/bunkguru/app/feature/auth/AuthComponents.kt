package com.bunkguru.app.feature.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bunkguru.app.core.ui.components.CustomButton
import com.bunkguru.app.core.ui.theme.BunkPalette
import com.bunkguru.app.core.ui.theme.BunkTheme
import com.bunkguru.app.core.ui.theme.InterFontFamily

private val BrandGradientColors = listOf(Color(0xFF4F46E5), Color(0xFFB4136D))

@Composable
fun AuthBrandTitle(modifier: Modifier = Modifier) {
    val colors = BunkTheme.colors
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Bunk Guru",
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 36.sp,
                fontWeight = FontWeight.Medium,
                brush = Brush.linearGradient(colors = BrandGradientColors),
            ),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Your attendance, simplified",
            style = MaterialTheme.typography.bodyMedium.copy(color = colors.textMuted),
        )
    }
}

@Composable
fun AuthGlassButton(
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val isDark = BunkTheme.colors.isDark
    val containerColor = if (isDark) {
        Color(0xFF1E2433).copy(alpha = 0.85f)
    } else {
        Color.White
    }
    val borderColor = if (isDark) {
        Color.White.copy(alpha = 0.12f)
    } else {
        BunkPalette.OutlineVariantLight.copy(alpha = 0.40f)
    }

    CustomButton(
        onClick = onClick,
        modifier = modifier,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        borderRadius = 14.dp,
        padding = PaddingValues(vertical = 14.dp, horizontal = 16.dp),
        content = content,
    )
}

@Composable
fun AuthPrimaryActionButton(
    label: String,
    isLoading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    disabledColor: Color = Color(0xFF9CA3AF),
) {
    CustomButton(
        onClick = if (enabled && !isLoading) onClick else null,
        modifier = modifier,
        color = if (!enabled && !isLoading) disabledColor else Color(0xFF4F46E5),
        borderRadius = 14.dp,
        padding = PaddingValues(vertical = 14.dp, horizontal = 16.dp),
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.dp,
                modifier = Modifier.size(20.dp),
            )
        } else {
            Text(
                text = label,
                fontFamily = InterFontFamily,
                color = Color.White,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.8.sp,
                fontSize = 13.sp,
            )
        }
    }
}

@Composable
fun AuthErrorBanner(
    message: String,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0xFFEF4444).copy(alpha = 0.06f))
            .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.20f), shape)
            .padding(12.dp),
    ) {
        Text(
            text = message,
            fontFamily = InterFontFamily,
            color = BunkPalette.RedBg,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun AuthSuccessBanner(
    message: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    val isDark = BunkTheme.colors.isDark
    val bgColor = if (isDark) Color(0xFF1E3A24) else Color(0xFFF0FDF4)
    val borderColor = if (isDark) Color(0xFF2E7D32) else Color(0xFFBBF7D0)
    val iconColor = if (isDark) Color(0xFF81C784) else Color(0xFF16A34A)
    val textColor = if (isDark) Color(0xFFC8E6C9) else Color(0xFF15803D)
    val shape = RoundedCornerShape(12.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bgColor)
            .border(1.dp, borderColor, shape)
            .padding(14.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = message,
            fontFamily = InterFontFamily,
            color = textColor,
            fontSize = 13.sp,
            lineHeight = 18.2.sp,
            modifier = Modifier.weight(1f),
        )
    }
}
