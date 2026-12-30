package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val GanpatiDarkColorScheme = darkColorScheme(
    primary = BurnishedGold,
    onPrimary = ObsidianBlack,
    primaryContainer = Color(0xFF332A12),
    onPrimaryContainer = ChampagneGold,
    secondary = ChampagneGold,
    onSecondary = ObsidianBlack,
    secondaryContainer = ElevatedVelvet,
    onSecondaryContainer = IvoryText,
    tertiary = AntiqueBrass,
    onTertiary = IvoryText,
    background = ObsidianBlack,
    onBackground = IvoryText,
    surface = WarmCharcoal,
    onSurface = IvoryText,
    surfaceVariant = SmokedOnyx,
    onSurfaceVariant = ChampagneMuted,
    outline = WarmDivider,
    outlineVariant = GoldHairline,
    error = CrimsonDue,
    onError = ObsidianBlack,
    errorContainer = CrimsonSoft,
    onErrorContainer = CrimsonDue
)

val GanpatiShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun GanpatiJewellersTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GanpatiDarkColorScheme,
        typography = AppTypography,
        shapes = GanpatiShapes,
        content = content
    )
}
