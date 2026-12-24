package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

object NutqSpacing {
    val ScreenHorizontal = 16.dp
    val Xs = 4.dp
    val Sm = 8.dp
    val Md = 12.dp
    val Lg = 16.dp
    val Xl = 20.dp
}

private val NutqLightColorScheme = lightColorScheme(
    primary = NutqColors.DeepIndigo,
    onPrimary = NutqColors.CardWhite,
    primaryContainer = NutqColors.IndigoSoft,
    onPrimaryContainer = NutqColors.DeepIndigo,
    secondary = NutqColors.AcousticRose,
    onSecondary = NutqColors.CardWhite,
    secondaryContainer = NutqColors.AcousticRoseSoft,
    onSecondaryContainer = NutqColors.AcousticRose,
    tertiary = NutqColors.WarmGold,
    onTertiary = NutqColors.CardWhite,
    background = NutqColors.StudioIvory,
    onBackground = NutqColors.InkPrimary,
    surface = NutqColors.CardWhite,
    onSurface = NutqColors.InkPrimary,
    surfaceVariant = NutqColors.PaperSubtle,
    onSurfaceVariant = NutqColors.InkSecondary,
    outline = NutqColors.BorderStrong,
    outlineVariant = NutqColors.BorderHairline,
    error = NutqColors.ErrorContent,
    errorContainer = NutqColors.ErrorContainer,
)

@Composable
fun NutqTheme(
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = NutqLightColorScheme,
            typography = NutqTypography,
            shapes = NutqShapes,
            content = content,
        )
    }
}
