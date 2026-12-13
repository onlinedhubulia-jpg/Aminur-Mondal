package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val AryaLightColorScheme = lightColorScheme(
    primary = AmberDeep600,
    onPrimary = Color.White,
    primaryContainer = AmberSoftContainerLight,
    onPrimaryContainer = AmberDeep700,
    secondary = ElectricSky600,
    onSecondary = Color.White,
    secondaryContainer = ElectricSkyContainerLight,
    onSecondaryContainer = SlateNavy900,
    tertiary = SafetyGreen600,
    onTertiary = Color.White,
    tertiaryContainer = SafetyGreenContainerLight,
    onTertiaryContainer = Color(0xFF064E3B),
    background = AlabasterBg,
    onBackground = SlateNavy900,
    surface = AlabasterCard,
    onSurface = SlateNavy900,
    surfaceVariant = AlabasterTonal,
    onSurfaceVariant = SlateNavy700,
    outline = SlateBorder200,
    outlineVariant = Color(0xFFCBD5E1),
    error = EmergencyRed500,
    onError = Color.White,
    errorContainer = EmergencyRedContainerLight,
    onErrorContainer = Color(0xFF7F1D1D)
)

private val AryaDarkColorScheme = darkColorScheme(
    primary = AmberGlow400,
    onPrimary = SlateNavy950,
    primaryContainer = AmberSoftContainerDark,
    onPrimaryContainer = AmberGlow400,
    secondary = ElectricSky400,
    onSecondary = SlateNavy950,
    secondaryContainer = ElectricSkyContainerDark,
    onSecondaryContainer = ElectricSky400,
    tertiary = SafetyGreen400,
    onTertiary = SlateNavy950,
    tertiaryContainer = SafetyGreenContainerDark,
    onTertiaryContainer = SafetyGreen400,
    background = SlateNavy950,
    onBackground = Color(0xFFF1F5F9),
    surface = SlateNavy900,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = SlateNavy800,
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = SlateNavy700,
    outlineVariant = SlateNavy800,
    error = Color(0xFFF87171),
    onError = SlateNavy950,
    errorContainer = EmergencyRedContainerDark,
    onErrorContainer = Color(0xFFFECACA)
)

val AryaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AryaElectricTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) AryaDarkColorScheme else AryaLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AryaTypography,
        shapes = AryaShapes,
        content = content
    )
}
