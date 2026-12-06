package com.bunkguru.app.feature.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bunkguru.app.core.ui.components.BunkHapticEffect
import com.bunkguru.app.core.ui.components.CustomTextField
import com.bunkguru.app.core.ui.components.GoogleLogo
import com.bunkguru.app.core.ui.components.performBunkHaptic
import com.bunkguru.app.core.ui.theme.BunkPalette
import com.bunkguru.app.core.ui.theme.BunkTheme
import com.bunkguru.app.core.ui.theme.InterFontFamily
import com.bunkguru.app.core.ui.theme.LocalLaunchReady
import com.bunkguru.app.core.ui.theme.rememberReducedMotion

private val HeroEaseOutBack = CubicBezierEasing(0.175f, 0.885f, 0.32f, 1.275f)
private val SwitchEaseOutCubic = CubicBezierEasing(0.215f, 0.61f, 0.355f, 1.0f)

@Composable
fun LoginScreen(
    uiState: LoginUiState,
    onSwitchView: (LoginViewMode) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmitEmailLogin: () -> Unit,
    onGoogleSignIn: () -> Unit,
    onNavigateToSignup: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val launchReady = LocalLaunchReady.current
    val reducedMotion = rememberReducedMotion()
    val badgeScale = remember { Animatable(if (reducedMotion) 1f else 0.88f) }
    val badgeAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }

    LaunchedEffect(launchReady, reducedMotion) {
        if (!launchReady) return@LaunchedEffect
        if (reducedMotion) {
            badgeAlpha.snapTo(1f)
            badgeScale.snapTo(1f)
            return@LaunchedEffect
        }
        badgeAlpha.animateTo(1f, tween(400))
    }
    LaunchedEffect(launchReady, reducedMotion) {
        if (!launchReady || reducedMotion) return@LaunchedEffect
        badgeScale.animateTo(1f, tween(400, easing = HeroEaseOutBack))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bgApp)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 400.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // 1. Hero Brand Badge with multi-layer ambient glow
                val badgeShape = RoundedCornerShape(24.dp)
                val badgeBg = if (isDark) {
                    Color(0xFF1E2433).copy(alpha = 0.85f)
                } else {
                    Color.White
                }
                val badgeBorder = if (isDark) {
                    Color.White.copy(alpha = 0.15f)
                } else {
                    Color(0xFF4F46E5).copy(alpha = 0.15f)
                }

                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .graphicsLayer {
                            scaleX = badgeScale.value
                            scaleY = badgeScale.value
                            alpha = badgeAlpha.value
                        }
                        .shadow(
                            elevation = 24.dp,
                            shape = badgeShape,
                            ambientColor = Color(0xFF4F46E5).copy(alpha = if (isDark) 0.35f else 0.20f),
                            spotColor = Color(0xFFB4136D).copy(alpha = if (isDark) 0.25f else 0.15f),
                        )
                        .clip(badgeShape)
                        .background(badgeBg)
                        .border(width = 1.2.dp, color = badgeBorder, shape = badgeShape),
                    contentAlignment = Alignment.Center,
                ) {
                    val gradientBrush = Brush.linearGradient(
                        colors = listOf(Color(0xFF4F46E5), Color(0xFFB4136D)),
                    )
                    Icon(
                        imageVector = Icons.Rounded.School,
                        contentDescription = "Bunk Guru Logo",
                        modifier = Modifier
                            .size(48.dp)
                            .graphicsLayer(alpha = 0.99f)
                            .drawWithCache {
                                onDrawWithContent {
                                    drawContent()
                                    drawRect(gradientBrush, blendMode = BlendMode.SrcIn)
                                }
                            },
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 2. Headings
                AuthBrandTitle()

                Spacer(modifier = Modifier.height(32.dp))

                // 3. Auth Form View Toggle
                AnimatedContent(
                    targetState = uiState.viewMode,
                    transitionSpec = {
                        (fadeIn(tween(300, easing = SwitchEaseOutCubic)) +
                            slideInVertically(tween(300, easing = SwitchEaseOutCubic)) { it / 20 })
                            .togetherWith(fadeOut(tween(200)))
                    },
                    label = "loginViewSwitch",
                ) { mode ->
                    when (mode) {
                        LoginViewMode.MAIN -> MainAuthButtons(
                            isLoading = uiState.isLoading,
                            errorMessage = uiState.errorMessage,
                            onGoogleSignIn = onGoogleSignIn,
                            onContinueWithEmail = { onSwitchView(LoginViewMode.EMAIL) },
                            onNavigateToSignup = onNavigateToSignup,
                        )

                        LoginViewMode.EMAIL -> EmailLoginForm(
                            uiState = uiState,
                            onEmailChange = onEmailChange,
                            onPasswordChange = onPasswordChange,
                            onSubmit = onSubmitEmailLogin,
                            onBackToMain = { onSwitchView(LoginViewMode.MAIN) },
                            onForgotPassword = onNavigateToForgotPassword,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MainAuthButtons(
    isLoading: Boolean,
    errorMessage: String?,
    onGoogleSignIn: () -> Unit,
    onContinueWithEmail: () -> Unit,
    onNavigateToSignup: () -> Unit,
) {
    val colors = BunkTheme.colors
    val isDark = colors.isDark
    val view = LocalView.current
    val buttonTextColor = if (isDark) Color.White else Color(0xFF1F2937)
    val dividerColor = if (isDark) {
        Color.White.copy(alpha = 0.12f)
    } else {
        Color.Black.copy(alpha = 0.12f)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AuthGlassButton(onClick = if (isLoading) null else onGoogleSignIn) {
            GoogleLogo(size = 20.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Continue with Google",
                fontFamily = InterFontFamily,
                color = buttonTextColor,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.2.sp,
                fontSize = 14.sp,
            )
        }

        if (!errorMessage.isNullOrEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            AuthErrorBanner(message = errorMessage)
        }

        Spacer(modifier = Modifier.height(18.dp))

        // OR Divider
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                thickness = 1.dp,
                color = dividerColor,
            )
            Text(
                text = "OR",
                fontFamily = InterFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Normal,
                letterSpacing = 1.2.sp,
                color = colors.textMuted,
                modifier = Modifier.padding(horizontal = 14.dp),
            )
            HorizontalDivider(
                modifier = Modifier.weight(1f),
                thickness = 1.dp,
                color = dividerColor,
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        AuthGlassButton(onClick = onContinueWithEmail) {
            Icon(
                imageVector = Icons.Outlined.MailOutline,
                contentDescription = null,
                tint = buttonTextColor,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Continue with Email",
                fontFamily = InterFontFamily,
                color = buttonTextColor,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.2.sp,
                fontSize = 14.sp,
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Don't have an account?",
                fontFamily = InterFontFamily,
                color = colors.textMuted,
                fontSize = 14.sp,
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Sign up",
                fontFamily = InterFontFamily,
                color = BunkPalette.PrimaryLight,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier.clickable {
                    view.performBunkHaptic(BunkHapticEffect.TAP)
                    onNavigateToSignup()
                },
            )
        }
    }
}

@Composable
private fun EmailLoginForm(
    uiState: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onBackToMain: () -> Unit,
    onForgotPassword: () -> Unit,
) {
    val colors = BunkTheme.colors
    val keyboard = LocalSoftwareKeyboardController.current
    val view = LocalView.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start,
    ) {
        CustomTextField(
            value = uiState.email,
            onValueChange = onEmailChange,
            hintText = "Email address",
            errorText = uiState.emailError,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
            ),
            prefixIcon = {
                Icon(
                    imageVector = Icons.Filled.Email,
                    contentDescription = null,
                    tint = colors.outline,
                    modifier = Modifier.size(20.dp),
                )
            },
        )

        Spacer(modifier = Modifier.height(12.dp))

        CustomTextField(
            value = uiState.password,
            onValueChange = onPasswordChange,
            hintText = "Password",
            isPassword = true,
            errorText = uiState.passwordError,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    keyboard?.hide()
                    onSubmit()
                },
            ),
            prefixIcon = {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = colors.outline,
                    modifier = Modifier.size(20.dp),
                )
            },
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (!uiState.errorMessage.isNullOrEmpty()) {
            AuthErrorBanner(message = uiState.errorMessage)
            Spacer(modifier = Modifier.height(16.dp))
        }

        AuthPrimaryActionButton(
            label = "LOG IN",
            isLoading = uiState.isLoading,
            enabled = true,
            onClick = {
                keyboard?.hide()
                onSubmit()
            },
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "← Back",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = colors.textMuted,
                    fontWeight = FontWeight.Medium,
                ),
                modifier = Modifier.clickable {
                    view.performBunkHaptic(BunkHapticEffect.TAP)
                    onBackToMain()
                },
            )
            Text(
                text = "Forgot password?",
                fontFamily = InterFontFamily,
                color = BunkPalette.PrimaryLight,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                modifier = Modifier.clickable {
                    view.performBunkHaptic(BunkHapticEffect.TAP)
                    onForgotPassword()
                },
            )
        }
    }
}
