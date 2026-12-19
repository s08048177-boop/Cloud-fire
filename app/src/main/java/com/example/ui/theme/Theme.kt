package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val TacticalDarkColorScheme = darkColorScheme(
    primary = SolarBlaze,
    onPrimary = Color(0xFF1A0900),
    primaryContainer = SolarContainer,
    onPrimaryContainer = OnSolarContainer,
    secondary = TacticalCyan,
    onSecondary = Color(0xFF002026),
    secondaryContainer = CyanContainer,
    onSecondaryContainer = OnCyanContainer,
    tertiary = ShieldEmerald,
    onTertiary = Color(0xFF002112),
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = OnEmeraldContainer,
    error = DangerCrimson,
    onError = Color.White,
    errorContainer = DangerContainer,
    onErrorContainer = Color(0xFFFFB4BE),
    background = ObsidianBg,
    onBackground = AlabasterText,
    surface = ArmorSurface,
    onSurface = AlabasterText,
    surfaceVariant = GunmetalElevated,
    onSurfaceVariant = TacticalSilver,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = SlateDim,
    surfaceContainer = ArmorSurface,
    surfaceContainerHigh = GunmetalElevated,
    surfaceContainerHighest = Color(0xFF242D3E),
    outline = SlateBorder,
    outlineVariant = Color(0xFF1F2736),
)

private val TacticalLightColorScheme = lightColorScheme(
    primary = SolarBlazeDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDFD1),
    onPrimaryContainer = Color(0xFF3A1200),
    secondary = Color(0xFF007B8A),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFC3F0F7),
    onSecondaryContainer = Color(0xFF002C32),
    tertiary = Color(0xFF0D8A4D),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFC2F5D8),
    onTertiaryContainer = Color(0xFF002D17),
    error = DangerCrimson,
    onError = Color.White,
    background = LightBg,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightBorder,
)

private val CloudFireShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun CloudFireTheme(
    darkTheme: Boolean = true,
    isUrdu: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) TacticalDarkColorScheme else TacticalLightColorScheme
    val layoutDirection = if (isUrdu) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = cloudFireTypography(isUrdu = isUrdu),
            shapes = CloudFireShapes,
            content = content,
        )
    }
}
