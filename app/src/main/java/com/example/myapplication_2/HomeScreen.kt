package com.example.myapplication_2

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

// Position of each section in the list, used by the tabs at the top
private const val FAVORITES = 3
private const val NEARBY = 5

@Composable
fun HomeScreen(active: Boolean = true, openOffer: () -> Unit) {
    val scope = rememberCoroutineScope()
    val list = rememberLazyListState()
    val cards = rememberLazyListState()
    val photos = remember { PhotoStack() }
    var tapped by remember { mutableStateOf<Int?>(null) }          // the tab we are travelling to
    val reached by remember {                                      // the tab for the section now at the top
        derivedStateOf { when (list.firstVisibleItemIndex) { NEARBY -> 1; FAVORITES -> 2; else -> 0 } }
    }
    var trip by remember { mutableStateOf<Job?>(null) }
    fun goTo(tab: Int) {
        trip?.cancel()
        trip = scope.launch {
            tapped = tab
            try { list.animateScrollToItem(listOf(0, NEARBY, FAVORITES)[tab]) } finally { if (isActive) tapped = null }
        }
    }
    LaunchedEffect(list) {                                         // a finger on the page ends the trip
        list.interactionSource.interactions.collect { if (it is DragInteraction.Start) { trip?.cancel(); tapped = null } }
    }
    AutoPlay(active, list, cards, photos)

    Column(Modifier.fillMaxSize().background(PageBg)) {
        TopArea(tapped ?: reached) { goTo(it) }                                     // fixed at the top
        LazyColumn(Modifier.weight(1f), list) {                                    // scrolls in between
            item {
                Gap(20); SectionHeader("Brand New Rewards", "Be first to unlock the latest rewards.")
                Gap(17); OfferRow(cards, openOffer); Gap(17)
            }
            item { PhotoCarousel(photos) { goTo(2) } }
            item {
                Gap(20); SectionHeader("Popular Rewards", "The most popular rewards right now.")
                Gap(20); BrandRow(popular)
            }
            item {
                Gap(20); SectionHeader("Your Favorites", "Everything you bookmarked, right here.")
                Gap(12); BrandGrid(favorites, 62.dp, 16.dp, 18.dp)
            }
            item {
                Gap(20)
                SectionHeader("May Hacks", "Discover this month’s reward shortcuts") { Label("Resets June 1", 12, 25, font = Poppins) }
                Gap(20); HackCard { goTo(1) }
            }
            item {
                Gap(21)
                SectionHeader("Rewards Nearby", "Discover rewards around you.") { IconLabel(R.drawable.ic_mappin, "Tracy, CA", 13.dp, 5.dp, 12, 20) }
                Gap(16); NearbyGrid(openOffer)
            }
            item {
                Gap(20); SectionHeader("Expiring soon", "Claim them before they’re gone.")
                Gap(12); BrandGrid(expiring, 64.dp, 18.dp, 15.dp)
            }
            item { TreasureTrove() }
            item {
                Gap(20); SectionHeader("Recommended for you", "Handpicked rewards you might love.")
                Gap(19); BrandRow(recommended); Gap(30)
            }
            item { MoreToExplore { goTo(0) } }
        }
        BottomBar { goTo(0) }                                                      // fixed at the bottom
    }
}

// ---------- TOP: search bar and 3 tabs ----------
@Composable
private fun TopArea(selected: Int, onSelect: (Int) -> Unit) =
    Column(Modifier.fillMaxWidth().shadow(3.dp).background(PageBg).statusBarsPadding()) {
        Gap(16)
        Tip("Search is coming soon", Modifier.padding(horizontal = 16.dp).fillMaxWidth()) { show ->
            Row(
                Modifier.fillMaxWidth().height(60.dp).shadow(3.dp, CircleShape).background(PageBg, CircleShape)
                    .clickable(onClick = show).padding(start = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Pic(R.drawable.ic_search_wallet, Modifier.size(32.dp, 30.dp))
                Label("search or ask annabeth", 16, 24, Modifier.padding(start = 9.dp), FontWeight.Normal, InkSoft, Poppins, spacing = 0.5f)
            }
        }
        Row(Modifier.fillMaxWidth().padding(start = 57.dp, end = 47.dp).height(83.dp), Arrangement.SpaceBetween) {
            val tabs = listOf("Rewards" to R.drawable.ic_coin, "Nearby" to R.drawable.ic_pin_red, "Favorites" to R.drawable.ic_heart)
            tabs.forEachIndexed { i, (name, icon) ->
                val on = i == selected
                val line by animateDpAsState(if (on) 82.dp else 0.dp, tween(250), label = "line")
                val color by animateColorAsState(if (on) Ink else InkSoft, tween(250), label = "color")
                Column(Modifier.width(102.dp).fillMaxHeight().clickable { onSelect(i) }, horizontalAlignment = Alignment.CenterHorizontally) {
                    Gap(16); Pic(icon, Modifier.size(32.dp)); Gap(8)
                    Label(name, 14, 20, weight = if (on) FontWeight.Medium else FontWeight.Normal, color = color, font = Poppins)
                    Spacer(Modifier.weight(1f))
                    Box(Modifier.size(line, 3.dp).background(Ink, RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)))
                }
            }
        }
    }

