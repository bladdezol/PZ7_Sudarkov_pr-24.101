package com.sudarkov.pz7.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import com.sudarkov.pz7.R

private val LightColors = lightColorScheme(
    primary = Color(0xFFF36B3F), secondary = Color(0xFF1C9A8A), tertiary = Color(0xFF5B78C7),
    background = Color(0xFFF5F7FA), surface = Color(0xFFFFFFFF),
    onPrimary = Color.White, onBackground = Color(0xFF172334), onSurface = Color(0xFF172334)
)
private val DarkColors = darkColorScheme(
    primary = Color(0xFFFF8A65), secondary = Color(0xFF70D5C4), tertiary = Color(0xFF9DB4FF),
    background = Color(0xFF101B2A), surface = Color(0xFF1B293B),
    onPrimary = Color(0xFF24120C), onBackground = Color(0xFFF2F5F8), onSurface = Color(0xFFF2F5F8)
)
private val SportFont = FontFamily(Font(R.font.sport_sans, FontWeight.Normal))
private val SportTypography = Typography(
    headlineLarge = TextStyle(fontFamily = SportFont, fontWeight = FontWeight.Bold, fontSize = 30.sp),
    headlineMedium = TextStyle(fontFamily = SportFont, fontWeight = FontWeight.Bold, fontSize = 24.sp),
    titleLarge = TextStyle(fontFamily = SportFont, fontWeight = FontWeight.SemiBold, fontSize = 20.sp),
    bodyLarge = TextStyle(fontFamily = SportFont, fontSize = 16.sp),
    bodyMedium = TextStyle(fontFamily = SportFont, fontSize = 14.sp),
    labelLarge = TextStyle(fontFamily = SportFont, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
)

@Composable
fun SportLifeTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) DarkColors else LightColors, typography = SportTypography, content = content)
}
