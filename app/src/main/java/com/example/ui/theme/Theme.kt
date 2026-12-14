package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SurMusicDarkScheme = darkColorScheme(
  primary = NeonPurple,
  onPrimary = Color.White,
  primaryContainer = ElevatedPurpleSurface,
  onPrimaryContainer = Color(0xFFF3E8FF),
  secondary = NeonCyan,
  onSecondary = VoidPurple,
  secondaryContainer = Color(0xFF0D2B45),
  onSecondaryContainer = Color(0xFFCFFAFE),
  tertiary = VividMagenta,
  onTertiary = Color.White,
  background = VoidPurple,
  onBackground = Color.White,
  surface = DeepNightSurface,
  onSurface = Color.White,
  surfaceVariant = CardPurpleSurface,
  onSurfaceVariant = SoftLavender,
  outline = GlassBorder,
  outlineVariant = Color(0xFF2D1B54),
)

@Composable
fun SurMusicTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = SurMusicDarkScheme,
    typography = SurMusicTypography,
    content = content,
  )
}
