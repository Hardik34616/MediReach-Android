package com.example.medireach.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.sp
import com.example.medireach.R

@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
private fun manrope(weight: FontWeight) = Font(
    R.font.manrope, weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))
)

val Manrope = FontFamily(
    manrope(FontWeight.Normal), manrope(FontWeight.Medium), manrope(FontWeight.SemiBold),
    manrope(FontWeight.Bold), manrope(FontWeight.ExtraBold)
)

private fun style(size: Int, height: Int, weight: FontWeight = FontWeight.Normal) =
    TextStyle(fontFamily = Manrope, fontSize = size.sp, lineHeight = height.sp, fontWeight = weight)

val Typography = Typography(
    headlineSmall = style(26, 32, FontWeight.ExtraBold),
    bodyLarge = style(16, 23),
    bodyMedium = style(14, 21),
    bodySmall = style(12, 17),
    titleLarge = style(24, 30, FontWeight.Bold),
    titleMedium = style(18, 24, FontWeight.Bold),
    labelLarge = style(15, 21, FontWeight.SemiBold),
    labelMedium = style(13, 19, FontWeight.SemiBold)
)
