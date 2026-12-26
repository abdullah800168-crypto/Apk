package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AbTeamDarkColorScheme = darkColorScheme(
    primary = IdeCyan,
    onPrimary = TextOnAccent,
    primaryContainer = IdeCyanContainer,
    onPrimaryContainer = IdeCyan,
    secondary = VsBlue,
    onSecondary = TextPrimary,
    secondaryContainer = VsBlueContainer,
    onSecondaryContainer = VsBlueBright,
    tertiary = IdeViolet,
    onTertiary = TextPrimary,
    tertiaryContainer = IdeVioletContainer,
    onTertiaryContainer = IdeViolet,
    background = IdeBackground,
    onBackground = TextPrimary,
    surface = IdeSurface,
    onSurface = TextPrimary,
    surfaceVariant = IdePanel,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = IdeVoid,
    surfaceContainerLow = IdeBackground,
    surfaceContainer = IdeSurface,
    surfaceContainerHigh = IdePanel,
    surfaceContainerHighest = IdeElevated,
    outline = IdeBorder,
    outlineVariant = IdeBorderSubtle,
    error = IdeRose,
    onError = TextOnAccent,
)

private val AbTeamShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp),
)

@Composable
fun AbTeamToolTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = AbTeamDarkColorScheme,
        typography = Typography,
        shapes = AbTeamShapes,
        content = content,
    )
}
