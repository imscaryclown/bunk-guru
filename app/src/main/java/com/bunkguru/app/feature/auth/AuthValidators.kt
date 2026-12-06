package com.bunkguru.app.feature.auth

/**
 * Shared form validation matching Flutter `login_screen.dart`, `signup_screen.dart`,
 * and `forgot_password_screen.dart` exact rules and copy.
 */
object AuthValidators {

    private val EMAIL_REGEX = Regex("^[\\w-.]+@([\\w-]+\\.)+[\\w-]{2,4}$")

    fun validateName(name: String): String? {
        if (name.trim().isEmpty()) return "Full name is required"
        return null
    }

    fun validateEmail(email: String): String? {
        val trimmed = email.trim()
        if (trimmed.isEmpty()) return "Email is required"
        if (!EMAIL_REGEX.matches(trimmed)) return "Enter a valid email"
        return null
    }

    fun validatePassword(password: String): String? {
        if (password.isEmpty()) return "Password is required"
        if (password.length < 6) return "Password must be at least 6 characters"
        return null
    }
}
