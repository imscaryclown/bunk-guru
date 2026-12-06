package com.bunkguru.app.core.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Maps subject icon string identifiers stored in Supabase/Room to Material icons.
 */
fun subjectIconForName(iconName: String): ImageVector = when (iconName) {
    "account_tree" -> Icons.Filled.AccountTree
    "calculate" -> Icons.Filled.Calculate
    "computer" -> Icons.Filled.Computer
    "science" -> Icons.Filled.Science
    "code" -> Icons.Filled.Code
    else -> Icons.Filled.School
}
