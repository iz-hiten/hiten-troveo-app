package com.example.myapplication_2

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Body = Color(0xFF4A4A4A)
private val GreenToPurple = Brush.horizontalGradient(listOf(Color(0xFF0BD15F), Color(0xFF2A8FA8), Color(0xFF9A5BF5)))
private val YellowToRed = Brush.linearGradient(
    listOf(Color(0xFFFECD50), Color(0xFFF89B4D), Color(0xFFF25E49)), Offset.Zero, Offset(Float.POSITIVE_INFINITY, 200f),
)

@Composable
fun DetailScreen(onBack: () -> Unit) =
    Box(Modifier.fillMaxSize().background(Color.White)) {
        OfferDetails()
        BackButton(onBack, Modifier.statusBarsPadding().padding(start = 12.dp, top = 4.dp))     // stays while the page scrolls
    }

/** White round button with an arrow, at the top left. */
@Composable
private fun BackButton(onClick: () -> Unit, modifier: Modifier) =
    Tip("Back to rewards", modifier) {
        Box(Modifier.size(48.dp).clip(CircleShape).clickable(onClickLabel = "Back to rewards", role = Role.Button, onClick = onClick), Alignment.Center) {
            Canvas(Modifier.size(40.dp).shadow(3.dp, CircleShape).background(Color.White, CircleShape).semantics { contentDescription = "Back" }) {
                val c = size.center; val w = 7.dp.toPx(); val line = 2.dp.toPx()
                drawLine(Ink, Offset(c.x - w, c.y), Offset(c.x + w, c.y), line, StrokeCap.Round)
                drawLine(Ink, Offset(c.x - w, c.y), Offset(c.x - 1.dp.toPx(), c.y - 6.dp.toPx()), line, StrokeCap.Round)
                drawLine(Ink, Offset(c.x - w, c.y), Offset(c.x - 1.dp.toPx(), c.y + 6.dp.toPx()), line, StrokeCap.Round)
            }
        }
    }

@Composable
private fun OfferDetails() =
    Box(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        // BACKGROUND: the gradient
        Box(Modifier.fillMaxWidth().height(135.dp).background(YellowToRed))
        // FOREGROUND: everything else, starting with the logo that overlaps the gradient
        Column(Modifier.fillMaxWidth().padding(top = 83.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Pic(R.drawable.logo_mcd, Modifier.size(104.dp), words = "McDonald's"); Gap(7)
            Label("McDonald’s", 26, 37, weight = FontWeight.SemiBold, font = Poppins)
            Label("Fast Food Chains", 14, 26)
            Label("#Fries #HappyMeal #McFlurry", 14, 17, color = Body, weight = FontWeight.Normal); Gap(17)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Pill { IconLabel(R.drawable.ic_globe, "Online", 12.dp, 5.dp, 14, 18) }
                Pill { IconLabel(R.drawable.ic_place, "In-Store", 12.dp, 3.dp, 14, 18) }
            }
            Gap(17)
            Label("Mobile Order & Pay", 20, 30, font = Poppins); Gap(5)
            Label("Spend \$15 or more, earn \$5 back, up to 3 times (total of \$15).", 14, 17, Modifier.width(279.dp), color = Body, align = TextAlign.Center)
            Gap(15); ActivatedBox(); Gap(17)
            IconLabel(R.drawable.ic_time, "Ends 06/30/2025", 12.dp, 3.dp, 12, 15); Gap(18)
            Column(Modifier.width(338.dp)) {
                Label("Terms & Details", 20, 30, font = Poppins); Gap(6)
                Terms(); Gap(25)
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                    Column(Modifier.padding(top = 8.dp), Arrangement.spacedBy(9.dp)) {
                        listOf("Report Inaccurate Information", "Rewards Claimed & Counter", "Help Page").forEach { Label(it, 12, 15, color = Blue) }
                    }
                    NextBestCards()
                }
            }
            Gap(40); Spacer(Modifier.navigationBarsPadding())
        }
    }

@Composable
private fun Pill(content: @Composable () -> Unit) =
    Box(Modifier.size(114.dp, 30.dp).border(1.dp, Color(0xFFB9B9B9), CircleShape), Alignment.Center) { content() }

@Composable
private fun ActivatedBox() =
    Column(Modifier.size(320.dp, 171.dp).border(1.dp, GreenToPurple, RoundedCornerShape(24.dp)), horizontalAlignment = Alignment.CenterHorizontally) {
        Gap(16)
        Text(
            "annabeth has added this reward to your card. You're all set to use AMEX!", Modifier.width(296.dp),
            style = TextStyle(GreenToPurple, fontSize = 14.sp, lineHeight = 18.sp, fontFamily = Poppins, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center),
        )
        Gap(14)
        Pic(R.drawable.amex_blue, Modifier.size(105.dp, 64.5.dp), words = "American Express card"); Gap(10)
        Tip("This reward is already on your card") { show ->
            IconLabel(R.drawable.ic_verified, "Activated", 12.dp, 3.dp, 13, 16, Modifier.clickable(onClick = show), color = Blue, tint = null, weight = FontWeight.SemiBold)
        }
    }

@Composable
private fun Terms() = Text(
    buildAnnotatedString {
        append("Earn 10% back as a one-time statement credit after using your enrolled eligible Card to make a single purchase in-store at Domino's or online at dominos.com by 4/30/2025. Limit of 1 statement credit, up to a total of \$4. ")
        withStyle(SpanStyle(color = Blue, fontWeight = FontWeight.Medium)) { append("Learn More.") }
    },
    style = TextStyle(color = Body, fontSize = 14.sp, lineHeight = 17.sp, fontFamily = Inter),
)

@Composable
private fun NextBestCards() =
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Label("Next Best Cards", 14, 21, font = Poppins); Gap(8)
        Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
            listOf("2%", "1%").forEach { percent ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Pic(R.drawable.amex_blue, Modifier.size(51.dp, 31.dp)); Gap(5); Label(percent, 12, 15)
                }
            }
        }
    }

@Preview(showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun DetailPreview() = DetailScreen {}
