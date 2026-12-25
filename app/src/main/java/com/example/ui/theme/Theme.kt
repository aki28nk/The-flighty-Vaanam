package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val VaanamDarkColorScheme = darkColorScheme(
    primary = CrispWhite,
    onPrimary = AmoledBlack,
    primaryContainer = SurfaceElevated,
    onPrimaryContainer = CrispWhite,
    secondary = SilverPrimary,
    onSecondary = AmoledBlack,
    secondaryContainer = SurfaceSubtle,
    onSecondaryContainer = SilverPrimary,
    tertiary = SilverSecondary,
    onTertiary = AmoledBlack,
    background = AmoledBlack,
    onBackground = CrispWhite,
    surface = SurfaceMatte,
    onSurface = CrispWhite,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = SilverSecondary,
    surfaceContainerLowest = AmoledBlack,
    surfaceContainerLow = SurfaceMatte,
    surfaceContainer = SurfaceElevated,
    surfaceContainerHigh = SurfaceSubtle,
    surfaceContainerHighest = SurfacePressed,
    outline = BorderHairline,
    outlineVariant = BorderStrong,
    error = StatusDelay,
    onError = AmoledBlack,
)

val VaanamShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun VaanamTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = VaanamDarkColorScheme,
        typography = VaanamTypography,
        shapes = VaanamShapes,
        content = content,
    )
}
