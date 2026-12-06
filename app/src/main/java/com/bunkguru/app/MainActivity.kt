package com.bunkguru.app

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.splashscreen.SplashScreenViewProvider
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bunkguru.app.core.ui.launch.BunkGuruLaunchIris
import com.bunkguru.app.core.ui.theme.BunkGuruTheme
import com.bunkguru.app.core.ui.theme.BunkMotion
import com.bunkguru.app.core.ui.theme.LocalLaunchReady
import com.bunkguru.app.core.ui.theme.LocalReducedMotion
import com.bunkguru.app.feature.auth.AuthGateState
import com.bunkguru.app.feature.auth.AuthViewModel
import com.bunkguru.app.navigation.BunkGuruNavHost
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels()
    private val launchRevealed = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        val compatSplash = if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            installSplashScreen()
        } else {
            null
        }
        super.onCreate(savedInstanceState)

        val reducedMotion = BunkMotion.isReducedMotionEnabled(this)
        val animateSplash = savedInstanceState == null && !reducedMotion
        val holdForSplashAnimation = animateSplash && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        val createdAt = SystemClock.uptimeMillis()

        // If restored or reduced motion, let Home entrance animations run immediately.
        launchRevealed.value = !animateSplash

        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            configurePlatformSplash(holdForSplashAnimation = holdForSplashAnimation, createdAt = createdAt)
        } else if (compatSplash != null) {
            configureCompatSplash(compatSplash)
        }

        intent?.let(authViewModel::handleDeepLink)

        setContent {
            val systemDark = isSystemInDarkTheme()
            val darkPreference by authViewModel.darkModePreference.collectAsStateWithLifecycle()
            val isDark = darkPreference ?: systemDark
            val gateState by authViewModel.authGateState.collectAsStateWithLifecycle()
            val isLaunchReady by launchRevealed

            // Failsafe so launchReady cannot remain false if an OEM suppresses exit callbacks.
            LaunchedEffect(gateState) {
                if (!launchRevealed.value && gateState != AuthGateState.Initializing) {
                    delay(BunkMotion.SplashHoldMs + 600L)
                    launchRevealed.value = true
                }
            }

            DisposableEffect(isDark, systemDark, isLaunchReady) {
                val effectiveDark = if (isLaunchReady) isDark else systemDark
                val bgColor = if (isLaunchReady) {
                    if (isDark) 0xFF191C1E.toInt() else 0xFFF7F9FB.toInt()
                } else {
                    ContextCompat.getColor(this@MainActivity, R.color.splash_background)
                }
                window.setBackgroundDrawable(ColorDrawable(bgColor))
                applyEdgeToEdge(effectiveDark)
                // Re-apply on the next UI frame in case SplashScreenView detach overwrote bar appearance.
                window.decorView.post {
                    if (!isDestroyed) {
                        applyEdgeToEdge(if (launchRevealed.value) isDark else systemDark)
                    }
                }
                onDispose {}
            }

            CompositionLocalProvider(
                LocalReducedMotion provides reducedMotion,
                LocalLaunchReady provides isLaunchReady,
            ) {
                BunkGuruTheme(darkTheme = isDark) {
                    BunkGuruNavHost(authViewModel = authViewModel)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        authViewModel.handleDeepLink(intent)
    }

    private fun applyEdgeToEdge(isDark: Boolean) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT,
            ) { isDark },
            navigationBarStyle = SystemBarStyle.auto(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT,
            ) { isDark },
        )
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !isDark
            isAppearanceLightNavigationBars = !isDark
        }
    }

    @RequiresApi(Build.VERSION_CODES.S)
    private fun configurePlatformSplash(holdForSplashAnimation: Boolean, createdAt: Long) {
        splashScreen.setOnExitAnimationListener { splashView ->
            runSplashExit(
                splashView = splashView,
                iconView = runCatching { splashView.iconView }.getOrNull(),
                removeSplash = { splashView.remove() },
            )
        }

        val content = findViewById<View>(android.R.id.content)
        content.viewTreeObserver.addOnPreDrawListener(
            object : ViewTreeObserver.OnPreDrawListener {
                override fun onPreDraw(): Boolean {
                    val waitingAuth = authViewModel.authGateState.value == AuthGateState.Initializing
                    val waitingAnim = holdForSplashAnimation &&
                        SystemClock.uptimeMillis() - createdAt < BunkMotion.SplashHoldMs
                    if (waitingAuth || waitingAnim) return false
                    content.viewTreeObserver.removeOnPreDrawListener(this)
                    return true
                }
            },
        )
    }

    private fun configureCompatSplash(compatSplash: androidx.core.splashscreen.SplashScreen) {
        compatSplash.setKeepOnScreenCondition {
            authViewModel.authGateState.value == AuthGateState.Initializing
        }
        compatSplash.setOnExitAnimationListener { provider: SplashScreenViewProvider ->
            runSplashExit(
                splashView = provider.view,
                iconView = runCatching { provider.iconView }.getOrNull(),
                removeSplash = { provider.remove() },
            )
        }
    }

    private fun runSplashExit(splashView: View, iconView: View?, removeSplash: () -> Unit) {
        val decor = window.decorView as? ViewGroup
        if (decor == null || BunkMotion.isReducedMotionEnabled(this)) {
            launchRevealed.value = true
            splashView.animate()
                .alpha(0f)
                .setDuration(BunkMotion.SplashExitFadeMs)
                .withEndAction(removeSplash)
                .start()
        } else {
            BunkGuruLaunchIris(this).runOver(decor, iconView) {
                removeSplash()
                launchRevealed.value = true
            }
        }
    }
}
