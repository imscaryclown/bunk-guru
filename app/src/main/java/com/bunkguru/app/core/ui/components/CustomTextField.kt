package com.bunkguru.app.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bunkguru.app.core.ui.theme.BunkPalette
import com.bunkguru.app.core.ui.theme.BunkTheme
import com.bunkguru.app.core.ui.theme.InterFontFamily

/**
 * Filled surface-container text input matching `lib/widgets/custom_text_field.dart`.
 * Borderless when unfocused, 2dp primary border on focus, 12dp rounded corners.
 */
@Composable
fun CustomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    hintText: String,
    modifier: Modifier = Modifier,
    labelText: String? = null,
    isPassword: Boolean = false,
    errorText: String? = null,
    singleLine: Boolean = true,
    maxLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    prefixIcon: (@Composable () -> Unit)? = null,
    suffixIcon: (@Composable () -> Unit)? = null,
) {
    val colors = BunkTheme.colors
    var isFocused by remember { mutableStateOf(false) }
    var obscureText by remember { mutableStateOf(true) }
    val hasError = !errorText.isNullOrEmpty()
    val shape = RoundedCornerShape(12.dp)

    val borderWidth = when {
        hasError && isFocused -> 2.dp
        hasError -> 1.5.dp
        isFocused -> 2.dp
        else -> 0.dp
    }
    val borderColor = when {
        hasError -> BunkPalette.RedBg
        isFocused -> colors.primary
        else -> colors.bgSurfaceContainer
    }

    Column(modifier = modifier.fillMaxWidth()) {
        if (!labelText.isNullOrEmpty()) {
            Text(
                text = labelText,
                style = MaterialTheme.typography.labelLarge.copy(color = colors.textMuted),
                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
            )
        }

        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            maxLines = if (singleLine) 1 else maxLines,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            visualTransformation = if (isPassword && obscureText) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.textMain),
            cursorBrush = SolidColor(colors.primary),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { isFocused = it.isFocused },
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(colors.bgSurfaceContainer)
                        .then(
                            if (borderWidth > 0.dp) {
                                Modifier.border(width = borderWidth, color = borderColor, shape = shape)
                            } else {
                                Modifier
                            },
                        )
                        .padding(
                            start = if (prefixIcon != null) 12.dp else 16.dp,
                            end = if (isPassword || suffixIcon != null) 6.dp else 16.dp,
                            top = if (isPassword || suffixIcon != null) 4.dp else 14.dp,
                            bottom = if (isPassword || suffixIcon != null) 4.dp else 14.dp,
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (prefixIcon != null) {
                        prefixIcon()
                        Spacer(modifier = Modifier.width(10.dp))
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = if (isPassword || suffixIcon != null) 10.dp else 0.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (value.isEmpty()) {
                            Text(
                                text = hintText,
                                style = TextStyle(
                                    fontFamily = InterFontFamily,
                                    color = colors.outline,
                                    fontSize = 15.sp,
                                ),
                            )
                        }
                        innerTextField()
                    }

                    when {
                        isPassword -> {
                            IconButton(
                                onClick = { obscureText = !obscureText },
                                modifier = Modifier.size(40.dp),
                            ) {
                                Icon(
                                    imageVector = if (obscureText) {
                                        Icons.Filled.VisibilityOff
                                    } else {
                                        Icons.Filled.Visibility
                                    },
                                    contentDescription = if (obscureText) "Show password" else "Hide password",
                                    tint = colors.outline,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }

                        suffixIcon != null -> suffixIcon()
                    }
                }
            },
        )

        if (hasError) {
            Text(
                text = errorText.orEmpty(),
                style = MaterialTheme.typography.labelMedium.copy(color = BunkPalette.RedText),
                modifier = Modifier.padding(start = 6.dp, top = 5.dp),
            )
        }
    }
}
