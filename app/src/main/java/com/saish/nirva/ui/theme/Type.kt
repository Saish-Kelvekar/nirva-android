package com.saish.nirva.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.sp
import com.saish.nirva.R

@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
private val manrope = FontFamily(
    Font(R.font.manrope, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.manrope, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.manrope, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600)))
)

private fun style(size: Int, height: Int, weight: FontWeight) =
    TextStyle(fontFamily = manrope, fontWeight = weight, fontSize = size.sp, lineHeight = height.sp)

val Typography = Typography(
    displaySmall = style(46, 54, FontWeight.Medium),
    headlineSmall = style(25, 34, FontWeight.SemiBold),
    titleLarge = style(24, 30, FontWeight.Medium),
    titleMedium = style(16, 22, FontWeight.SemiBold),
    bodyLarge = style(16, 26, FontWeight.Normal),
    bodyMedium = style(14, 21, FontWeight.Normal),
    labelLarge = style(14, 20, FontWeight.Medium),
    labelMedium = style(12, 18, FontWeight.Medium),
    labelSmall = style(11, 16, FontWeight.Medium)
)
