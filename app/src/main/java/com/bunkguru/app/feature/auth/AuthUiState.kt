package com.bunkguru.app.feature.auth

sealed interface AuthGateState {
    data object Initializing : AuthGateState
    data object Authenticated : AuthGateState
    data object Unauthenticated : AuthGateState
}

enum class LoginViewMode {
    MAIN,
    EMAIL,
}

data class LoginUiState(
    val viewMode: LoginViewMode = LoginViewMode.MAIN,
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val errorMessage: String? = null,
    val isLoading: Boolean = false,
)

data class SignupUiState(
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
)

data class ForgotPasswordUiState(
    val email: String = "",
    val emailError: String? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
)
