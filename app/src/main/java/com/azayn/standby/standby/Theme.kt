@file:OptIn(ExperimentalTextApi::class)

package com.azayn.standby.standby

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.azayn.standby.R

/** Every colour a clock or widget may use, so night mode can swap them all at once. */
data class StandbyColors(
    val primary: Color,
    val secondary: Color,
    val faint: Color,
    val accent: Color,
    val onAccent: Color,
    val secondHand: Color,
)

val DayColors = StandbyColors(
    primary = Color.White,
    secondary = Color(0xFF98989D),
    faint = Color(0xFF6C6C70),
    accent = Color(0xFFFF3B30),
    onAccent = Color.White,
    secondHand = Color(0xFFFF9F0A),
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
