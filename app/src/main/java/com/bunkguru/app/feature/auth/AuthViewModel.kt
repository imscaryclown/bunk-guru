package com.bunkguru.app.feature.auth

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bunkguru.app.core.common.AppResult
import com.bunkguru.app.data.repository.AttendanceRepository
import com.bunkguru.app.data.repository.AuthRepository
import com.bunkguru.app.data.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.jan.supabase.auth.status.RefreshFailureCause
import io.github.jan.supabase.auth.status.SessionStatus
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val attendanceRepository: AttendanceRepository,
    private val profileRepository: ProfileRepository,
) : ViewModel() {

    val darkModePreference: StateFlow<Boolean?> = profileRepository
        .observeDarkModePreference()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = profileRepository.currentDarkModePreferenceSnapshot(),
        )

    val authGateState: StateFlow<AuthGateState> = combine(
        authRepository.sessionStatus,
        profileRepository.isProfileCacheReady,
        profileRepository.isDarkModeCacheReady,
        attendanceRepository.isLocalCacheReady,
    ) { sessionStatus, profileCacheReady, darkModeCacheReady, attendanceCacheReady ->
        computeAuthGateState(
            isInitializing = sessionStatus is SessionStatus.Initializing,
            isAuthenticated = sessionStatus is SessionStatus.Authenticated,
            isNetworkRefreshFailure =
                sessionStatus is SessionStatus.RefreshFailure &&
                    sessionStatus.cause is RefreshFailureCause.NetworkError,
            localCacheReady = profileCacheReady && darkModeCacheReady && attendanceCacheReady,
            hasCachedProfile = profileRepository.currentProfileSnapshot() != null,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = AuthGateState.Initializing,
    )

    private val _loginState = MutableStateFlow(LoginUiState())
    val loginState: StateFlow<LoginUiState> = _loginState.asStateFlow()

    private val _signupState = MutableStateFlow(SignupUiState())
    val signupState: StateFlow<SignupUiState> = _signupState.asStateFlow()

    private val _forgotPasswordState = MutableStateFlow(ForgotPasswordUiState())
    val forgotPasswordState: StateFlow<ForgotPasswordUiState> = _forgotPasswordState.asStateFlow()

    init {
        authRepository.sessionStatus
            .onEach { status ->
                if (status is SessionStatus.Authenticated) {
                    _loginState.update { it.copy(isLoading = false, errorMessage = null) }
                    attendanceRepository.syncFromCloud(force = false)
                }
            }
            .launchIn(viewModelScope)
    }

    fun handleDeepLink(intent: Intent) {
        authRepository.handleDeepLink(intent)
    }

    // ===== LOGIN ACTIONS =====

    fun switchLoginView(mode: LoginViewMode) {
        _loginState.update {
            it.copy(
                viewMode = mode,
                errorMessage = null,
                emailError = null,
                passwordError = null,
            )
        }
    }

    fun onLoginEmailChange(email: String) {
        _loginState.update { it.copy(email = email, emailError = null, errorMessage = null) }
    }

    fun onLoginPasswordChange(password: String) {
        _loginState.update {
            it.copy(password = password, passwordError = null, errorMessage = null)
        }
    }

    fun submitEmailLogin() {
        val current = _loginState.value
        val emailErr = AuthValidators.validateEmail(current.email)
        val passErr = AuthValidators.validatePassword(current.password)
        if (emailErr != null || passErr != null) {
            _loginState.update {
                it.copy(emailError = emailErr, passwordError = passErr)
            }
            return
        }

        viewModelScope.launch {
            _loginState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = authRepository.signIn(current.email, current.password)) {
                is AppResult.Success -> {
                    _loginState.update { it.copy(isLoading = false, errorMessage = null) }
                }
                is AppResult.Error -> {
                    _loginState.update {
                        it.copy(isLoading = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun signInWithGoogle() {
        viewModelScope.launch {
            _loginState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = authRepository.signInWithGoogle()) {
                is AppResult.Success -> {
                    _loginState.update { it.copy(isLoading = false) }
                }
                is AppResult.Error -> {
                    _loginState.update {
                        it.copy(isLoading = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    // ===== SIGNUP ACTIONS =====

    fun onSignupNameChange(name: String) {
        _signupState.update { it.copy(fullName = name, nameError = null, errorMessage = null) }
    }

    fun onSignupEmailChange(email: String) {
        _signupState.update { it.copy(email = email, emailError = null, errorMessage = null) }
    }

    fun onSignupPasswordChange(password: String) {
        _signupState.update {
            it.copy(password = password, passwordError = null, errorMessage = null)
        }
    }

    fun submitSignup() {
        val current = _signupState.value
        val nameErr = AuthValidators.validateName(current.fullName)
        val emailErr = AuthValidators.validateEmail(current.email)
        val passErr = AuthValidators.validatePassword(current.password)
        if (nameErr != null || emailErr != null || passErr != null) {
            _signupState.update {
                it.copy(nameError = nameErr, emailError = emailErr, passwordError = passErr)
            }
            return
        }

        viewModelScope.launch {
            _signupState.update {
                it.copy(isLoading = true, errorMessage = null, successMessage = null)
            }
            when (
                val result = authRepository.signUp(
                    email = current.email,
                    password = current.password,
                    name = current.fullName,
                )
            ) {
                is AppResult.Success -> {
                    _signupState.update {
                        it.copy(
                            isLoading = false,
                            isSuccess = true,
                            successMessage = if (result.data) {
                                "We've sent a verification link to your email. Please check your inbox and verify before logging in."
                            } else {
                                "Account created successfully!"
                            },
                        )
                    }
                }
                is AppResult.Error -> {
                    _signupState.update {
                        it.copy(isLoading = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun resetSignupState() {
        _signupState.value = SignupUiState()
    }

    // ===== FORGOT PASSWORD ACTIONS =====

    fun onForgotEmailChange(email: String) {
        _forgotPasswordState.update {
            it.copy(email = email, emailError = null, errorMessage = null)
        }
    }

    fun submitResetPassword() {
        val current = _forgotPasswordState.value
        val emailErr = AuthValidators.validateEmail(current.email)
        if (emailErr != null) {
            _forgotPasswordState.update { it.copy(emailError = emailErr) }
            return
        }

        viewModelScope.launch {
            _forgotPasswordState.update {
                it.copy(isLoading = true, errorMessage = null, successMessage = null)
            }
            when (val result = authRepository.resetPassword(current.email)) {
                is AppResult.Success -> {
                    _forgotPasswordState.update {
                        it.copy(
                            isLoading = false,
                            isSuccess = true,
                            successMessage = "Check your email for a password reset link.",
                        )
                    }
                }
                is AppResult.Error -> {
                    _forgotPasswordState.update {
                        it.copy(isLoading = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun resetForgotPasswordState() {
        _forgotPasswordState.value = ForgotPasswordUiState()
    }
}

/**
 * Resolves the root [AuthGateState], holding the splash screen on [AuthGateState.Initializing]
 * until local Room caches finish hydrating whenever navigation targets authenticated UI.
 */
internal fun computeAuthGateState(
    isInitializing: Boolean,
    isAuthenticated: Boolean,
    isNetworkRefreshFailure: Boolean,
    localCacheReady: Boolean,
    hasCachedProfile: Boolean,
): AuthGateState = when {
    isInitializing -> AuthGateState.Initializing
    isAuthenticated -> if (localCacheReady) AuthGateState.Authenticated else AuthGateState.Initializing
    isNetworkRefreshFailure -> when {
        !localCacheReady -> AuthGateState.Initializing
        hasCachedProfile -> AuthGateState.Authenticated
        else -> AuthGateState.Unauthenticated
    }
    else -> AuthGateState.Unauthenticated
}
