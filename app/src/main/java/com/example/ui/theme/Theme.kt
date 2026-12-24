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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

@Immutable
data class TaskyarSemanticColors(
  val navyHero: Color,
  val navyHeroDeep: Color,
  val navyHeroMid: Color,
  // Primary interactive accent (refined Steel Cobalt / Sapphire)
  val tealAccent: Color,
  val tealGlow: Color,
  val tealText: Color,
  val tealContainer: Color,
  val tealBorder: Color,
  // Dedicated restrained semantic success/verified/confirmed green
  val successAccent: Color,
  val successText: Color,
  val successContainer: Color,
  val successBorder: Color,
  // Warning / pending amber
  val amberAccent: Color,
  val amberInk: Color,
  val amberContainer: Color,
  val amberBorder: Color,
  // Destructive / danger coral
  val coralAccent: Color,
  val coralContainer: Color,
  val coralBorder: Color,
  // Cool slate info
  val blueInfo: Color,
  val blueContainer: Color,
  val blueBorder: Color,
  // Surfaces, hairlines & inks
  val surfaceElevated: Color,
  val cardBorder: Color,
  val hairline: Color,
  val surfaceAlt: Color,
  val mutedInk: Color,
  val shadowTint: Color,
  val isDark: Boolean,
)

private val LightSemanticColors =
  TaskyarSemanticColors(
    navyHero = TaskyarMidnight,
    navyHeroDeep = TaskyarMidnightDeep,
    navyHeroMid = TaskyarMidnightMid,
    tealAccent = TaskyarCobalt,
    tealGlow = TaskyarCobaltGlow,
    tealText = TaskyarCobaltDeep,
    tealContainer = TaskyarCobaltContainer,
    tealBorder = TaskyarCobaltBorder,
    successAccent = TaskyarSuccess,
    successText = TaskyarSuccessInk,
    successContainer = TaskyarSuccessContainer,
    successBorder = TaskyarSuccessBorder,
    amberAccent = TaskyarAmber,
    amberInk = TaskyarAmberInk,
    amberContainer = TaskyarAmberContainer,
    amberBorder = TaskyarAmberBorder,
    coralAccent = TaskyarCoral,
    coralContainer = TaskyarCoralContainer,
    coralBorder = TaskyarCoralBorder,
    blueInfo = TaskyarSlateInfo,
    blueContainer = TaskyarSlateInfoContainer,
    blueBorder = TaskyarSlateInfoBorder,
    surfaceElevated = TaskyarPaperElevated,
    cardBorder = TaskyarRuleStrong,
    hairline = TaskyarRule,
    surfaceAlt = TaskyarSandSurface,
    mutedInk = TaskyarInkMuted,
    shadowTint = Color(0x120F172A),
    isDark = false,
  )

private val DarkSemanticColors =
  TaskyarSemanticColors(
    navyHero = TaskyarMidnightSoft,
    navyHeroDeep = TaskyarMidnightDeep,
    navyHeroMid = TaskyarMidnightMid,
    tealAccent = TaskyarCobaltBright,
    tealGlow = TaskyarCobaltGlow,
    tealText = TaskyarCobaltGlow,
    tealContainer = TaskyarDarkCobaltContainer,
    tealBorder = Color(0xFF25457A),
    successAccent = TaskyarSuccessBright,
    successText = Color(0xFF5EEAD4),
    successContainer = TaskyarDarkSuccessContainer,
    successBorder = Color(0xFF1F544E),
    amberAccent = Color(0xFFF59E0B),
    amberInk = Color(0xFFFCD34D),
    amberContainer = TaskyarDarkAmberContainer,
    amberBorder = Color(0xFF5C4118),
    coralAccent = Color(0xFFF87171),
    coralContainer = TaskyarDarkCoralContainer,
    coralBorder = Color(0xFF632B2E),
    blueInfo = Color(0xFFCBD5E1),
    blueContainer = TaskyarDarkSlateContainer,
    blueBorder = Color(0xFF334155),
    surfaceElevated = TaskyarObsidianElevated,
    cardBorder = TaskyarObsidianRuleStrong,
    hairline = TaskyarObsidianRule,
    surfaceAlt = TaskyarObsidianSunken,
    mutedInk = TaskyarObsidianInkMuted,
    shadowTint = Color(0x40000000),
    isDark = true,
  )

val LocalTaskyarColors = staticCompositionLocalOf { LightSemanticColors }

private val LightColorScheme =
  lightColorScheme(
    primary = TaskyarCobalt,
    onPrimary = Color.White,
    primaryContainer = TaskyarCobaltContainer,
    onPrimaryContainer = TaskyarMidnight,
    secondary = TaskyarMidnight,
    onSecondary = Color.White,
    secondaryContainer = TaskyarSandSurface,
    onSecondaryContainer = TaskyarMidnight,
    tertiary = TaskyarAmber,
    onTertiary = Color.White,
    tertiaryContainer = TaskyarAmberContainer,
    onTertiaryContainer = TaskyarAmberInk,
    background = TaskyarIvoryCanvas,
    onBackground = TaskyarInk,
    surface = TaskyarPaperSurface,
    onSurface = TaskyarInk,
    surfaceVariant = TaskyarSandSurface,
    onSurfaceVariant = TaskyarInkSecondary,
    outline = TaskyarRuleStrong,
    outlineVariant = TaskyarRule,
    error = TaskyarCoral,
    onError = Color.White,
    errorContainer = TaskyarCoralContainer,
    onErrorContainer = TaskyarCoral,
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = TaskyarCobaltBright,
    onPrimary = TaskyarMidnightDeep,
    primaryContainer = TaskyarDarkCobaltContainer,
    onPrimaryContainer = TaskyarObsidianInk,
    secondary = TaskyarObsidianInk,
    onSecondary = TaskyarMidnightDeep,
    secondaryContainer = TaskyarObsidianSunken,
    onSecondaryContainer = TaskyarObsidianInk,
    tertiary = Color(0xFFF59E0B),
    onTertiary = TaskyarMidnightDeep,
    tertiaryContainer = TaskyarDarkAmberContainer,
    onTertiaryContainer = Color(0xFFFCD34D),
    background = TaskyarObsidianCanvas,
    onBackground = TaskyarObsidianInk,
    surface = TaskyarObsidianSurface,
    onSurface = TaskyarObsidianInk,
    surfaceVariant = TaskyarObsidianSunken,
    onSurfaceVariant = TaskyarObsidianInkSecondary,
    outline = TaskyarObsidianRuleStrong,
    outlineVariant = TaskyarObsidianRule,
    error = Color(0xFFF87171),
    onError = TaskyarMidnightDeep,
    errorContainer = TaskyarDarkCoralContainer,
    onErrorContainer = Color(0xFFFECACA),
  )

val TaskyarShapes =
  Shapes(
    small = RoundedCornerShape(TaskyarRadius.sm),
    medium = RoundedCornerShape(TaskyarRadius.md),
    large = RoundedCornerShape(TaskyarRadius.lg),
  )

val TaskyarNavyDeep = TaskyarMidnightDeep

@Composable
fun TaskyarTheme(
  darkTheme: Boolean,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

  CompositionLocalProvider(
    LocalLayoutDirection provides LayoutDirection.Rtl,
    LocalTaskyarColors provides semanticColors,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = TaskyarTypography,
      shapes = TaskyarShapes,
      content = content,
    )
  }
}

object TaskyarColors {
  val current: TaskyarSemanticColors
    @Composable get() = LocalTaskyarColors.current
}
