package dev.alsatianconsulting.traphouse.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import dev.alsatianconsulting.traphouse.R

// Northwest Bold — the Alsatian Consulting product wordmark face.
// Used for the "TRAPHOUSE" title on the launch screen; not for body copy.
val NorthwestFamily = FontFamily(
    Font(R.font.northwest_bold, FontWeight.Bold)
)

val TrapHouseTypography = Typography(
    displayMedium = TextStyle(
        fontFamily = NorthwestFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        letterSpacing = 0.06.em,
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        letterSpacing = 0.em,
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        letterSpacing = 0.em,
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        letterSpacing = 0.04.em,
    ),
)
