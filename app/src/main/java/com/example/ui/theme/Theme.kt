package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FogChessColorScheme = darkColorScheme(
    primary = BrassGold,
    onPrimary = ObsidianNight,
    primaryContainer = BrassGoldDim,
    onPrimaryContainer = IvoryText,
    secondary = MistTeal,
    onSecondary = ObsidianNight,
    secondaryContainer = MistTealSoft,
    onSecondaryContainer = IvoryText,
    tertiary = SageClear,
    onTertiary = ObsidianNight,
    background = ObsidianNight,
    onBackground = IvoryText,
    surface = DeepSlate,
    onSurface = IvoryText,
    surfaceVariant = SlateSurface,
    onSurfaceVariant = MutedMistText,
    surfaceContainerLowest = ObsidianNight,
    surfaceContainerLow = DeepSlate,
    surfaceContainer = SlateSurface,
    surfaceContainerHigh = SlateElevated,
    surfaceContainerHighest = SlateBorder,
    outline = SlateBorder,
    outlineVariant = ColorAlpha.outlineSubtle,
    error = AmbushCrimson,
    onError = IvoryText,
    errorContainer = AmbushCrimsonSoft,
    onErrorContainer = IvoryText,
)

private object ColorAlpha {
    val outlineSubtle = SlateBorder.copy(alpha = 0.5f)
}

val FogShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
)

@Composable
fun FogChessTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = FogChessColorScheme,
        typography = Typography,
        shapes = FogShapes,
        content = content,
    )
}
