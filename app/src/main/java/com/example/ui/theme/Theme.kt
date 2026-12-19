package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val BasitLightColorScheme = lightColorScheme(
    primary = BasitColors.BurgundyPrimary,
    onPrimary = BasitColors.OnBurgundy,
    primaryContainer = BasitColors.BurgundySoftContainer,
    onPrimaryContainer = BasitColors.BurgundyDeep,
    secondary = BasitColors.RoyalGold,
    onSecondary = BasitColors.OnGold,
    secondaryContainer = BasitColors.RoyalGoldSoftContainer,
    onSecondaryContainer = BasitColors.RoyalGoldDeep,
    tertiary = BasitColors.RoyalGoldOlive,
    onTertiary = BasitColors.OnBurgundy,
    tertiaryContainer = BasitColors.RoyalGoldSoftContainer,
    onTertiaryContainer = BasitColors.RoyalGoldDeep,
    background = BasitColors.BackgroundWhite,
    onBackground = BasitColors.TextPrimary,
    surface = BasitColors.SurfaceCrisp,
    onSurface = BasitColors.TextPrimary,
    surfaceVariant = BasitColors.SurfaceSubtle,
    onSurfaceVariant = BasitColors.TextSecondary,
    surfaceContainerLowest = BasitColors.BackgroundWhite,
    surfaceContainerLow = BasitColors.SurfaceSubtle,
    surfaceContainer = BasitColors.SurfaceField,
    surfaceContainerHigh = BasitColors.BurgundySoftContainer,
    surfaceContainerHighest = BasitColors.BurgundyMutedContainer,
    outline = BasitColors.BorderStrong,
    outlineVariant = BasitColors.BorderHairline,
)

/**
 * Reusable brand gradient brushes for hero banners, buttons, and digital identity card.
 */
object BasitGradients {
    val GlowingBurgundy = Brush.linearGradient(
        colors = listOf(
            BasitColors.BurgundyWine,
            BasitColors.BurgundyDeep,
            BasitColors.BurgundyPrimary,
            BasitColors.BurgundyGlow,
        ),
        start = Offset.Zero,
        end = Offset(900f, 600f),
    )

    val GlowingBurgundyVibrant = Brush.linearGradient(
        colors = listOf(
            BasitColors.BurgundyDeep,
            BasitColors.BurgundyPrimary,
            BasitColors.BurgundyGlow,
            BasitColors.BurgundyBright,
        ),
    )

    val RoyalGoldButton = Brush.linearGradient(
        colors = listOf(
            BasitColors.RoyalGoldShimmer,
            BasitColors.RoyalGoldMid,
            BasitColors.RoyalGold,
            BasitColors.RoyalGoldDeep,
        ),
    )

    val RoyalGoldBorder = Brush.linearGradient(
        colors = listOf(
            BasitColors.RoyalGoldShimmer,
            BasitColors.RoyalGoldMid,
            BasitColors.RoyalGoldDeep,
            BasitColors.RoyalGoldLight,
        ),
    )

    val DigitalCardSurface = Brush.linearGradient(
        colors = listOf(
            BasitColors.BurgundyWine,
            BasitColors.BurgundyDeep,
            BasitColors.BurgundyPrimary,
            BasitColors.BurgundyGlow,
        ),
        start = Offset.Zero,
        end = Offset(1000f, 650f),
    )

    val LogoGlyph = Brush.linearGradient(
        colors = listOf(
            BasitColors.LogoHighlight,
            BasitColors.LogoMid,
            BasitColors.LogoDeep,
        ),
    )

    val EmeraldSector = Brush.linearGradient(
        colors = listOf(
            BasitColors.SectorNight,
            BasitColors.SectorEmerald,
        ),
    )

    val UmrahSector = Brush.linearGradient(
        colors = listOf(
            BasitColors.BurgundyWine,
            BasitColors.BurgundyDeep,
            BasitColors.RoyalGoldDeep,
        ),
    )
}

/**
 * Standard 8dp grid spacing tokens.
 */
object BasitSpacing {
    val Xxs = 4.dp
    val Xs = 8.dp
    val Sm = 12.dp
    val Md = 16.dp
    val Lg = 20.dp
    val Xl = 24.dp
    val Xxl = 32.dp
    val ScreenHorizontal = 16.dp
    val SectionGap = 20.dp
    val CardPadding = 16.dp
    val MinTouchTarget = 48.dp
}

/**
 * Root theme for BASIT (باسط).
 * Forces exact brand palette (pure white background, glowing burgundy, royal gold)
 * and full RTL layout direction across all screens.
 */
@Composable
fun BasitTheme(
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = BasitLightColorScheme,
            typography = BasitTypography,
            shapes = BasitShapes,
            content = content,
        )
    }
}
