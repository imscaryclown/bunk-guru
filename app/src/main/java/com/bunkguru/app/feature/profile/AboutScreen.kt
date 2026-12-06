package com.bunkguru.app.feature.profile

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bunkguru.app.R
import com.bunkguru.app.core.ui.components.BunkAppBar
import com.bunkguru.app.core.ui.components.BunkHapticEffect
import com.bunkguru.app.core.ui.components.performBunkHaptic
import com.bunkguru.app.core.ui.theme.BunkPalette
import com.bunkguru.app.core.ui.theme.BunkTheme
import com.bunkguru.app.core.ui.theme.InterFontFamily
import kotlinx.coroutines.launch

@Composable
fun AboutScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val openLink: (String) -> Unit = { url ->
        val launched = runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.isSuccess
        if (!launched) {
            scope.launch {
                snackbarHostState.showSnackbar(
                    message = "Could not open link",
                    duration = SnackbarDuration.Short,
                )
            }
        }
    }

    val cardBorder = if (isDark) {
        Color.White.copy(alpha = 0.05f)
    } else {
        Color(0xFF3F51B5).copy(alpha = 0.05f)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bgApp),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            BunkAppBar(
                title = "About Bunk Guru",
                showBackButton = true,
                onBackClick = onBack,
                showLogo = false,
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // APP HERO CARD
                val heroShape = RoundedCornerShape(24.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = if (isDark) 8.dp else 6.dp,
                            shape = heroShape,
                            ambientColor = if (isDark) {
                                Color.Black.copy(alpha = 0.30f)
                            } else {
                                Color(0xFF3F51B5).copy(alpha = 0.04f)
                            },
                            spotColor = if (isDark) {
                                Color.Black.copy(alpha = 0.30f)
                            } else {
                                Color(0xFF3F51B5).copy(alpha = 0.04f)
                            },
                        )
                        .clip(heroShape)
                        .background(if (isDark) Color(0xFF242729) else Color.White)
                        .border(1.dp, cardBorder, heroShape)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val logoShape = RoundedCornerShape(20.dp)
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .shadow(
                                elevation = 8.dp,
                                shape = logoShape,
                                ambientColor = Color(0xFF4F46E5).copy(alpha = 0.30f),
                                spotColor = Color(0xFF4F46E5).copy(alpha = 0.30f),
                            )
                            .clip(logoShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFF4F46E5), Color(0xFF9333EA)),
                                ),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.School,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(40.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Bunk Guru",
                        style = TextStyle(
                            fontFamily = InterFontFamily,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Medium,
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF4F46E5), Color(0xFF9333EA)),
                            ),
                        ),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Your attendance, simplified",
                        fontFamily = InterFontFamily,
                        fontSize = 14.sp,
                        color = colors.textMuted,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (isDark) {
                                    Color.White.copy(alpha = 0.06f)
                                } else {
                                    Color(0xFF3F51B5).copy(alpha = 0.06f)
                                },
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = null,
                            tint = BunkPalette.PrimaryLight,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "v1.0.8",
                            fontFamily = InterFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isDark) BunkPalette.PrimaryDark else BunkPalette.PrimaryLight,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // MISSION STATEMENT CARD
                val cardShape = RoundedCornerShape(20.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(cardShape)
                        .background(if (isDark) Color(0xFF242729) else Color.White)
                        .border(1.dp, cardBorder, cardShape)
                        .padding(20.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(BunkPalette.PrimaryLight.copy(alpha = 0.10f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lightbulb,
                            contentDescription = null,
                            tint = BunkPalette.PrimaryLight,
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Why This App Exists",
                            fontFamily = InterFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textMain,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Every student knows the struggle —",
                            fontFamily = InterFontFamily,
                            fontSize = 13.sp,
                            color = if (isDark) Color.White.copy(alpha = 0.70f) else Color.Black.copy(alpha = 0.87f),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "\"Kitne classes bunk kar sakte hain?\"\n\"75% ke neeche toh nahi jaunga na?\"",
                            fontFamily = InterFontFamily,
                            fontSize = 13.sp,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Medium,
                            color = if (isDark) Color(0xFFC3C0FF) else Color(0xFF4F46E5),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "I faced the same problem again and again. Sometimes I'd think I'm safe… and then suddenly — boom 💥 — attendance dropped below 75%. That's when I thought, why not build a gorgeous native tool that does all this instantly?",
                            fontFamily = InterFontFamily,
                            fontSize = 13.sp,
                            lineHeight = 19.5.sp,
                            color = if (isDark) Color.White.copy(alpha = 0.70f) else Color.Black.copy(alpha = 0.87f),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // FEATURES LIST CARD
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(cardShape)
                        .background(if (isDark) Color(0xFF242729) else Color.White)
                        .border(1.dp, cardBorder, cardShape),
                ) {
                    Text(
                        text = "PREMIUM FEATURES",
                        fontFamily = InterFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 8.dp),
                    )
                    AboutFeatureRow(
                        icon = Icons.Filled.Analytics,
                        title = "Smart Attendance Tracking",
                        description = "Real-time percentage calculations with 75% alerts",
                        iconColor = Color(0xFF3B82F6),
                    )
                    HorizontalDivider(color = cardBorder)
                    AboutFeatureRow(
                        icon = Icons.Filled.CalendarMonth,
                        title = "Weekly Schedule Planner",
                        description = "Organize your entire week with slot management",
                        iconColor = Color(0xFF9333EA),
                    )
                    HorizontalDivider(color = cardBorder)
                    AboutFeatureRow(
                        icon = Icons.Filled.CloudSync,
                        title = "Secure Cloud Sync",
                        description = "Sync stats instantly to online Supabase databases",
                        iconColor = Color(0xFF22C55E),
                    )
                    HorizontalDivider(color = cardBorder)
                    AboutFeatureRow(
                        icon = Icons.Filled.Calculate,
                        title = "Bunk Calculator",
                        description = "Plan your bunks with precision and maintain 75%",
                        iconColor = Color(0xFF14B8A6),
                    )
                    HorizontalDivider(color = cardBorder)
                    AboutFeatureRow(
                        icon = Icons.Filled.Share,
                        title = "Import & Share Schedule",
                        description = "Easily import schedules or share yours with friends",
                        iconColor = Color(0xFFEC4899),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "THE BUNK GURU TEAM",
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.sp,
                    color = Color.Gray,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(12.dp))

                DevTeamCard(
                    avatarRes = R.drawable.dev_alfaaz,
                    name = "Md Alfaaz",
                    role = "Lead Developer",
                    details = "Galgotias University · 2nd Year",
                    description = "Hey! 👋 Just a developer trying to solve the age-old student dilemma: \"Can I skip this lecture?\" Bunk Guru is my solution to help you stay on track without losing your freedom.",
                    isDark = isDark,
                    cardBorder = cardBorder,
                    instagram = "https://instagram.com/mdalfaaz",
                    github = "https://github.com/imscaryclown",
                    linkedin = "https://www.linkedin.com/in/md-alfaaz-4b13b314b",
                    onOpenUrl = openLink,
                )

                Spacer(modifier = Modifier.height(16.dp))

                DevTeamCard(
                    avatarRes = R.drawable.dev_utkarsh,
                    name = "Utkarsh Singh",
                    role = "Collaborator & Designer",
                    details = "Galgotias University · 2nd Year",
                    description = "Co-developer and problem solver. Working alongside Alfaaz to make attendance management stress-free for students everywhere.",
                    isDark = isDark,
                    cardBorder = cardBorder,
                    instagram = "https://instagram.com/utkarshsingh.47",
                    linkedin = "https://www.linkedin.com/in/utkarsh-singh-2b0279387",
                    onOpenUrl = openLink,
                )

                Spacer(modifier = Modifier.height(16.dp))

                DevTeamCard(
                    avatarRes = R.drawable.dev_amit,
                    name = "Amit Yadav",
                    role = "Quality Assurance / Tester",
                    details = "Galgotias University · 1st Year",
                    description = "Dedicated tester ensuring every feature works perfectly. Amit helps identify and squash bugs before they reach you.",
                    isDark = isDark,
                    cardBorder = cardBorder,
                    onOpenUrl = openLink,
                )

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = "Bunk Guru v1.0.8",
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    color = if (isDark) Color.White.copy(alpha = 0.30f) else Color.Black.copy(alpha = 0.38f),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Made with ",
                        fontFamily = InterFontFamily,
                        fontSize = 11.sp,
                        color = Color.Gray,
                    )
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = null,
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(12.dp),
                    )
                    Text(
                        text = " for students everywhere",
                        fontFamily = InterFontFamily,
                        fontSize = 11.sp,
                        color = Color.Gray,
                    )
                }
                Spacer(modifier = Modifier.height(48.dp))
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(16.dp),
        )
    }
}

