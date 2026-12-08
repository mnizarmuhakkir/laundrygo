package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = LaundryBluePrimary,
    onPrimary = Color.White,
    primaryContainer = LaundryBlueDark,
    onPrimaryContainer = Color.White,
    secondary = LaundryAqua,
    onSecondary = Color.White,
    tertiary = LaundryMint,
    onTertiary = Color.White,
    background = BackgroundDark,
    surface = SurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onBackground = Color(0xFFF1F5F9),
    onSurface = Color(0xFFF1F5F9),
  )

private val LightColorScheme =
  lightColorScheme(
    primary = LaundryBluePrimary,
    onPrimary = Color.White,
    primaryContainer = LaundryBlueContainer,
    onPrimaryContainer = LaundryOnBlueContainer,
    secondary = LaundryAqua,
    onSecondary = Color.White,
    secondaryContainer = LaundryAquaContainer,
    onSecondaryContainer = LaundryOnAquaContainer,
    tertiary = LaundryMint,
    onTertiary = Color.White,
    tertiaryContainer = LaundryMintContainer,
    background = BackgroundLight,
    surface = SurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    outline = BorderLight,
  )

@Composable
fun LaundryGoTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // For branded identity, default to false so user gets LaundryGo's clean blue brand colors
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
