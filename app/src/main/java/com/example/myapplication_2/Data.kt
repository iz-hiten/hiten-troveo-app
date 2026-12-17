package com.example.myapplication_2

import androidx.compose.ui.graphics.Color

// ---------- SHAPES OF THE DATA ----------
data class Offer(
    val brand: String, val title: String, val details: String, val category: String, val tags: String,
    val logo: Int, val color: Color, val inStore: Boolean,
)
data class BrandReward(val color: Color, val tile: Int, val wordmark: Int, val reward: String)
data class Brand(val name: String, val logo: Int, val daysLeft: Int)
data class NearbyOffer(
    val header: Int, val color: Color, val text: String, val pill: Color, val pillText: Color,
    val isMcDonalds: Boolean = false,
)
data class Benefit(
    val header: Int, val category: String, val categoryColor: Color, val title: String, val details: String, val card: Int,
)

// ---------- SAMPLE DATA. An API could replace these lists later ----------
val offers = listOf(
    Offer(
        "McDonald’s", "Mobile Order & Pay",
        "Spend \$15 or more using your eligible card and earn \$5 back, up to 3 times (total of \$15).",
        "Fast Food Chains", "#Fries #HappyMeal #McFlurry", R.drawable.logo_mcd_home, Color(0xFFFFBC0D), true,
    ),
    Offer(
        "Nintendo", "Digital Gift Card", "Get 7% off on your Nintendo eShop digital gift card purchase!",
        "Electronics & Home Goods Stores", "#Fries #HappyMeal #McFlurry", R.drawable.logo_nintendo, Color(0xFF4B5CCE), false,
    ),
)
val popular = listOf(
    BrandReward(Color(0xFFF2F5A2), R.drawable.tile_alo, R.drawable.word_alo, "10% Cashback"),
    BrandReward(Color.Black, R.drawable.tile_lululemon, R.drawable.word_lululemon, "3x points"),
    BrandReward(Color(0xFFD09455), R.drawable.tile_marc, R.drawable.word_marc, "3x points"),
)
val recommended = listOf(
    BrandReward(Color(0xFF231F20), R.drawable.tile_sephora, R.drawable.word_sephora, "10% Cashback"),
    BrandReward(Color(0xFF0052E2), R.drawable.tile_walmart, R.drawable.word_walmart, "3x points"),
    BrandReward(Color(0xFF2B2B2B), R.drawable.tile_gap, R.drawable.word_gap, "3x points"),
)
val favorites = listOf(
    Brand("Sephora", R.drawable.fav_sephora, 20), Brand("Walmart", R.drawable.fav_walmart, 3),
    Brand("Adidas", R.drawable.fav_adidas, 3), Brand("GAP", R.drawable.fav_gap, 2),
    Brand("Macy’s", R.drawable.fav_macys, 10), Brand("Nordstrom", R.drawable.fav_nordstrom, 1),
    Brand("Wendy's®", R.drawable.fav_wendys, 3), Brand("Subway", R.drawable.fav_subway, 3),
)
val expiring = listOf(
    Brand("New balance", R.drawable.exp_newbalance, 20), Brand("Dick’s", R.drawable.exp_dicks, 20),
    Brand("Sam's Club", R.drawable.exp_sams, 20), Brand("Boot Barn", R.drawable.exp_bootbarn, 20),
    Brand("Five Below", R.drawable.exp_fivebelow, 20), Brand("Loreal", R.drawable.exp_loreal, 20),
    Brand("Free People", R.drawable.exp_freepeople, 20), Brand("CeraVe", R.drawable.exp_cerave, 20),
)
val nearby = listOf(
    NearbyOffer(
        R.drawable.near_mcd, Color(0xFFEA0001),
        "Spend \$15 or more using your\neligible card and earn \$5 back,\nup to 3 times (total of \$15).",
        Color(0xFFFFBC20), Color.White, isMcDonalds = true,
    ),
    NearbyOffer(
        R.drawable.near_cumberland, Color(0xFF175195), "Earn 4% back on purchases, up\nto a total of \$20.",
        Color.White, Color(0xFF041A54),
    ),
    NearbyOffer(
        R.drawable.near_starbucks, Color(0xFF00754A), "Spend \$15 or more, earn \$5\nback, up to 3 times (total of \$15)",
        Color(0xFFD4E9E2), Color.Black,
    ),
    NearbyOffer(
        R.drawable.near_nintendo, Color(0xFF4B5CCE), "Get 7% off on your Nintendo eShop digital gift card purchase",
        Color(0xFFE70012), Color.White,
    ),
)
private val Sky = Color(0xFF5B9AF5)
val benefits = listOf(
    Benefit(R.drawable.treat_resy, "DINING", Green, "\$100 Resy Credit", "\$50 semi-annually at U.S.\nResy restaurants", R.drawable.card_gold),
    Benefit(R.drawable.treat_clear, "TRAVEL", Sky, "\$209 CLEAR+ Credit", "Skip security lines at 55+\nairports using face verification.", R.drawable.card_green),
    Benefit(R.drawable.treat_uber, "DINING", Green, "\$100 Resy Credit", "\$50 semi-annually at U.S.\nResy restaurants", R.drawable.card_gold),
    Benefit(R.drawable.treat_disney, "STREAMING", Sky, "\$120 Disney Streaming Credit", "\$10/mo on Disney+, Hulu &\nESPN", R.drawable.card_navy),
)

/** Every picture in the app, opened once at the start by ImageStore. */
val allPictures: List<Int> = listOf(
    R.drawable.app_logo, R.drawable.banner_front, R.drawable.banner_back, R.drawable.amex_blue,
    R.drawable.logo_mcd, R.drawable.ic_coin, R.drawable.ic_pin_red, R.drawable.ic_heart,
    R.drawable.ic_search_wallet, R.drawable.ic_arrow, R.drawable.ic_globe, R.drawable.ic_place,
    R.drawable.ic_time, R.drawable.ic_burger, R.drawable.ic_verified, R.drawable.ic_wallet,
    R.drawable.ic_mappin, R.drawable.ic_pushpin, R.drawable.ic_check, R.drawable.ic_circle,
    R.drawable.ic_big_wallet, R.drawable.nav_home, R.drawable.nav_wallet, R.drawable.nav_annabeth,
    R.drawable.nav_travel, R.drawable.nav_rewards, R.drawable.hack_walmart, R.drawable.hack_sephora,
    R.drawable.hack_gap, R.drawable.hack_hm,
) + offers.map { it.logo } + (popular + recommended).flatMap { listOf(it.tile, it.wordmark) } + (favorites + expiring).map { it.logo } +
    nearby.map { it.header } + benefits.flatMap { listOf(it.header, it.card) }
