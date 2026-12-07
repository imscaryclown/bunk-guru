package com.bunkguru.app.feature.profile

import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bunkguru.app.BuildConfig
import com.bunkguru.app.R
import com.bunkguru.app.core.ui.components.BunkAppBar
import com.bunkguru.app.core.ui.components.BunkHapticEffect
import com.bunkguru.app.core.ui.components.BunkMark
import com.bunkguru.app.core.ui.components.performBunkHaptic
import com.bunkguru.app.core.ui.theme.BunkGuruTheme
import com.bunkguru.app.core.ui.theme.BunkPalette
import com.bunkguru.app.core.ui.theme.BunkTheme
import com.bunkguru.app.core.ui.theme.InterFontFamily
import com.bunkguru.app.core.ui.theme.OutfitFontFamily
import kotlinx.coroutines.launch

private const val REPO_URL = "https://github.com/imscaryclown/bunk-guru"

private data class AboutFeatureSpec(
    val icon: ImageVector,
    val title: String,
    val description: String,
    val accent: Color,
)

@Composable
fun AboutScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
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

    AboutScreenContent(
        onBack = onBack,
        onOpenUrl = openLink,
        snackbarHostState = snackbarHostState,
        modifier = modifier,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AboutScreenContent(
    onBack: () -> Unit,
    onOpenUrl: (String) -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val view = LocalView.current
    val cardBorder = if (isDark) {
        Color.White.copy(alpha = 0.06f)
    } else {
        BunkPalette.OutlineVariantLight.copy(alpha = 0.30f)
    }

    val features = remember {
        listOf(
            AboutFeatureSpec(
                icon = Icons.Rounded.Analytics,
                title = "75% Smart Math",
                description = "Live attendance ring & exact safe-bunk counts.",
                accent = Color(0xFF4F46E5),
            ),
            AboutFeatureSpec(
                icon = Icons.Rounded.Calculate,
                title = "Bunk Simulator",
                description = "Preview what-if skips before missing a lecture.",
                accent = Color(0xFF0D9488),
            ),
            AboutFeatureSpec(
                icon = Icons.Rounded.AutoAwesome,
                title = "Gemini AI OCR",
                description = "Scan timetables & ERP screenshots in seconds.",
                accent = Color(0xFF9333EA),
            ),
            AboutFeatureSpec(
                icon = Icons.Rounded.Share,
                title = "Batch Sharing",
                description = "Sync semester timetables with a 6-digit code.",
                accent = Color(0xFFDB2777),
            ),
            AboutFeatureSpec(
                icon = Icons.Rounded.CalendarMonth,
                title = "Calendar Heatmap",
                description = "Monthly streaks & retroactive check-in edits.",
                accent = Color(0xFFD97706),
            ),
            AboutFeatureSpec(
                icon = Icons.Rounded.CloudSync,
                title = "Offline-First Sync",
                description = "Local Room database backed up to Supabase.",
                accent = Color(0xFF16A34A),
            ),
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bgApp),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            BunkAppBar(
                title = "About",
                showBackButton = true,
                onBackClick = onBack,
                showLogo = false,
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 18.dp)
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // SIGNATURE BRAND HERO CARD
                BrandHeroShowcaseCard(
                    cardBorder = cardBorder,
                    onOpenRepo = { onOpenUrl(REPO_URL) },
                )

                Spacer(modifier = Modifier.height(20.dp))

                // ORIGIN STORY CARD
                OriginStoryCard(cardBorder = cardBorder)

                Spacer(modifier = Modifier.height(24.dp))

                // CAPABILITIES BENTO GRID
                AboutSectionLabel(text = "WHAT'S INSIDE")
                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    features.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            pair.forEach { feature ->
                                FeatureBentoTile(
                                    feature = feature,
                                    cardBorder = cardBorder,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                // CREATORS SHOWCASE
                AboutSectionLabel(text = "MEET THE TEAM")
                Spacer(modifier = Modifier.height(10.dp))

                DevTeamCard(
                    avatarRes = R.drawable.dev_alfaaz,
                    name = "Md Alfaaz",
                    role = "Lead Developer",
                    roleColor = BunkPalette.PrimaryContainer,
                    details = "Galgotias University · 2nd Year",
                    description = "Trying to solve the age-old student dilemma: \"Can I skip this lecture?\" Bunk Guru helps you stay above 75% without losing your freedom.",
                    cardBorder = cardBorder,
                    instagram = "https://instagram.com/mdalfaaz",
                    github = "https://github.com/imscaryclown",
                    linkedin = "https://www.linkedin.com/in/md-alfaaz-4b13b314b",
                    onOpenUrl = onOpenUrl,
                )

                Spacer(modifier = Modifier.height(14.dp))

                DevTeamCard(
                    avatarRes = R.drawable.dev_utkarsh,
                    name = "Utkarsh Singh",
                    role = "Collaborator & Designer",
                    roleColor = Color(0xFF9333EA),
                    details = "Galgotias University · 2nd Year",
                    description = "Co-developer and problem solver. Working alongside Alfaaz to make attendance management stress-free and intuitive for students everywhere.",
                    cardBorder = cardBorder,
                    instagram = "https://instagram.com/utkarshsingh.47",
                    linkedin = "https://www.linkedin.com/in/utkarsh-singh-2b0279387",
                    onOpenUrl = onOpenUrl,
                )

                Spacer(modifier = Modifier.height(14.dp))

                DevTeamCard(
                    avatarRes = R.drawable.dev_amit,
                    name = "Amit Yadav",
                    role = "Quality Assurance",
                    roleColor = Color(0xFF0D9488),
                    details = "Galgotias University · 1st Year",
                    description = "Dedicated tester ensuring every edge case and workflow holds up under real semester pressure before reaching students.",
                    cardBorder = cardBorder,
                    onOpenUrl = onOpenUrl,
                )

                Spacer(modifier = Modifier.height(26.dp))

                // REPOSITORY FOOTER ACTION
                val repoShape = RoundedCornerShape(16.dp)
                Row(
                    modifier = Modifier
                        .clip(repoShape)
                        .background(colors.bgSurface)
                        .border(1.dp, cardBorder, repoShape)
                        .clickable {
                            view.performBunkHaptic(BunkHapticEffect.TAP)
                            onOpenUrl(REPO_URL)
                        }
                        .padding(horizontal = 16.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Code,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "View Source on GitHub",
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.textMain,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = colors.outline,
                        modifier = Modifier.size(14.dp),
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "Bunk Guru v${BuildConfig.VERSION_NAME}",
                    fontFamily = InterFontFamily,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.outline,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Made with ",
                        fontFamily = InterFontFamily,
                        fontSize = 11.5.sp,
                        color = colors.textMuted,
                    )
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = null,
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = " for students everywhere",
                        fontFamily = InterFontFamily,
                        fontSize = 11.5.sp,
                        color = colors.textMuted,
                    )
                }
                Spacer(modifier = Modifier.height(36.dp))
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
private fun AboutSectionLabel(text: String) {
    val colors = BunkTheme.colors
    Text(
        text = text,
        fontFamily = InterFontFamily,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.9.sp,
        color = colors.outline,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BrandHeroShowcaseCard(
    cardBorder: Color,
    onOpenRepo: () -> Unit,
) {
    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val view = LocalView.current
    val heroShape = RoundedCornerShape(24.dp)
    val wordmarkGradient = if (isDark) {
        listOf(Color(0xFF818CF8), Color(0xFFC084FC))
    } else {
        listOf(Color(0xFF4F46E5), Color(0xFF9333EA))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (isDark) 8.dp else 6.dp,
                shape = heroShape,
                ambientColor = BunkPalette.PrimaryLight.copy(alpha = if (isDark) 0.14f else 0.06f),
                spotColor = BunkPalette.PrimaryLight.copy(alpha = if (isDark) 0.14f else 0.06f),
            )
            .clip(heroShape)
            .background(colors.bgSurface)
            .border(1.dp, cardBorder, heroShape),
    ) {
        // Ambient radial glows
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 32.dp, y = (-32).dp)
                .size(160.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            BunkPalette.PrimaryContainer.copy(alpha = if (isDark) 0.20f else 0.10f),
                            Color.Transparent,
                        ),
                    ),
                    shape = CircleShape,
                ),
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-32).dp, y = 32.dp)
                .size(140.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            BunkPalette.BrandPurple.copy(alpha = if (isDark) 0.16f else 0.08f),
                            Color.Transparent,
                        ),
                    ),
                    shape = CircleShape,
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val emblemShape = RoundedCornerShape(22.dp)
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .shadow(
                        elevation = 12.dp,
                        shape = emblemShape,
                        ambientColor = Color(0xFF4F46E5).copy(alpha = if (isDark) 0.35f else 0.18f),
                        spotColor = Color(0xFF9333EA).copy(alpha = if (isDark) 0.25f else 0.12f),
                    )
                    .clip(emblemShape)
                    .background(if (isDark) Color(0xFF1E2230) else Color.White)
                    .border(
                        width = 1.2.dp,
                        color = colors.primary.copy(alpha = if (isDark) 0.25f else 0.16f),
                        shape = emblemShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                BunkMark(isLoading = false, height = 44.dp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Bunk Guru",
                style = TextStyle(
                    fontFamily = OutfitFontFamily,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = (-0.6).sp,
                    brush = Brush.linearGradient(colors = wordmarkGradient),
                ),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Your smart attendance assistant & bunk calculator",
                fontFamily = InterFontFamily,
                fontSize = 13.5.sp,
                color = colors.textMuted,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(16.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(colors.primary.copy(alpha = if (isDark) 0.16f else 0.10f))
                        .padding(horizontal = 11.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "v${BuildConfig.VERSION_NAME}",
                        fontFamily = InterFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.primary,
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(colors.bgSurfaceLow)
                        .border(1.dp, colors.borderSubtle, RoundedCornerShape(20.dp))
                        .padding(horizontal = 11.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = "Kotlin & Compose",
                        fontFamily = InterFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.textMuted,
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(colors.bgSurfaceLow)
                        .border(1.dp, colors.borderSubtle, RoundedCornerShape(20.dp))
                        .clickable {
                            view.performBunkHaptic(BunkHapticEffect.TAP)
                            onOpenRepo()
                        }
                        .padding(horizontal = 11.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Code,
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Open Source",
                        fontFamily = InterFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.textMuted,
                    )
                }
            }
        }
    }
}

@Composable
private fun OriginStoryCard(cardBorder: Color) {
    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val cardShape = RoundedCornerShape(22.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(colors.bgSurface)
            .border(1.dp, cardBorder, cardShape)
            .padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(colors.primary.copy(alpha = if (isDark) 0.16f else 0.10f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lightbulb,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Why Bunk Guru Exists",
                fontFamily = OutfitFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = colors.textMain,
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Editorial pull-quote block
        val quoteShape = RoundedCornerShape(14.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(quoteShape)
                .background(colors.primary.copy(alpha = if (isDark) 0.10f else 0.06f))
                .height(IntrinsicSize.Min),
        ) {
            Box(
                modifier = Modifier
                    .width(3.5.dp)
                    .fillMaxHeight()
                    .background(colors.primary),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                Text(
                    text = "\"Kitne classes bunk kar sakte hain?\"\n\"75% ke neeche toh nahi jaunga na?\"",
                    fontFamily = InterFontFamily,
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Medium,
                    color = colors.primary,
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Every student knows that daily calculation panic. One wrong estimate and you're suddenly scrambling before exams. We built Bunk Guru so you get instant, exact threshold math, timetable automation, and peace of mind in one native app.",
            fontFamily = InterFontFamily,
            fontSize = 13.5.sp,
            lineHeight = 20.sp,
            color = colors.textMuted,
        )
    }
}

@Composable
private fun FeatureBentoTile(
    feature: AboutFeatureSpec,
    cardBorder: Color,
    modifier: Modifier = Modifier,
) {
    val colors = BunkTheme.colors
    val shape = RoundedCornerShape(18.dp)

    Column(
        modifier = modifier
            .clip(shape)
            .background(colors.bgSurface)
            .border(1.dp, cardBorder, shape)
            .padding(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(feature.accent.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = feature.icon,
                contentDescription = null,
                tint = feature.accent,
                modifier = Modifier.size(19.dp),
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = feature.title,
            fontFamily = InterFontFamily,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.textMain,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = feature.description,
            fontFamily = InterFontFamily,
            fontSize = 11.5.sp,
            lineHeight = 16.sp,
            color = colors.textMuted,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DevTeamCard(
    @DrawableRes avatarRes: Int,
    name: String,
    role: String,
    roleColor: Color,
    details: String,
    description: String,
    cardBorder: Color,
    instagram: String? = null,
    github: String? = null,
    linkedin: String? = null,
    onOpenUrl: (String) -> Unit,
) {
    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val shape = RoundedCornerShape(20.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.bgSurface)
            .border(1.dp, cardBorder, shape)
            .padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.5.dp, roleColor.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                    .padding(2.dp),
            ) {
                Image(
                    painter = painterResource(id = avatarRes),
                    contentDescription = "$name photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(16.dp)),
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    fontFamily = OutfitFontFamily,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.textMain,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.School,
                        contentDescription = null,
                        tint = colors.outline,
                        modifier = Modifier.size(12.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = details,
                        fontFamily = InterFontFamily,
                        fontSize = 11.5.sp,
                        color = colors.textMuted,
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(roleColor.copy(alpha = if (isDark) 0.18f else 0.10f))
                        .padding(horizontal = 9.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = role,
                        fontFamily = InterFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDark && roleColor == BunkPalette.PrimaryContainer) {
                            BunkPalette.PrimaryDark
                        } else {
                            roleColor
                        },
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = description,
            fontFamily = InterFontFamily,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = colors.textMuted,
        )
        if (instagram != null || github != null || linkedin != null) {
            Spacer(modifier = Modifier.height(14.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (github != null) {
                    SocialPillButton(
                        icon = Icons.Rounded.Code,
                        label = "GitHub",
                        color = colors.textMain,
                        onClick = { onOpenUrl(github) },
                    )
                }
                if (linkedin != null) {
                    SocialPillButton(
                        icon = Icons.Rounded.Link,
                        label = "LinkedIn",
                        color = Color(0xFF3B82F6),
                        onClick = { onOpenUrl(linkedin) },
                    )
                }
                if (instagram != null) {
                    SocialPillButton(
                        icon = Icons.Rounded.CameraAlt,
                        label = "Instagram",
                        color = Color(0xFFEC4899),
                        onClick = { onOpenUrl(instagram) },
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
    val pillShape = RoundedCornerShape(30.dp)
    Row(
        modifier = Modifier
            .clip(pillShape)
            .background(color.copy(alpha = 0.10f))
            .border(1.dp, color.copy(alpha = 0.22f), pillShape)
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
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            fontFamily = InterFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = color,
        )
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun AboutLightPreview() {
    BunkGuruTheme(darkTheme = false) {
        AboutScreenContent(
            onBack = {},
            onOpenUrl = {},
            snackbarHostState = remember { SnackbarHostState() },
        )
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AboutDarkPreview() {
    BunkGuruTheme(darkTheme = true) {
        AboutScreenContent(
            onBack = {},
            onOpenUrl = {},
            snackbarHostState = remember { SnackbarHostState() },
        )
    }
}
