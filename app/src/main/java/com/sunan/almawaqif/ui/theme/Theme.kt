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
  primary = Color(0xFF166546),
  onPrimary = Color(0xFFFFFFFF),
  primaryContainer = Color(0xFFD6EFE3),
  onPrimaryContainer = Color(0xFF0B3D29),
  secondary = Color(0xFF9C7228),
  onSecondary = Color(0xFFFFFFFF),
  secondaryContainer = Color(0xFFF7EBD3),
  onSecondaryContainer = Color(0xFF4A330A),
  tertiary = Color(0xFF2D6A6E),
  onTertiary = Color(0xFFFFFFFF),
  tertiaryContainer = Color(0xFFD8EFF0),
  onTertiaryContainer = Color(0xFF0F383B),
  background = Color(0xFFFAF7F2),
  onBackground = Color(0xFF1A221E),
  surface = Color(0xFFFFFFFF),
  onSurface = Color(0xFF1A221E),
  surfaceVariant = Color(0xFFF1ECE3),
  onSurfaceVariant = Color(0xFF525E58),
  surfaceContainerLow = Color(0xFFF5F1EA),
  surfaceContainer = Color(0xFFEEE8DE),
  surfaceContainerHigh = Color(0xFFE7E0D4),
  outline = Color(0xFF8C857A),
  outlineVariant = Color(0xFFE0D9CE),
  error = Color(0xFFB3261E),
  onError = Color(0xFFFFFFFF),
)

private val DarkColors = darkColorScheme(
  primary = Color(0xFF63D09F),
  onPrimary = Color(0xFF082E1E),
  primaryContainer = Color(0xFF1B4734),
  onPrimaryContainer = Color(0xFFBCEAD2),
  secondary = Color(0xFFE2B96F),
  onSecondary = Color(0xFF3E2C0B),
  secondaryContainer = Color(0xFF3B2E17),
  onSecondaryContainer = Color(0xFFF8DFB0),
  tertiary = Color(0xFF7FD0D4),
  onTertiary = Color(0xFF0B3336),
  tertiaryContainer = Color(0xFF1D4649),
  onTertiaryContainer = Color(0xFFC3ECEE),
  background = Color(0xFF0F1613),
  onBackground = Color(0xFFEDF2EF),
  surface = Color(0xFF17211C),
  onSurface = Color(0xFFEDF2EF),
  surfaceVariant = Color(0xFF1F2D26),
  onSurfaceVariant = Color(0xFFA8B7AF),
  surfaceContainerLow = Color(0xFF141D18),
  surfaceContainer = Color(0xFF1B2721),
  surfaceContainerHigh = Color(0xFF23322A),
  outline = Color(0xFF6B7B73),
  outlineVariant = Color(0xFF283730),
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
