package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.ColorUtils

object ExpressivePalettes {
    val defaultDarkThemeColor = Color(0xFF121318).toArgb()
    val defaultLightThemeColor = Color(0xFFF6F4FA).toArgb()
    val defaultAccentColor = Color(0xFF6750A4).toArgb()

    val themeSwatches = listOf(
        "Obsidian" to Color(0xFF121318),
        "Midnight" to Color(0xFF0F172A),
        "Forest" to Color(0xFF0D1B16),
        "Plum" to Color(0xFF1D1324),
        "Porcelain" to Color(0xFFF6F4FA),
        "Mist" to Color(0xFFF0F5F9),
        "Sage" to Color(0xFFF1F7F3),
        "Warm Cream" to Color(0xFFFAF6EE)
    )

    val accentSwatches = listOf(
        "Iris" to Color(0xFF6750A4),
        "Ocean" to Color(0xFF006D77),
        "Emerald" to Color(0xFF15803D),
        "Amber" to Color(0xFFD97706),
        "Rose" to Color(0xFFBE185D),
        "Cobalt" to Color(0xFF2563EB)
    )
}

fun isColorLight(color: Color): Boolean {
    return ColorUtils.calculateLuminance(color.toArgb()) > 0.42
}

private fun shiftTone(color: Color, lightnessDelta: Float, saturationScale: Float = 1f): Color {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(color.toArgb(), hsl)
    hsl[1] = (hsl[1] * saturationScale).coerceIn(0f, 1f)
    hsl[2] = (hsl[2] + lightnessDelta).coerceIn(0.03f, 0.97f)
    return Color(ColorUtils.HSLToColor(hsl))
}

private fun withHsl(hue: Float, saturation: Float, lightness: Float): Color {
    val hsl = floatArrayOf(hue.coerceIn(0f, 360f), saturation.coerceIn(0f, 1f), lightness.coerceIn(0f, 1f))
    return Color(ColorUtils.HSLToColor(hsl))
}

