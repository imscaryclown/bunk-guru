package com.bunkguru.app.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.bunkguru.app.core.ui.components.CustomTextField
import com.bunkguru.app.core.ui.theme.BunkTheme

@Composable
fun SignupScreen(
    uiState: SignupUiState,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmitSignup: () -> Unit,
    onBackToLogin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BunkTheme.colors
    val keyboard = LocalSoftwareKeyboardController.current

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
                AuthBrandTitle()

                Spacer(modifier = Modifier.height(32.dp))

                CustomTextField(
                    value = uiState.fullName,
                    onValueChange = onNameChange,
                    hintText = "Full name",
                    errorText = uiState.nameError,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next,
                    ),
                    prefixIcon = {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = null,
                            tint = colors.outline,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                )

                Spacer(modifier = Modifier.height(12.dp))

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
                    hintText = "Password (min 6 chars)",
                    isPassword = true,
                    errorText = uiState.passwordError,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            keyboard?.hide()
                            if (!uiState.isSuccess) onSubmitSignup()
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

                Spacer(modifier = Modifier.height(20.dp))

                if (!uiState.errorMessage.isNullOrEmpty()) {
                    AuthErrorBanner(message = uiState.errorMessage)
                    Spacer(modifier = Modifier.height(16.dp))
                }

                if (uiState.isSuccess && !uiState.successMessage.isNullOrEmpty()) {
                    AuthSuccessBanner(
                        message = uiState.successMessage,
                        icon = Icons.Filled.MarkEmailRead,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                AuthPrimaryActionButton(
                    label = if (uiState.isSuccess) "VERIFICATION SENT ✓" else "CREATE ACCOUNT",
                    isLoading = uiState.isLoading,
                    enabled = !uiState.isSuccess,
                    onClick = {
                        keyboard?.hide()
                        onSubmitSignup()
                    },
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "← Back to login",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = colors.textMuted,
                        fontWeight = FontWeight.Medium,
                    ),
                    modifier = Modifier.clickable(onClick = onBackToLogin),
                )
            }
        }
    }
}
