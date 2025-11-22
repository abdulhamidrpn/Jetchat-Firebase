

package com.pschat.pschatapp.theme

import android.annotation.SuppressLint
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

// Define expressive UI values
@Immutable
data class ExpressiveEffects(
    val shimmerEffect: Boolean = true,
    val animatedColorTransition: Boolean = true,
    val elevationScale: Float = 1.2f,
    val cornerRadiusScale: Float = 1.15f
)

// Create a composition local for expressive effects
val LocalExpressiveEffects = staticCompositionLocalOf { ExpressiveEffects() }

// Enhanced dark color scheme with more vibrant colors for expressive design
val JetchatDarkColorScheme = darkColorScheme(
    primary = Blue70,
    onPrimary = Blue10,
    primaryContainer = Blue30,
    onPrimaryContainer = Blue95,
    inversePrimary = Blue40,
    secondary = DarkBlue70,
    onSecondary = DarkBlue10,
    secondaryContainer = DarkBlue30,
    onSecondaryContainer = DarkBlue95,
    tertiary = Yellow70,
    onTertiary = Yellow10,
    tertiaryContainer = Yellow30,
    onTertiaryContainer = Yellow95,
    error = Red70,
    onError = Red10,
    errorContainer = Red30,
    onErrorContainer = Red95,
    background = Grey10,
    onBackground = Grey90,
    surface = Grey10,
    onSurface = Grey90,
    surfaceTint = Blue70,
    inverseSurface = Grey90,
    inverseOnSurface = Grey10,
    surfaceVariant = Grey20,
    onSurfaceVariant = Grey80,
    outline = Grey60,
    // Additional surface colors for expressive design
    surfaceBright = Grey20,
    surfaceContainer = Grey20,
    surfaceContainerHigh = Grey30,
    surfaceContainerHighest = Grey40,
    surfaceContainerLow = Grey20,
    surfaceContainerLowest = Grey10,
    surfaceDim = Grey10
)

// Enhanced light color scheme with more vibrant colors for expressive design
val JetchatLightColorScheme = lightColorScheme(
    primary = Blue50,
    onPrimary = Color.White,
    primaryContainer = Blue90,
    onPrimaryContainer = Blue10,
    inversePrimary = Blue80,
    secondary = DarkBlue50,
    onSecondary = Color.White,
    secondaryContainer = DarkBlue90,
    onSecondaryContainer = DarkBlue10,
    tertiary = Yellow50,
    onTertiary = Color.White,
    tertiaryContainer = Yellow90,
    onTertiaryContainer = Yellow10,
    error = Red50,
    onError = Color.White,
    errorContainer = Red90,
    onErrorContainer = Red10,
    background = Grey99,
    onBackground = Grey10,
    surface = Grey99,
    onSurface = Grey10,
    surfaceTint = Blue50,
    inverseSurface = Grey20,
    inverseOnSurface = Grey95,
    surfaceVariant = Grey95,
    onSurfaceVariant = Grey30,
    outline = Grey50,
    // Additional surface colors for expressive design
    surfaceBright = Color.White,
    surfaceContainer = Grey95,
    surfaceContainerHigh = Grey90,
    surfaceContainerHighest = Grey80,
    surfaceContainerLow = Grey95,
    surfaceContainerLowest = Grey99,
    surfaceDim = Grey90
)

// Define expressive shapes
val ExpressiveShapes = Shapes(
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(4.dp),
    small = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(32.dp)
)

@SuppressLint("NewApi")
@Composable
fun JetchatTheme(
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    isDynamicColor: Boolean = true,
    isExpressiveDesign: Boolean = true,
    content: @Composable () -> Unit
) {
    val dynamicColor = isDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    
    // Determine color scheme based on theme and dynamic color settings
    val colorScheme = when {
        dynamicColor && isDarkTheme -> {
            dynamicDarkColorScheme(LocalContext.current)
        }
        dynamicColor && !isDarkTheme -> {
            dynamicLightColorScheme(LocalContext.current)
        }
        isDarkTheme -> JetchatDarkColorScheme
        else -> JetchatLightColorScheme
    }
    
    // Create expressive effects configuration
    val expressiveEffects = ExpressiveEffects(
        shimmerEffect = isExpressiveDesign,
        animatedColorTransition = isExpressiveDesign,
        elevationScale = if (isExpressiveDesign) 1.2f else 1.0f,
        cornerRadiusScale = if (isExpressiveDesign) 1.15f else 1.0f
    )
    
    // Provide the expressive effects through composition local
    CompositionLocalProvider(
        LocalExpressiveEffects provides expressiveEffects
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = if (isExpressiveDesign) getExpressiveTypography() else JetchatTypography,
            shapes = ExpressiveShapes,
            content = content
        )
    }
}
