

package com.pschat.pschatapp.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.pschat.pschatapp.R

val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs,
)

val MontserratFont = GoogleFont(name = "Montserrat")
val KarlaFont = GoogleFont(name = "Karla")

val MontserratFontFamily = FontFamily(
    Font(googleFont = MontserratFont, fontProvider = provider),
    Font(resId = R.font.montserrat_regular),
    Font(googleFont = MontserratFont, fontProvider = provider, weight = FontWeight.Light),
    Font(resId = R.font.montserrat_light, weight = FontWeight.Light),
    Font(googleFont = MontserratFont, fontProvider = provider, weight = FontWeight.Medium),
    Font(resId = R.font.montserrat_medium, weight = FontWeight.Medium),
    Font(googleFont = MontserratFont, fontProvider = provider, weight = FontWeight.SemiBold),
    Font(resId = R.font.montserrat_semibold, weight = FontWeight.SemiBold),
)

val KarlaFontFamily = FontFamily(
    Font(googleFont = KarlaFont, fontProvider = provider),
    Font(resId = R.font.karla_regular),
    Font(googleFont = KarlaFont, fontProvider = provider, weight = FontWeight.Bold),
    Font(resId = R.font.karla_bold, weight = FontWeight.Bold),
)

// Enhanced typography for Material 3 expressive design
val JetchatTypography = Typography(
    // Display styles with more expressive characteristics
    displayLarge = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.Light,
        fontSize = 57.sp,
        lineHeight = 64.sp,
        letterSpacing = (-0.25).sp,
    ),
    displayMedium = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.Light,
        fontSize = 45.sp,
        lineHeight = 52.sp,
        letterSpacing = 0.sp,
    ),
    displaySmall = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 36.sp,
        lineHeight = 44.sp,
        letterSpacing = 0.sp,
    ),
    // Headline styles with enhanced visual hierarchy
    headlineLarge = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = 0.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        letterSpacing = 0.sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.sp,
    ),
    // Title styles with improved readability
    titleLarge = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = KarlaFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
    ),
    // Body styles with enhanced readability for chat messages
    bodyLarge = TextStyle(
        fontFamily = KarlaFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = KarlaFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp,
    ),
    // Label styles with improved clarity for UI elements
    labelLarge = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = MontserratFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp,
    ),
)

// Extension function to get typography with expressive scaling
@Composable
fun getExpressiveTypography(): Typography {
    val expressiveEffects = LocalExpressiveEffects.current
    val scale = if (expressiveEffects.cornerRadiusScale > 1.0f) 1.05f else 1.0f
    
    return Typography(
        displayLarge = JetchatTypography.displayLarge.copy(
            fontSize = JetchatTypography.displayLarge.fontSize * scale
        ),
        displayMedium = JetchatTypography.displayMedium.copy(
            fontSize = JetchatTypography.displayMedium.fontSize * scale
        ),
        displaySmall = JetchatTypography.displaySmall.copy(
            fontSize = JetchatTypography.displaySmall.fontSize * scale
        ),
        headlineLarge = JetchatTypography.headlineLarge.copy(
            fontSize = JetchatTypography.headlineLarge.fontSize * scale
        ),
        headlineMedium = JetchatTypography.headlineMedium.copy(
            fontSize = JetchatTypography.headlineMedium.fontSize * scale
        ),
        headlineSmall = JetchatTypography.headlineSmall.copy(
            fontSize = JetchatTypography.headlineSmall.fontSize * scale
        ),
        titleLarge = JetchatTypography.titleLarge.copy(
            fontSize = JetchatTypography.titleLarge.fontSize * scale
        ),
        titleMedium = JetchatTypography.titleMedium.copy(
            fontSize = JetchatTypography.titleMedium.fontSize * scale
        ),
        titleSmall = JetchatTypography.titleSmall.copy(
            fontSize = JetchatTypography.titleSmall.fontSize * scale
        ),
        bodyLarge = JetchatTypography.bodyLarge,
        bodyMedium = JetchatTypography.bodyMedium,
        bodySmall = JetchatTypography.bodySmall,
        labelLarge = JetchatTypography.labelLarge,
        labelMedium = JetchatTypography.labelMedium,
        labelSmall = JetchatTypography.labelSmall
    )
}