@Composable
fun MyApplicationTheme(
    themeColorInt: Int = ExpressivePalettes.defaultDarkThemeColor,
    accentColorInt: Int = ExpressivePalettes.defaultAccentColor,
    content: @Composable () -> Unit
) {
    val baseThemeColor = Color(themeColorInt)
    val baseAccentColor = Color(accentColorInt)
    val lightMode = isColorLight(baseThemeColor)

    val accentHsl = FloatArray(3).also { ColorUtils.colorToHSL(baseAccentColor.toArgb(), it) }
    val accentHue = accentHsl[0]
    val accentSat = accentHsl[1].coerceAtLeast(0.28f)

    // Derive expressive tonal surfaces from user-picked Theme Color
    val targetBg = baseThemeColor
    val targetSurface = if (lightMode) {
        shiftTone(baseThemeColor, +0.03f, 0.85f)
    } else {
        shiftTone(baseThemeColor, +0.045f, 0.9f)
    }
    val targetSurfaceVariant = if (lightMode) {
        shiftTone(baseThemeColor, -0.055f, 0.9f)
    } else {
        shiftTone(baseThemeColor, +0.095f, 0.95f)
    }
    val targetOnBg = if (lightMode) Color(0xFF19191E) else Color(0xFFECEBF0)
    val targetOnSurface = if (lightMode) Color(0xFF19191E) else Color(0xFFECEBF0)
    val targetOnSurfaceVariant = if (lightMode) Color(0xFF47464F) else Color(0xFFC8C5D0)
    val targetOutline = if (lightMode) Color(0xFF777680) else Color(0xFF92909A)
    val targetOutlineVariant = if (lightMode) shiftTone(baseThemeColor, -0.14f, 0.6f) else shiftTone(baseThemeColor, +0.18f, 0.6f)

    // Derive expressive M3 accent palette from user-picked Accent Color
    val targetPrimary = if (lightMode) {
        withHsl(accentHue, accentSat.coerceIn(0.45f, 0.92f), accentHsl[2].coerceIn(0.32f, 0.50f))
    } else {
        withHsl(accentHue, accentSat.coerceIn(0.50f, 0.92f), accentHsl[2].coerceIn(0.66f, 0.78f))
    }
    val targetOnPrimary = if (isColorLight(targetPrimary)) Color(0xFF181420) else Color(0xFFFFFFFF)

    val targetSecondary = if (lightMode) {
        withHsl(accentHue, (accentSat * 0.65f).coerceIn(0.25f, 0.75f), 0.86f)
    } else {
        withHsl(accentHue, (accentSat * 0.65f).coerceIn(0.25f, 0.75f), 0.28f)
    }
    val targetOnSecondary = if (lightMode) {
        withHsl(accentHue, (accentSat * 0.8f).coerceIn(0.3f, 0.9f), 0.18f)
    } else {
        withHsl(accentHue, (accentSat * 0.7f).coerceIn(0.3f, 0.9f), 0.90f)
    }

    val tertiaryHue = (accentHue + 42f) % 360f
    val targetTertiary = if (lightMode) {
        withHsl(tertiaryHue, (accentSat * 0.55f).coerceIn(0.22f, 0.70f), 0.89f)
    } else {
        withHsl(tertiaryHue, (accentSat * 0.55f).coerceIn(0.22f, 0.70f), 0.24f)
    }
    val targetOnTertiary = if (lightMode) {
        withHsl(tertiaryHue, (accentSat * 0.75f).coerceIn(0.3f, 0.9f), 0.20f)
    } else {
        withHsl(tertiaryHue, (accentSat * 0.65f).coerceIn(0.3f, 0.9f), 0.90f)
    }

    // Smooth expressive color animations whenever user picks a color or toggles theme
    val colorAnimSpec = spring<Color>(stiffness = Spring.StiffnessMediumLow)
    val primary by animateColorAsState(targetPrimary, colorAnimSpec, label = "primary")
    val onPrimary by animateColorAsState(targetOnPrimary, colorAnimSpec, label = "onPrimary")
    val secondary by animateColorAsState(targetSecondary, colorAnimSpec, label = "secondary")
    val onSecondary by animateColorAsState(targetOnSecondary, colorAnimSpec, label = "onSecondary")
    val tertiary by animateColorAsState(targetTertiary, colorAnimSpec, label = "tertiary")
    val onTertiary by animateColorAsState(targetOnTertiary, colorAnimSpec, label = "onTertiary")
    val background by animateColorAsState(targetBg, colorAnimSpec, label = "background")
    val surface by animateColorAsState(targetSurface, colorAnimSpec, label = "surface")
    val surfaceVariant by animateColorAsState(targetSurfaceVariant, colorAnimSpec, label = "surfaceVariant")
    val onBackground by animateColorAsState(targetOnBg, colorAnimSpec, label = "onBackground")
    val onSurface by animateColorAsState(targetOnSurface, colorAnimSpec, label = "onSurface")
    val onSurfaceVariant by animateColorAsState(targetOnSurfaceVariant, colorAnimSpec, label = "onSurfaceVariant")
    val outline by animateColorAsState(targetOutline, colorAnimSpec, label = "outline")
    val outlineVariant by animateColorAsState(targetOutlineVariant, colorAnimSpec, label = "outlineVariant")

    val colorScheme = if (lightMode) {
        lightColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = secondary,
            onPrimaryContainer = onSecondary,
            secondary = secondary,
            onSecondary = onSecondary,
            tertiary = tertiary,
            onTertiary = onTertiary,
            background = background,
            onBackground = onBackground,
            surface = surface,
            onSurface = onSurface,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = onSurfaceVariant,
            outline = outline,
            outlineVariant = outlineVariant
        )
    } else {
        darkColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = secondary,
            onPrimaryContainer = onSecondary,
            secondary = secondary,
            onSecondary = onSecondary,
            tertiary = tertiary,
            onTertiary = onTertiary,
            background = background,
            onBackground = onBackground,
            surface = surface,
            onSurface = onSurface,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = onSurfaceVariant,
            outline = outline,
            outlineVariant = outlineVariant
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
