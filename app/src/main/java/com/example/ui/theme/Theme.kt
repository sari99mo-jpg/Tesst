package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val MeeqatDarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = NavyPrimaryBg,
    primaryContainer = GoldSoftTint,
    onPrimaryContainer = GoldPrimary,
    secondary = GoldSecondary,
    onSecondary = NavyPrimaryBg,
    secondaryContainer = ElevatedCardSurface,
    onSecondaryContainer = TextPrimary,
    tertiary = EmeraldAccent,
    onTertiary = NavyPrimaryBg,
    background = NavyPrimaryBg,
    onBackground = TextPrimary,
    surface = CardSurface,
    onSurface = TextPrimary,
    surfaceVariant = ElevatedCardSurface,
    onSurfaceVariant = TextSecondary,
    outline = SubtleBorder,
    outlineVariant = GoldBorder,
    error = CoralAccent,
    onError = NavyPrimaryBg
)

val MeeqatShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun MeeqatTheme(
    isArabic: Boolean = true,
    content: @Composable () -> Unit
) {
    val direction = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        MaterialTheme(
            colorScheme = MeeqatDarkColorScheme,
            typography = MeeqatTypography,
            shapes = MeeqatShapes,
            content = content
        )
    }
}
