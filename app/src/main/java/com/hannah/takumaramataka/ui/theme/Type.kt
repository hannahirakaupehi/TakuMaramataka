package com.hannah.takumaramataka.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.hannah.takumaramataka.R

// Define Calibri font family
val Calibri = FontFamily(
    Font(R.font.calibril, FontWeight.Light),
    Font(R.font.calibrili, FontWeight.Light, style = androidx.compose.ui.text.font.FontStyle.Italic),
    Font(R.font.calibrib, FontWeight.Bold),
    Font(R.font.calibriz, FontWeight.Bold, style = androidx.compose.ui.text.font.FontStyle.Italic)
)

// Apply Calibri to Material Typography
val Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = Calibri,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = Calibri,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp
    ),
    titleLarge = TextStyle(
        fontFamily = Calibri,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = Calibri,
        fontWeight = FontWeight.Light,
        fontSize = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = Calibri,
        fontWeight = FontWeight.Light,
        fontSize = 12.sp
    )
)