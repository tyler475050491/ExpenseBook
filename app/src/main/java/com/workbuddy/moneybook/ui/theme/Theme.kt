package com.workbuddy.moneybook.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightScheme = lightColorScheme(
    primary = Color(0xFF2E8B74),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD6F0E7),
    onPrimaryContainer = Color(0xFF0B3B2E),
    secondary = Color(0xFF5C7D74),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE3EFEA),
    onSecondaryContainer = Color(0xFF1C3530),
    tertiary = Color(0xFF8E7455),
    background = Color(0xFFF4F5F7),
    onBackground = Color(0xFF1B1D1E),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1B1D1E),
    surfaceVariant = Color(0xFFEDEFF2),
    onSurfaceVariant = Color(0xFF6A7075),
    outline = Color(0xFFD8DCE1),
    error = Color(0xFFE2534B),
    onError = Color(0xFFFFFFFF),
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF6FD3B4),
    onPrimary = Color(0xFF00382A),
    primaryContainer = Color(0xFF1F5344),
    onPrimaryContainer = Color(0xFFD6F5EA),
    secondary = Color(0xFFA9C7BE),
    onSecondary = Color(0xFF17302A),
    secondaryContainer = Color(0xFF2B3F3A),
    onSecondaryContainer = Color(0xFFE3EFEA),
    tertiary = Color(0xFFE0C29B),
    background = Color(0xFF101214),
    onBackground = Color(0xFFE8EAEC),
    surface = Color(0xFF191C1E),
    onSurface = Color(0xFFE8EAEC),
    surfaceVariant = Color(0xFF262A2D),
    onSurfaceVariant = Color(0xFFA7AEB3),
    outline = Color(0xFF3A3F43),
    error = Color(0xFFFF8A80),
    onError = Color(0xFF3A0906),
)

/** 记账专用色：支出红、收入绿，深浅色模式各一套 */
@Immutable
data class LedgerColors(
    val expense: Color,
    val income: Color,
    val expenseSoft: Color,
    val incomeSoft: Color,
)

val LocalLedgerColors = staticCompositionLocalOf {
    LedgerColors(
        expense = Color(0xFFE2534B),
        income = Color(0xFF2E9E6B),
        expenseSoft = Color(0x14E2534B),
        incomeSoft = Color(0x142E9E6B),
    )
}

@Composable
fun MoneyBookTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val scheme = if (darkTheme) DarkScheme else LightScheme
    val ledger = if (darkTheme) {
        LedgerColors(
            expense = Color(0xFFFF8A80),
            income = Color(0xFF6FD3B4),
            expenseSoft = Color(0x22FF8A80),
            incomeSoft = Color(0x226FD3B4),
        )
    } else {
        LedgerColors(
            expense = Color(0xFFE2534B),
            income = Color(0xFF2E9E6B),
            expenseSoft = Color(0x14E2534B),
            incomeSoft = Color(0x142E9E6B),
        )
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = false
            }
        }
    }
    androidx.compose.runtime.CompositionLocalProvider(LocalLedgerColors provides ledger) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}