package com.sunan.almawaqif.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.sunan.almawaqif.model.FontSizeTier

private val LightColors = lightColorScheme(
  primary = Color(0xFF14534C),
  onPrimary = Color(0xFFFFFFFF),
  primaryContainer = Color(0xFFD5EBE6),
  onPrimaryContainer = Color(0xFF0C3B36),
  secondary = Color(0xFFC78928),
  onSecondary = Color(0xFFFFFFFF),
  secondaryContainer = Color(0xFFEAF2F0),
  onSecondaryContainer = Color(0xFF11221F),
  tertiary = Color(0xFF1E6E68),
  onTertiary = Color(0xFFFFFFFF),
  tertiaryContainer = Color(0xFFD8F0ED),
  onTertiaryContainer = Color(0xFF0D3835),
  background = Color(0xFFF3F7F6),
  onBackground = Color(0xFF11221F),
  surface = Color(0xFFFFFFFF),
  onSurface = Color(0xFF11221F),
  surfaceVariant = Color(0xFFEAF2F0),
  onSurfaceVariant = Color(0xFF566B67),
  surfaceContainerLow = Color(0xFFF7FAFA),
  surfaceContainer = Color(0xFFEAF2F0),
  surfaceContainerHigh = Color(0xFFDCE8E5),
  outline = Color(0xFF7D918C),
  outlineVariant = Color(0xFFDCE6E3),
  error = Color(0xFFB3261E),
  onError = Color(0xFFFFFFFF),
)

private val DarkColors = darkColorScheme(
  primary = Color(0xFF4ED49A),
  onPrimary = Color(0xFF06291B),
  primaryContainer = Color(0xFF143B2C),
  onPrimaryContainer = Color(0xFFB8F2D6),
  secondary = Color(0xFFE7C078),
  onSecondary = Color(0xFF3A2808),
  secondaryContainer = Color(0xFF28241C),
  onSecondaryContainer = Color(0xFFF5DFB2),
  tertiary = Color(0xFF72CFD4),
  onTertiary = Color(0xFF0A2E30),
  tertiaryContainer = Color(0xFF16383B),
  onTertiaryContainer = Color(0xFFC2ECEE),
  background = Color(0xFF0B1117),
  onBackground = Color(0xFFF1F5F3),
  surface = Color(0xFF131C24),
  onSurface = Color(0xFFF1F5F3),
  surfaceVariant = Color(0xFF1A2630),
  onSurfaceVariant = Color(0xFF9FB0BA),
  surfaceContainerLow = Color(0xFF111921),
  surfaceContainer = Color(0xFF17222B),
  surfaceContainerHigh = Color(0xFF1E2B36),
  outline = Color(0xFF566873),
  outlineVariant = Color(0xFF23313D),
  error = Color(0xFFF2B8B5),
  onError = Color(0xFF601410),
)

private fun buildArabicTypography(scale: Float): Typography {
  val s = scale
  return Typography(
    headlineSmall = TextStyle(
      fontWeight = FontWeight.Bold,
      fontSize = (22 * s).sp,
      lineHeight = (34 * s).sp,
    ),
    titleLarge = TextStyle(
      fontWeight = FontWeight.Bold,
      fontSize = (20 * s).sp,
      lineHeight = (30 * s).sp,
    ),
    titleMedium = TextStyle(
      fontWeight = FontWeight.SemiBold,
      fontSize = (17 * s).sp,
      lineHeight = (26 * s).sp,
    ),
    titleSmall = TextStyle(
      fontWeight = FontWeight.SemiBold,
      fontSize = (14 * s).sp,
      lineHeight = (22 * s).sp,
    ),
    bodyLarge = TextStyle(
      fontWeight = FontWeight.Normal,
      fontSize = (19 * s).sp,
      lineHeight = (36 * s).sp,
    ),
    bodyMedium = TextStyle(
      fontWeight = FontWeight.Normal,
      fontSize = (15 * s).sp,
      lineHeight = (25 * s).sp,
    ),
    bodySmall = TextStyle(
      fontWeight = FontWeight.Normal,
      fontSize = (13 * s).sp,
      lineHeight = (20 * s).sp,
    ),
    labelLarge = TextStyle(
      fontWeight = FontWeight.SemiBold,
      fontSize = (14 * s).sp,
      lineHeight = (20 * s).sp,
    ),
    labelMedium = TextStyle(
      fontWeight = FontWeight.Medium,
      fontSize = (12 * s).sp,
      lineHeight = (16 * s).sp,
    ),
  )
}

@Composable
fun SunanTheme(
  darkTheme: Boolean,
  fontSizeTier: FontSizeTier,
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = if (darkTheme) DarkColors else LightColors,
    typography = buildArabicTypography(fontSizeTier.scale),
    content = content,
  )
}