@Composable
private fun OfferRow(state: LazyListState, openOffer: () -> Unit) =
    LazyRow(state = state, flingBehavior = rememberSnapFlingBehavior(state, SnapPosition.Start), contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        items(offers) { offer ->                                   // only McDonald's has a detail design
            Tip(if (offer.inStore) "Open ${offer.brand}" else COMING_SOON) { show -> BigRewardCard(offer) { if (offer.inStore) openOffer() else show() } }
        }
    }

@Composable
private fun BrandRow(rewards: List<BrandReward>) =
    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(rewards) { BrandCard(it) }
    }

// ---------- MAY HACKS CARD ----------
@Composable
private fun HackCard(findSpots: () -> Unit) =
    Column(Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(347.dp).clip(RoundedCornerShape(16.dp)).background(Color.White)) {
        Row(Modifier.fillMaxWidth().height(68.dp).background(HackBlue).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Tip("2 of 3 steps done") { show -> ProgressRing(show) }
            Column(Modifier.padding(start = 12.dp).weight(1f)) {
                Label("THIS MONTH’S HACK", 11, 17, color = Yellow, weight = FontWeight.Normal)
                Label("Amex Gold Dining Combo", 14, 21, color = Color.White, font = Poppins, maxLines = 1)
            }
            Column(Modifier.size(81.dp, 45.dp).clip(RoundedCornerShape(12.dp)).background(Yellow), horizontalAlignment = Alignment.CenterHorizontally) {
                Label("\$350", 18, 27, font = Poppins)
                Label("est. value", 12, 18, font = Poppins, weight = FontWeight.Normal)
            }
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Gap(18)
            Label(
                "Use Amex Gold at restaurants, cafes & bars all April. Stack 4x pts\non every meal + activate Starbucks & Panera offers.",
                11, 13, weight = FontWeight.Normal,
            )
            Gap(18)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Step("Amex Gold set as defualt for dining", true)         // spelling kept exactly as in the design
                Step("Activate Starbucks offer · 4x pts", true)
                Step("Dine out 8+ times this month", false)
            }
            Gap(12); Label("INCLUDED BRANDS", 11, 13, weight = FontWeight.Normal); Gap(12)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf(R.drawable.hack_walmart, R.drawable.hack_sephora, R.drawable.hack_gap, R.drawable.hack_hm).forEach {
                    Pic(it, Modifier.size(40.dp).shadow(6.dp, CircleShape, ambientColor = Color(0x40000000), spotColor = Color(0x40000000)))
                }
            }
            Gap(21)
            YellowButton(Modifier.fillMaxWidth().height(49.dp), RoundedCornerShape(12.dp), findSpots) {
                Pic(R.drawable.ic_pushpin, Modifier.size(24.dp))
                Spacer(Modifier.width(7.dp))
                Label("Find dining spots nearby", 16, 24, weight = FontWeight.SemiBold, font = Poppins)
            }
        }
    }

@Composable
private fun Step(text: String, done: Boolean) =
    Row(verticalAlignment = Alignment.CenterVertically) {
        Pic(if (done) R.drawable.ic_check else R.drawable.ic_circle, Modifier.size(10.dp))
        Spacer(Modifier.width(8.dp))
        Label(text, 11, 13, weight = FontWeight.Normal)
    }