@Composable
private fun AboutFeatureRow(
    icon: ImageVector,
    title: String,
    description: String,
    iconColor: Color,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(iconColor.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = InterFontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = BunkTheme.colors.textMain,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                fontFamily = InterFontFamily,
                fontSize = 11.sp,
                color = Color.Gray,
            )
        }
    }
}

@Composable
private fun DevTeamCard(
    @DrawableRes avatarRes: Int,
    name: String,
    role: String,
    details: String,
    description: String,
    isDark: Boolean,
    cardBorder: Color,
    instagram: String? = null,
    github: String? = null,
    linkedin: String? = null,
    onOpenUrl: (String) -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (isDark) Color(0xFF242729) else Color.White)
            .border(1.dp, cardBorder, shape)
            .padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = avatarRes),
                contentDescription = "$name photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(16.dp)),
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    fontFamily = InterFontFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = BunkTheme.colors.textMain,
                )
                Text(
                    text = details,
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    color = Color.Gray,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(BunkPalette.PrimaryLight.copy(alpha = 0.10f))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = role,
                        fontFamily = InterFontFamily,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium,
                        color = BunkPalette.PrimaryLight,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = description,
            fontFamily = InterFontFamily,
            fontSize = 13.sp,
            lineHeight = 18.2.sp,
            color = if (isDark) Color.White.copy(alpha = 0.70f) else Color.Black.copy(alpha = 0.87f),
        )
        if (instagram != null || github != null || linkedin != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (instagram != null) {
                    SocialPillButton(
                        icon = Icons.Filled.CameraAlt,
                        label = "Instagram",
                        color = Color(0xFFEC4899),
                        onClick = { onOpenUrl(instagram) },
                    )
                }
                if (github != null) {
                    SocialPillButton(
                        icon = Icons.Filled.Code,
                        label = "GitHub",
                        color = if (isDark) Color.White else Color.Black,
                        onClick = { onOpenUrl(github) },
                    )
                }
                if (linkedin != null) {
                    SocialPillButton(
                        icon = Icons.Filled.Link,
                        label = "LinkedIn",
                        color = Color(0xFF3B82F6),
                        onClick = { onOpenUrl(linkedin) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SocialPillButton(
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit,
) {
    val view = LocalView.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(30.dp))
            .background(color.copy(alpha = 0.10f))
            .clickable {
                view.performBunkHaptic(BunkHapticEffect.TAP)
                onClick()
            }
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(14.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            fontFamily = InterFontFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = color,
        )
    }
}
