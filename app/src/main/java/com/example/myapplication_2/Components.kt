package com.example.myapplication_2

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/** A picture from res/drawable-nodpi. `tint` recolours one-colour icons. */
@Composable
fun Pic(id: Int, modifier: Modifier = Modifier, tint: Color? = null, words: String? = null, scale: ContentScale = ContentScale.FillBounds) {
    val stored = ImageStore[id]                                            // already opened at the start
    val painter = if (stored != null) remember(stored) { BitmapPainter(stored, filterQuality = FilterQuality.Medium) } else painterResource(id)
    Image(painter, words, modifier, contentScale = scale, colorFilter = tint?.let { ColorFilter.tint(it) })
}

/** A small help bubble. It opens on a long press, or when the content calls `show()`. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Tip(text: String, modifier: Modifier = Modifier, content: @Composable (show: () -> Unit) -> Unit) {
    val state = rememberTooltipState()
    val scope = rememberCoroutineScope()
    Box(modifier) {                       // the outer box takes the size and place; TooltipBox alone would lose them
        TooltipBox(
            positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
            tooltip = { PlainTooltip { Label(text, 12, 16, color = Color.White) } },
            state = state,
        ) { content { scope.launch { state.show() } } }
    }
}

const val COMING_SOON = "Coming soon"

/** Empty space between two things. */
@Composable
fun Gap(size: Int) = Spacer(Modifier.height(size.dp))

/** Small icon with words next to it: Online, In-Store, 30 days left. */
@Composable
fun IconLabel(
    icon: Int, text: String, iconSize: Dp, gap: Dp, size: Int, line: Int, modifier: Modifier = Modifier,
    color: Color = Ink, tint: Color? = color, weight: FontWeight = FontWeight.Medium,
) = Row(modifier, verticalAlignment = Alignment.CenterVertically) {
    Pic(icon, Modifier.size(iconSize), tint)
    Spacer(Modifier.width(gap))
    Label(text, size, line, color = color, weight = weight, maxLines = 1)
}

