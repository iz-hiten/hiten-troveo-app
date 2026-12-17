package com.example.myapplication_2

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp

// ---------- COLOURS, measured from the Figma design ----------
val PageBg = Color(0xFFF6F7F6)
val FooterBg = Color(0xFFF5F7F1)
val CardGrey = Color(0xFFEEECEB)
val Ink = Color(0xFF212322)
val InkSoft = Color(0xFF515557)
val Muted = Color(0xFF7F7F7F)
val Yellow = Color(0xFFFFC300)
val Blue = Color(0xFF0063BE)
val HackBlue = Color(0xFF104088)
val Green = Color(0xFF2A9681)
val Urgent = Color(0xFFF1511B)

// ---------- FONTS ----------
val Poppins = FontFamily(
    Font(R.font.poppins_400, FontWeight.Normal),
    Font(R.font.poppins_500, FontWeight.Medium),
    Font(R.font.poppins_600, FontWeight.SemiBold),
)
val Inter = FontFamily(
    Font(R.font.inter_300, FontWeight.Light),
    Font(R.font.inter_400, FontWeight.Normal),
    Font(R.font.inter_500, FontWeight.Medium),
    Font(R.font.inter_600, FontWeight.SemiBold),
    Font(R.font.inter_700, FontWeight.Bold),
)

/** One text helper for the whole app. `line` is the exact line height from Figma. */
@Composable
fun Label(
    text: String, size: Int, line: Int, modifier: Modifier = Modifier,
    weight: FontWeight = FontWeight.Medium, color: Color = Ink, font: FontFamily = Inter,
    align: TextAlign = TextAlign.Start, maxLines: Int = Int.MAX_VALUE, spacing: Float = 0f,
) = Text(
    text, modifier, maxLines = maxLines, softWrap = maxLines > 1,
    style = TextStyle(
        color = color, fontSize = size.sp, lineHeight = line.sp, fontFamily = font, fontWeight = weight,
        textAlign = align, letterSpacing = spacing.sp,
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
    ),
)
