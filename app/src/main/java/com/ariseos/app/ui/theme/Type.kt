package com.ariseos.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val AriseMono = FontFamily.Monospace
val AriseSans = FontFamily.SansSerif

val AriseTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = AriseMono,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 36.sp,
        letterSpacing = 1.2.sp,
        color = AriseColors.TextPrimary
    ),
    headlineSmall = TextStyle(
        fontFamily = AriseSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.2).sp,
        color = AriseColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = AriseSans,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        color = AriseColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = AriseSans,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = AriseColors.TextPrimary
    ),
    bodySmall = TextStyle(
        fontFamily = AriseSans,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = AriseColors.TextSecondary
    ),
    labelMedium = TextStyle(
        fontFamily = AriseMono,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.8.sp,
        color = AriseColors.TextSecondary
    ),
    labelSmall = TextStyle(
        fontFamily = AriseMono,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 12.sp,
        letterSpacing = 0.8.sp,
        color = AriseColors.TextSecondary
    )
)
