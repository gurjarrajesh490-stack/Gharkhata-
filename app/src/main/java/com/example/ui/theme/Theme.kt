package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.model.ThemePreference

@Immutable
data class FinancialColors(
    val income: Color,
    val incomeContainer: Color,
    val onIncomeContainer: Color,
    val expense: Color,
    val expenseContainer: Color,
    val onExpenseContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val heroAccent: Color,
    val cardBorder: Color
)

private val LightFinancialColors = FinancialColors(
    income = RichEmerald,
    incomeContainer = RichEmeraldSoft,
    onIncomeContainer = RichEmeraldOnContainer,
    expense = WarmTerracotta,
    expenseContainer = WarmTerracottaSoft,
    onExpenseContainer = WarmTerracottaOnContainer,
    warning = MarigoldGold,
    warningContainer = MarigoldGoldSoft,
    onWarningContainer = MarigoldOnContainer,
    danger = AlertCrimson,
    dangerContainer = AlertCrimsonSoft,
    heroStart = Color(0xFF0E6458),
    heroEnd = Color(0xFF073E36),
    heroAccent = Color(0xFFF5B731),
    cardBorder = SubtleWarmBorder
)

private val DarkFinancialColors = FinancialColors(
    income = SoftEmeraldDark,
    incomeContainer = DarkEmeraldContainer,
    onIncomeContainer = Color(0xFFC8F7DF),
    expense = SoftCoralDark,
    expenseContainer = DarkCoralContainer,
    onExpenseContainer = DarkCoralOnContainer,
    warning = SoftGoldDark,
    warningContainer = DarkGoldContainer,
    onWarningContainer = DarkGoldOnContainer,
    danger = Color(0xFFFF6B6B),
    dangerContainer = Color(0xFF4D1A1A),
    heroStart = Color(0xFF134E45),
    heroEnd = Color(0xFF092A25),
    heroAccent = Color(0xFFF5C148),
    cardBorder = DarkSubtleBorder
)

val LocalFinancialColors = staticCompositionLocalOf { LightFinancialColors }

private val LightColorScheme = lightColorScheme(
    primary = DeepPeacockTeal,
    onPrimary = Color.White,
    primaryContainer = PeacockTealSoft,
    onPrimaryContainer = PeacockTealOnContainer,
    secondary = MarigoldGold,
    onSecondary = Color.White,
    secondaryContainer = MarigoldGoldSoft,
    onSecondaryContainer = MarigoldOnContainer,
    tertiary = WarmTerracotta,
    onTertiary = Color.White,
    tertiaryContainer = WarmTerracottaSoft,
    onTertiaryContainer = WarmTerracottaOnContainer,
    background = WarmAlabasterBg,
    onBackground = InkPrimaryLight,
    surface = CrispWhiteSurface,
    onSurface = InkPrimaryLight,
    surfaceVariant = SoftCreamSurfaceVariant,
    onSurfaceVariant = InkSecondaryLight,
    outline = Color(0xFFC4BBAE),
    outlineVariant = SubtleWarmBorder,
    error = AlertCrimson,
    onError = Color.White,
    errorContainer = AlertCrimsonSoft,
    onErrorContainer = Color(0xFF690005)
)

private val DarkColorScheme = darkColorScheme(
    primary = LuminousMint,
    onPrimary = LuminousMintOnPrimary,
    primaryContainer = DarkTealContainer,
    onPrimaryContainer = DarkTealOnContainer,
    secondary = SoftGoldDark,
    onSecondary = Color(0xFF3E2B00),
    secondaryContainer = DarkGoldContainer,
    onSecondaryContainer = DarkGoldOnContainer,
    tertiary = SoftCoralDark,
    onTertiary = Color(0xFF4D140A),
    tertiaryContainer = DarkCoralContainer,
    onTertiaryContainer = DarkCoralOnContainer,
    background = DeepCharcoalBg,
    onBackground = InkPrimaryDark,
    surface = DarkCardSurface,
    onSurface = InkPrimaryDark,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = InkSecondaryDark,
    outline = Color(0xFF4D5E59),
    outlineVariant = DarkSubtleBorder,
    error = Color(0xFFFF7B7B),
    onError = Color(0xFF540003),
    errorContainer = Color(0xFF6B1414),
    onErrorContainer = Color(0xFFFFDAD6)
)

@Composable
fun GharKhataTheme(
    themePreference: ThemePreference = ThemePreference.LIGHT,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDarkTheme = when (themePreference) {
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
        ThemePreference.SYSTEM -> systemDark
    }

    val colorScheme = if (useDarkTheme) DarkColorScheme else LightColorScheme
    val financialColors = if (useDarkTheme) DarkFinancialColors else LightFinancialColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !useDarkTheme
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !useDarkTheme
            }
        }
    }

    CompositionLocalProvider(LocalFinancialColors provides financialColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content
        )
    }
}