@Composable
private fun ProgressRing(onClick: () -> Unit) =
    Box(Modifier.size(52.dp).clip(CircleShape).clickable(onClick = onClick).drawBehind {
        val w = 3.5.dp.toPx()
        val ring = Size(size.width - w, size.height - w)
        val line = Stroke(w, cap = StrokeCap.Round)
        drawArc(Green, -75f, 178f, false, Offset(w / 2, w / 2), ring, style = line)
        drawArc(Green, 180f, 88f, false, Offset(w / 2, w / 2), ring, style = line)
        drawCircle(Color(0xFFEEF1F6), 17.5.dp.toPx())
    }, Alignment.Center) { Label("2", 14, 17, color = HackBlue, weight = FontWeight.Bold) }

// ---------- GRIDS ----------
@Composable
private fun NearbyGrid(openOffer: () -> Unit) =
    Column(Modifier.padding(horizontal = 16.dp), Arrangement.spacedBy(20.dp)) {
        nearby.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { item ->
                    Tip(if (item.isMcDonalds) "Open McDonald’s" else COMING_SOON, Modifier.weight(1f)) { show ->
                        NearbyCard(item, Modifier.fillMaxWidth()) { if (item.isMcDonalds) openOffer() else show() }
                    }
                }
            }
        }
    }

@Composable
private fun TreasureTrove() =
    Column(Modifier.padding(horizontal = 16.dp)) {
        Gap(20); Label("Treasure Trove", 16, 24, weight = FontWeight.SemiBold, font = Poppins); Gap(15)
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            benefits.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { row.forEach { BenefitCard(it, Modifier.weight(1f)) } }
            }
            Row(
                Modifier.fillMaxWidth().height(76.dp).clip(RoundedCornerShape(13.dp)).background(CardGrey).padding(start = 16.dp, end = 17.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Label("Explore all the benefits\nfrom the wallet", 14, 20, Modifier.weight(1f))
                Tip(COMING_SOON) { show ->
                    YellowButton(Modifier.size(134.dp, 35.dp), RoundedCornerShape(8.dp), show) {
                        Label("View all benefits", 14, 20, weight = FontWeight.SemiBold, font = Poppins)
                    }
                }
            }
        }
    }

@Composable
private fun MoreToExplore(onClick: () -> Unit) =
    Column(Modifier.fillMaxWidth().height(222.dp).background(FooterBg), horizontalAlignment = Alignment.CenterHorizontally) {
        Gap(30); Pic(R.drawable.ic_big_wallet, Modifier.size(50.dp, 46.dp)); Gap(10)
        Label("There’s more to explore", 16, 30, weight = FontWeight.SemiBold, font = Poppins); Gap(4)
        Label("offer for 140 brands and more", 14, 24, color = InkSoft, weight = FontWeight.Normal); Gap(12)
        YellowButton(Modifier.size(142.dp, 37.dp), CircleShape, onClick) { Label("View All Offers", 14, 20, weight = FontWeight.Bold) }
    }

// ---------- BOTTOM BAR ----------
@Composable
private fun BottomBar(onRewards: () -> Unit) =
    Row(Modifier.fillMaxWidth().shadow(8.dp).background(PageBg).navigationBarsPadding().height(64.dp)) {
        val tabs = listOf(
            "home" to R.drawable.nav_home, "wallet" to R.drawable.nav_wallet, "annabeth" to R.drawable.nav_annabeth,
            "travel" to R.drawable.nav_travel, "rewards" to R.drawable.nav_rewards,
        )
        tabs.forEach { (name, icon) ->
            val on = name == "rewards"                                            // the only tab with a design
            val big = name == "annabeth"
            Tip(if (on) "Back to the top" else COMING_SOON, Modifier.weight(1f).fillMaxHeight()) { show ->
                Box(Modifier.fillMaxSize().clickable(onClick = if (on) onRewards else show), Alignment.TopCenter) {
                    Pic(icon, Modifier.padding(top = if (big) 6.dp else 10.dp).size(if (big) 36.dp else 24.dp))
                    Label(name, 12, 16, Modifier.padding(top = 42.dp), font = Poppins, color = if (on) Ink else InkSoft)
                }
            }
        }
    }

@Preview(showBackground = true, widthDp = 412, heightDp = 917)
@Composable
private fun HomePreview() = HomeScreen {}
