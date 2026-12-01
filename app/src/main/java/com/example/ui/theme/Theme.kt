package com.example.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

val IosShapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(14.dp),
  large = RoundedCornerShape(18.dp),
  extraLarge = RoundedCornerShape(22.dp)
)

private val DarkColorScheme =
  darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Color(0xFF002E5C),
    primaryContainer = Color(0xFF004880),
    onPrimaryContainer = Color(0xFFD6E3FF),
    secondary = DarkSecondary,
    onSecondary = Color(0xFF253140),
    secondaryContainer = Color(0xFF3B4858),
    onSecondaryContainer = Color(0xFFD7E3F7),
    tertiary = DarkTertiary,
    onTertiary = Color(0xFF3D2846),
    tertiaryContainer = Color(0xFF553F5E),
    onTertiaryContainer = Color(0xFFF8D8FE),
    background = DarkBackground,
    onBackground = Color(0xFFE3E2E6),
    surface = DarkSurface,
    onSurface = Color(0xFFE3E2E6),
    surfaceVariant = DarkAccent,
    onSurfaceVariant = Color(0xFFC4C6D0),
    outline = Color(0xFF8D9199),
    outlineVariant = Color(0xFF43474E),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
  )

private val LightColorScheme =
  lightColorScheme(
    primary = TurfGreenPrimary,
    onPrimary = Color.White,
    primaryContainer = LightTurfGreen,
    onPrimaryContainer = Color(0xFF001D36),
    secondary = TurfGreenSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD7E3F7),
    onSecondaryContainer = Color(0xFF101C2B),
    tertiary = TurfGreenTertiary,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF8D8FE),
    onTertiaryContainer = Color(0xFF271430),
    background = LightBackground,
    onBackground = Color(0xFF1A1C20),
    surface = LightSurface,
    onSurface = Color(0xFF1A1C20),
    surfaceVariant = Color(0xFFE5EAF3),
    onSurfaceVariant = Color(0xFF43474E),
    outline = Color(0xFF73777F),
    outlineVariant = Color(0xFFC3C7CF),
    error = Color(0xFFBA1A1A),
    onError = Color.White
  )

/**
 * Semantic status colors that maintain crisp contrast in both Light and Dark themes.
 */
object MosslThemeColors {
  @Composable
  fun isDark(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.5f

  @Composable
  fun walkover(): Color = if (isDark()) Color(0xFF64B5F6) else Color(0xFF1565C0)

  @Composable
  fun abandoned(): Color = if (isDark()) Color(0xFFF87171) else Color(0xFFD32F2F)

  @Composable
  fun postponed(): Color = if (isDark()) Color(0xFFFFB74D) else Color(0xFFE65100)

  @Composable
  fun noResult(): Color = MaterialTheme.colorScheme.tertiary

  @Composable
  fun destructive(): Color = if (isDark()) Color(0xFFF87171) else Color(0xFFC62828)

  @Composable
  fun gold(): Color = if (isDark()) Color(0xFFFFD54F) else Color(0xFFB45309)

  @Composable
  fun positive(): Color = if (isDark()) Color(0xFF4ADE80) else Color(0xFF1B5E20)

  @Composable
  fun warningText(): Color = if (isDark()) Color(0xFFFFCA28) else Color(0xFFB26A00)
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
  is Activity -> this
  is ContextWrapper -> baseContext.findActivity()
  else -> null
}

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true,
  dynamicColor: Boolean = false, // Keep branded colors consistent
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

  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = view.context.findActivity()?.window
      if (window != null) {
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = !darkTheme
        controller.isAppearanceLightNavigationBars = !darkTheme
      }
    }
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    shapes = IosShapes,
    content = content
  )
}
