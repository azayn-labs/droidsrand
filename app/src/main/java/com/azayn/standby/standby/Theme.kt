@file:OptIn(ExperimentalTextApi::class)

package com.azayn.standby.standby

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.azayn.standby.R

/** Every colour a clock or widget may use, so night mode swaps them all at once. */
data class StandbyColors(
    val isNight: Boolean,
    val primary: Color,
    val secondary: Color,
    val faint: Color,
    val accent: Color,
    val onAccent: Color,
    val secondHand: Color,
    val highlight: Color,
)

val DayColors = StandbyColors(
    isNight = false,
    primary = Color.White,
    secondary = Color(0xFF98989D),
    faint = Color(0xFF6C6C70),
    accent = Color(0xFFFF3B30),
    onAccent = Color.White,
    secondHand = Color(0xFFFF9F0A),
    highlight = Color(0xFFE5A93B),
)

/** One red at a few strengths, not a tint over the day colours. */
val NightColors = StandbyColors(
    isNight = true,
    primary = Color(0xFFFF1A10),
    secondary = Color(0xFF9C0F09),
    faint = Color(0xFF5E0905),
    accent = Color(0xFFFF1A10),
    onAccent = Color.Black,
    secondHand = Color(0xFFB0120B),
    highlight = Color(0xFFFF1A10),
)

private fun inter(weight: FontWeight) = Font(
    resId = R.font.inter,
    weight = weight,
    variationSettings = FontVariation.Settings(
        FontVariation.weight(weight.weight),
        // Inter's "opsz" axis: 32 is the tighter display cut, right for text this large.
        FontVariation.Setting("opsz", 32f),
    ),
)

val Inter = FontFamily(inter(FontWeight.Medium), inter(FontWeight.SemiBold))
val Condensed = FontFamily(Font(R.font.bebas_neue))