/** Section title, round arrow, subtitle, and an optional right side. */
@Composable
fun SectionHeader(title: String, subtitle: String, right: @Composable () -> Unit = {}) =
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(49.dp)) {
        Row(Modifier.height(25.dp), verticalAlignment = Alignment.CenterVertically) {
            Label(title, 16, 25, weight = FontWeight.SemiBold, font = Poppins, maxLines = 1)
            Spacer(Modifier.width(12.dp))
            Tip("See all: coming soon") { show ->
                Box(Modifier.size(16.dp), Alignment.Center) {              // small picture, finger-sized touch area
                    Box(Modifier.requiredSize(40.dp).clip(CircleShape).clickable(onClickLabel = "See all", onClick = show), Alignment.Center) {
                        Pic(R.drawable.ic_arrow, Modifier.size(16.dp), words = "See all $title")
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            right()
        }
        Label(subtitle, 14, 24, weight = FontWeight.Normal, color = InkSoft, maxLines = 1)
    }

/** Large offer card: McDonald's, Nintendo. */
@Composable
fun BigRewardCard(offer: Offer, onClick: () -> Unit) =
    Box(Modifier.size(313.dp, 297.dp).clip(RoundedCornerShape(28.dp)).background(CardGrey).clickable(onClick = onClick)) {
        Box(Modifier.fillMaxWidth().height(72.dp).background(offer.color))
        Column(Modifier.align(Alignment.TopEnd).padding(top = 11.dp, end = 16.dp), horizontalAlignment = Alignment.End) {
            if (offer.inStore) IconLabel(R.drawable.ic_burger, offer.category, 12.dp, 4.dp, 12, 22, color = Color.White)
            else Label(offer.category, 12, 22, color = Color.White)
            Label(offer.tags, 12, 15, color = Color.White)
        }
        Pic(
            offer.logo,
            Modifier.offset(15.dp, if (offer.inStore) 54.4.dp else 56.dp).size(72.7.dp).clip(CircleShape)
                .border(1.5.dp, Color(0xFFD8D8D8), CircleShape),
        )
        Column(Modifier.align(Alignment.TopEnd).padding(top = 85.dp, end = 16.dp), horizontalAlignment = Alignment.End) {
            Pic(R.drawable.amex_blue, Modifier.size(71.dp, 43.7.dp), words = "American Express card")
            Gap(4)
            IconLabel(R.drawable.ic_verified, "Activated", 11.dp, 2.5.dp, 12, 15, color = Blue, tint = null, weight = FontWeight.SemiBold)
        }
        Row(Modifier.offset(18.dp, 138.dp)) {
            IconLabel(R.drawable.ic_globe, "Online", 11.5.dp, 3.dp, 12, 14)
            if (offer.inStore) {
                Spacer(Modifier.width(5.dp))
                IconLabel(R.drawable.ic_place, "In-Store", 11.5.dp, 1.dp, 12, 14)
            }
        }
        Column(Modifier.padding(start = 18.dp, top = 154.dp)) {
            Label(offer.brand, 20, 28, weight = FontWeight.SemiBold, font = Poppins)
            Label(offer.title, 16, 24, color = Muted, font = Poppins)
            Gap(2)
            Label(offer.details, 14, 17, Modifier.width(262.dp))
        }
        Pic(R.drawable.ic_wallet, Modifier.offset(283.dp, 249.dp).size(15.dp, 13.5.dp))
        Label("Terms Apply", 12, 15, Modifier.offset(18.dp, 271.dp), color = Blue)
        IconLabel(R.drawable.ic_time, "30 days left", 12.dp, 3.dp, 12, 15, Modifier.align(Alignment.TopEnd).padding(top = 271.dp, end = 16.dp))
    }

/** Small brand card: Popular and Recommended. */
@Composable
fun BrandCard(item: BrandReward) =
    Box(Modifier.size(138.dp, 150.dp).clip(RoundedCornerShape(14.dp)).background(CardGrey)) {
        Box(Modifier.fillMaxWidth().height(60.dp).background(item.color))
        Pic(item.tile, Modifier.offset(9.dp, 34.dp).size(40.dp))
        Pic(item.wordmark, Modifier.offset(9.dp, 78.dp).size(125.dp, if (item in popular) 20.dp else 21.dp))
        Label(item.reward, 16, 22, Modifier.offset(10.dp, 101.dp), color = Green, font = Poppins, maxLines = 1)
        Pic(R.drawable.ic_wallet, Modifier.offset(115.dp, 128.dp).size(15.dp, 13.5.dp))
    }

/** Rows of 4 logos with name and days left: Favorites and Expiring soon. */
@Composable
fun BrandGrid(brands: List<Brand>, logoWidth: Dp, start: Dp, end: Dp) =
    Column(Modifier.padding(start = start, end = end), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        brands.chunked(4).forEach { row ->
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) { row.forEach { BrandIcon(it, logoWidth) } }
        }
    }

@Composable
private fun BrandIcon(brand: Brand, width: Dp) =
    Column(Modifier.width(width), horizontalAlignment = Alignment.CenterHorizontally) {
        Pic(brand.logo, Modifier.size(width, 64.dp), words = brand.name)
        Gap(4)
        Label(brand.name, 12, 15, Modifier.wrapContentWidth(unbounded = true), weight = FontWeight.SemiBold, maxLines = 1)
        Gap(2)
        val days = if (brand.daysLeft == 1) "1 day left" else "${brand.daysLeft} days left"
        val color = if (brand.daysLeft <= 3) Urgent else InkSoft          // 3 days or less turns orange
        Label(days, 11, 13, Modifier.wrapContentWidth(unbounded = true), color = color, maxLines = 1)
    }

/** Coloured card in Rewards Nearby. */
@Composable
fun NearbyCard(item: NearbyOffer, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier.height(163.dp).shadow(10.dp, shape, ambientColor = Color(0x33000000), spotColor = Color(0x33000000))
            .clip(shape).background(item.color).clickable(onClick = onClick),
    ) {
        Pic(item.header, Modifier.fillMaxWidth().height(71.dp).background(Color.White))
        Label(item.text, 11, 13, Modifier.padding(start = 8.dp, top = 86.dp), weight = FontWeight.Bold, color = Color.White)
        IconLabel(R.drawable.ic_mappin, "2.4 mi", 13.dp, 5.dp, 12, 20, Modifier.offset(8.dp, 134.dp), color = Color.White, weight = FontWeight.Normal)
        Box(
            Modifier.align(Alignment.TopEnd).padding(top = 137.dp, end = 12.dp).size(75.dp, 15.dp).clip(CircleShape).background(item.pill),
            Alignment.Center,
        ) { IconLabel(R.drawable.ic_time, "30 days left", 9.dp, 2.5.dp, 9, 11, color = item.pillText) }
    }
}

/** Card in Treasure Trove, with a credit card peeking from the bottom. */
@Composable
fun BenefitCard(item: Benefit, modifier: Modifier) {
    val shape = RoundedCornerShape(topStart = 13.dp, topEnd = 13.dp)
    Box(
        modifier.height(209.dp).shadow(5.dp, shape, ambientColor = Color(0x40000000), spotColor = Color(0x40000000))
            .clip(shape).background(CardGrey),
    ) {
        Pic(item.header, Modifier.fillMaxWidth().height(76.dp))
        Column(Modifier.padding(start = 12.dp, top = 84.dp)) {
            Label(item.category, 11, 14, color = item.categoryColor)
            Gap(2)
            Label(item.title, 12, 14, weight = FontWeight.SemiBold, maxLines = 1)
            Gap(4)
            Label(item.details, 12, 14, weight = FontWeight.Light, color = InkSoft)
        }
        Pic(item.card, Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(55.dp))
    }
}

/** Yellow button. The content is whatever goes inside. */
@Composable
fun YellowButton(modifier: Modifier, shape: Shape, onClick: () -> Unit, content: @Composable RowScope.() -> Unit) =
    Row(modifier.clip(shape).background(Yellow).clickable(onClick = onClick), Arrangement.Center, Alignment.CenterVertically, content = content)
