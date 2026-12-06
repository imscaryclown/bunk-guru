package com.bunkguru.app.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.bunkguru.app.core.ui.theme.BunkMotion
import com.bunkguru.app.core.ui.theme.BunkTheme
import com.bunkguru.app.core.ui.theme.rememberReducedMotion
import com.bunkguru.app.feature.auth.AuthGateState
import com.bunkguru.app.feature.auth.AuthViewModel
import com.bunkguru.app.feature.auth.ForgotPasswordScreen
import com.bunkguru.app.feature.auth.LoginScreen
import com.bunkguru.app.feature.auth.SignupScreen
import com.bunkguru.app.feature.calculator.CalculatorScreen
import com.bunkguru.app.feature.history.HistoryScreen
import com.bunkguru.app.feature.profile.AboutScreen
import com.bunkguru.app.feature.schedule.TimetableImportScreen
import com.bunkguru.app.feature.schedule.TimetableReviewScreen
import com.bunkguru.app.feature.subjects.SubjectImportScreen
import com.bunkguru.app.feature.subjects.SubjectReviewScreen

/**
 * Single root Navigation Compose host matching all Flutter routes, gated cleanly by
 * [AuthViewModel.authGateState] without recreating the router on theme/auth updates.
 */
@Composable
fun BunkGuruNavHost(
    authViewModel: AuthViewModel,
    modifier: Modifier = Modifier,
) {
    val gateState by authViewModel.authGateState.collectAsStateWithLifecycle()
    val reducedMotion = rememberReducedMotion()

    AnimatedContent(
        targetState = gateState == AuthGateState.Initializing,
        transitionSpec = {
            if (reducedMotion) {
                fadeIn(snap()) togetherWith fadeOut(snap())
            } else {
                fadeIn(tween(240, easing = BunkMotion.GentleEasing)) togetherWith
                    fadeOut(tween(180, easing = BunkMotion.GentleEasing))
            }
        },
        modifier = modifier
            .fillMaxSize()
            .background(BunkTheme.colors.bgApp),
        label = "authGateTransition",
    ) { initializing ->
        if (initializing) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BunkTheme.colors.bgApp),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = BunkTheme.colors.primary)
            }
        } else {
            val navController = rememberNavController()
            val initialDestination: Any = remember {
                if (gateState == AuthGateState.Authenticated) MainShellRoute else LoginRoute
            }

            LaunchedEffect(gateState) {
                val currentDestination = navController.currentBackStackEntry?.destination ?: return@LaunchedEffect
                when (gateState) {
                    AuthGateState.Authenticated -> {
                        if (currentDestination.isAuthDestination()) {
                            navController.navigate(MainShellRoute) {
                                popUpTo(navController.graph.id) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }

                    AuthGateState.Unauthenticated -> {
                        if (!currentDestination.isAuthDestination()) {
                            navController.navigate(LoginRoute) {
                                popUpTo(navController.graph.id) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }

                    AuthGateState.Initializing -> Unit
                }
            }

            NavHost(
                navController = navController,
                startDestination = initialDestination,
                modifier = Modifier.fillMaxSize(),
                enterTransition = {
                    fadeIn(tween(240)) + slideInHorizontally(tween(240)) { it / 12 }
                },
                exitTransition = {
                    fadeOut(tween(180))
                },
                popEnterTransition = {
                    fadeIn(tween(220))
                },
                popExitTransition = {
                    fadeOut(tween(220)) + slideOutHorizontally(tween(220)) { it / 12 }
                },
            ) {
        composable<LoginRoute> {
            val loginState by authViewModel.loginState.collectAsStateWithLifecycle()
            LoginScreen(
                uiState = loginState,
                onSwitchView = authViewModel::switchLoginView,
                onEmailChange = authViewModel::onLoginEmailChange,
                onPasswordChange = authViewModel::onLoginPasswordChange,
                onSubmitEmailLogin = authViewModel::submitEmailLogin,
                onGoogleSignIn = authViewModel::signInWithGoogle,
                onNavigateToSignup = {
                    authViewModel.resetSignupState()
                    navController.navigate(SignupRoute)
                },
                onNavigateToForgotPassword = {
                    authViewModel.resetForgotPasswordState()
                    navController.navigate(ForgotPasswordRoute)
                },
            )
        }

        composable<SignupRoute>(
            enterTransition = {
                fadeIn(tween(300)) + slideInVertically(tween(300)) { it / 20 }
            },
            popExitTransition = {
                fadeOut(tween(220)) + slideOutVertically(tween(220)) { it / 20 }
            },
        ) {
            val signupState by authViewModel.signupState.collectAsStateWithLifecycle()
            SignupScreen(
                uiState = signupState,
                onNameChange = authViewModel::onSignupNameChange,
                onEmailChange = authViewModel::onSignupEmailChange,
                onPasswordChange = authViewModel::onSignupPasswordChange,
                onSubmitSignup = authViewModel::submitSignup,
                onBackToLogin = { navController.popBackStack() },
            )
        }

        composable<ForgotPasswordRoute>(
            enterTransition = {
                fadeIn(tween(300)) + slideInVertically(tween(300)) { it / 20 }
            },
            popExitTransition = {
                fadeOut(tween(220)) + slideOutVertically(tween(220)) { it / 20 }
            },
        ) {
            val forgotState by authViewModel.forgotPasswordState.collectAsStateWithLifecycle()
            ForgotPasswordScreen(
                uiState = forgotState,
                onEmailChange = authViewModel::onForgotEmailChange,
                onSubmitReset = authViewModel::submitResetPassword,
                onBackToLogin = { navController.popBackStack() },
            )
        }

        composable<MainShellRoute> {
            MainShellScreen(
                onOpenCalculator = { navController.navigate(CalculatorRoute) },
                onOpenAbout = { navController.navigate(AboutRoute) },
                onOpenHistory = { navController.navigate(HistoryRoute) },
                onOpenTimetableImport = { navController.navigate(TimetableImportRoute) },
                onOpenSubjectImport = { navController.navigate(SubjectImportRoute) },
            )
        }

        composable<CalculatorRoute> {
            CalculatorScreen(
                onBack = { navController.popBackStack() },
            )
        }

        composable<AboutRoute> {
            AboutScreen(
                onBack = { navController.popBackStack() },
            )
        }

        composable<HistoryRoute> {
            HistoryScreen(
                onBack = { navController.popBackStack() },
            )
        }

        composable<TimetableImportRoute> {
            TimetableImportScreen(
                onBack = { navController.popBackStack() },
                onNavigateToReview = { slotsJson ->
                    navController.navigate(TimetableReviewRoute(slotsJson))
                },
            )
        }

        composable<TimetableReviewRoute> {
            TimetableReviewScreen(
                onBack = { navController.popBackStack() },
                onImportComplete = {
                    navController.popBackStack(MainShellRoute, inclusive = false)
                },
            )
        }

        composable<SubjectImportRoute> {
            SubjectImportScreen(
                onBack = { navController.popBackStack() },
                onNavigateToReview = { subjectsJson ->
                    navController.navigate(SubjectReviewRoute(subjectsJson))
                },
            )
        }

        composable<SubjectReviewRoute> {
            SubjectReviewScreen(
                onBack = { navController.popBackStack() },
                onImportComplete = {
                    navController.popBackStack(MainShellRoute, inclusive = false)
                },
            )
        }
            }
        }
    }
}

private fun NavDestination.isAuthDestination(): Boolean =
    hasRoute<LoginRoute>() || hasRoute<SignupRoute>() || hasRoute<ForgotPasswordRoute>()
