package com.herbalrecipe.herbrec.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp

val SplashTitleStyle = TextStyle(
    color = White,
    fontSize = 60.sp,
    fontWeight = FontWeight.ExtraBold,
    fontStyle = FontStyle.Italic,
    fontFamily = FontFamily.Serif,
    textAlign = TextAlign.Center
)

// Set of Material typography styles to start with
val Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )
)
