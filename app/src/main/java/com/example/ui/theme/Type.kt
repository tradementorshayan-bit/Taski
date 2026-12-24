package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

/**
 * Authentic multi-weight Persian & bilingual typeface system (SIL Open Font License 1.1).
 * Verified full Persian/Arabic glyph coverage (پ چ ژ گ ک ی ۰-۹ ، ؛ ؟ « » ZWNJ) + Latin/digits:
 * - Estedad (SemiBold 600, Bold 700, ExtraBold 800): razor-sharp contemporary display & heading family.
 * - Vazirmatn (Regular 400, Medium 500, SemiBold 600, Bold 700, ExtraBold 800): industry-standard Persian UI & body family.
 */
val EstedadHeadingFamily = FontFamily(
  Font(R.font.estedad_semibold, FontWeight.Normal),
  Font(R.font.estedad_semibold, FontWeight.Medium),
  Font(R.font.estedad_semibold, FontWeight.SemiBold),
  Font(R.font.estedad_bold, FontWeight.Bold),
  Font(R.font.estedad_extrabold, FontWeight.ExtraBold),
)

val VazirmatnUiFamily = FontFamily(
  Font(R.font.vazirmatn_regular, FontWeight.Normal),
  Font(R.font.vazirmatn_medium, FontWeight.Medium),
  Font(R.font.vazirmatn_semibold, FontWeight.SemiBold),
  Font(R.font.vazirmatn_bold, FontWeight.Bold),
  Font(R.font.vazirmatn_extrabold, FontWeight.ExtraBold),
)

val TaskyarTypography =
  Typography(
    displayLarge =
      TextStyle(
        fontFamily = EstedadHeadingFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.4).sp,
        fontFeatureSettings = "tnum",
      ),
    displayMedium =
      TextStyle(
        fontFamily = EstedadHeadingFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.3).sp,
        fontFeatureSettings = "tnum",
      ),
    // Hero figures & primary mastheads
    displaySmall =
      TextStyle(
        fontFamily = EstedadHeadingFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 23.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.2).sp,
        fontFeatureSettings = "tnum",
      ),
    headlineLarge =
      TextStyle(
        fontFamily = EstedadHeadingFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 29.sp,
        letterSpacing = (-0.15).sp,
        fontFeatureSettings = "tnum",
      ),
    headlineMedium =
      TextStyle(
        fontFamily = EstedadHeadingFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.1).sp,
      ),
    headlineSmall =
      TextStyle(
        fontFamily = EstedadHeadingFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        fontFeatureSettings = "tnum",
      ),
    titleLarge =
      TextStyle(
        fontFamily = EstedadHeadingFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.5.sp,
        lineHeight = 23.sp,
      ),
    titleMedium =
      TextStyle(
        fontFamily = VazirmatnUiFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.5.sp,
        lineHeight = 22.sp,
      ),
    titleSmall =
      TextStyle(
        fontFamily = VazirmatnUiFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.5.sp,
        lineHeight = 20.sp,
      ),
    // Balanced Persian editorial body rhythm
    bodyLarge =
      TextStyle(
        fontFamily = VazirmatnUiFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 26.sp,
      ),
    bodyMedium =
      TextStyle(
        fontFamily = VazirmatnUiFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 23.sp,
      ),
    bodySmall =
      TextStyle(
        fontFamily = VazirmatnUiFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 20.sp,
      ),
    // Crisp UI controls, buttons, badges & tabular numerals
    labelLarge =
      TextStyle(
        fontFamily = VazirmatnUiFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.5.sp,
        lineHeight = 20.sp,
        fontFeatureSettings = "tnum",
      ),
    labelMedium =
      TextStyle(
        fontFamily = VazirmatnUiFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        fontFeatureSettings = "tnum",
      ),
    labelSmall =
      TextStyle(
        fontFamily = VazirmatnUiFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        fontFeatureSettings = "tnum",
      ),
  )
