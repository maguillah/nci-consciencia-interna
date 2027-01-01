package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class NciExtendedColors(
    val impulso: Color,
    val impulsoContainer: Color,
    val nciGold: Color,
    val nciGoldGlow: Color,
    val nciGoldContainer: Color,
    val consciente: Color,
    val conscienteContainer: Color,
    val success: Color,
    val successContainer: Color,
    val borderSubtle: Color
)

val LocalNciColors = staticCompositionLocalOf {
    NciExtendedColors(
        impulso = ImpulsoTerracotta,
        impulsoContainer = ImpulsoContainer,
        nciGold = NciGold,
        nciGoldGlow = NciGoldGlow,
        nciGoldContainer = NciGoldContainer,
        consciente = ConscienteBlue,
        conscienteContainer = ConscienteContainer,
        success = CalmSuccess,
        successContainer = CalmSuccessContainer,
        borderSubtle = ObsidianBorder
    )
}

private val NciDarkScheme = darkColorScheme(
    primary = NciGold,
    onPrimary = ObsidianBg,
    primaryContainer = NciGoldContainer,
    onPrimaryContainer = NciGoldGlow,
    secondary = ConscienteBlue,
    onSecondary = ObsidianBg,
    secondaryContainer = ConscienteContainer,
    onSecondaryContainer = Color(0xFFD0E7F7),
    tertiary = ImpulsoTerracotta,
    onTertiary = ObsidianBg,
    tertiaryContainer = ImpulsoContainer,
    onTertiaryContainer = Color(0xFFF5CFC8),
    background = ObsidianBg,
    onBackground = IvoryText,
    surface = ObsidianSurface,
    onSurface = IvoryText,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = MutedSlateText,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianCardHigh,
    outline = ObsidianBorder,
    outlineVariant = Color(0xFF222A38)
)

private val NciLightScheme = lightColorScheme(
    primary = LightGold,
    onPrimary = Color.White,
    primaryContainer = LightGoldContainer,
    onPrimaryContainer = Color(0xFF453106),
    secondary = LightConsciente,
    onSecondary = Color.White,
    secondaryContainer = LightConscienteContainer,
    onSecondaryContainer = Color(0xFF103147),
    tertiary = LightImpulso,
    onTertiary = Color.White,
    tertiaryContainer = LightImpulsoContainer,
    onTertiaryContainer = Color(0xFF561B12),
    background = IvoryBg,
    onBackground = InkText,
    surface = IvorySurface,
    onSurface = InkText,
    surfaceVariant = IvoryCard,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = IvoryCard,
    surfaceContainer = IvoryCardHigh,
    surfaceContainerHigh = Color(0xFFE5DCCB),
    outline = IvoryBorder,
    outlineVariant = Color(0xFFE4DCCE)
)

private val NciShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NciTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val extended = if (darkTheme) {
        NciExtendedColors(
            impulso = ImpulsoTerracotta,
            impulsoContainer = ImpulsoContainer,
            nciGold = NciGold,
            nciGoldGlow = NciGoldGlow,
            nciGoldContainer = NciGoldContainer,
            consciente = ConscienteBlue,
            conscienteContainer = ConscienteContainer,
            success = CalmSuccess,
            successContainer = CalmSuccessContainer,
            borderSubtle = ObsidianBorder
        )
    } else {
        NciExtendedColors(
            impulso = LightImpulso,
            impulsoContainer = LightImpulsoContainer,
            nciGold = LightGold,
            nciGoldGlow = Color(0xFFD6A842),
            nciGoldContainer = LightGoldContainer,
            consciente = LightConsciente,
            conscienteContainer = LightConscienteContainer,
            success = LightSuccess,
            successContainer = LightSuccessContainer,
            borderSubtle = IvoryBorder
        )
    }

    CompositionLocalProvider(LocalNciColors provides extended) {
        MaterialTheme(
            colorScheme = if (darkTheme) NciDarkScheme else NciLightScheme,
            typography = NciTypography,
            shapes = NciShapes,
            content = content
        )
    }
}

object NciThemeTokens {
    val colors: NciExtendedColors
        @Composable get() = LocalNciColors.current
}
