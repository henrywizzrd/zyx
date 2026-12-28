package com.henrywizzrd.zyx.android.ui

import androidx.compose.ui.graphics.Color
import com.henrywizzrd.zyx.android.R

// Written from ZYX Lab's src/components/paper/layers.ts, which came out of the approved paper mock: every sheet of paper as
// one picture, where it lies in a 368 wide phone, how deep it is (z), how far it sways and bobs. Not edited by hand.

internal const val SHEET = 0
internal const val SKY = 1
internal const val PAGE = 2
internal const val FALL = 3
internal const val FISH = 4
internal const val COVER = 5

/** [k]: how large a fish is, or how tall the picture of a waterfall is. */
internal class Cut(val kind: Int, val pic: Int, val z: Float, val sway: Float, val bob: Float, val p: Float, val x: Float, val y: Float, val w: Float, val h: Float, val k: Float, val rock: Boolean)

/** One sheet of the page: its cut edge, and the plain paper [c] below. */
internal class Land(val pic: Int, val sway: Float, val bob: Float, val p: Float, val x: Float, val y: Float, val dy: Float, val w: Float, val h: Float, val c: Color)

/** [tops]: where the sheets of the page begin; [tall]: how far down the picture goes. */
internal class View(val sheets: List<Cut>, val tops: List<Float>, val tall: Float)

internal val SEA_VIEWS: Map<String, View> by lazy(LazyThreadSafetyMode.NONE) {
    mapOf(
        "home" to View(listOf(
            Cut(SKY, R.drawable.paper_sea_home_sky, 0f, 0f, 0f, 1.93f, 0f, 0f, 368f, 586f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_home_0, 0.12f, 1f, 0f, 4.93f, 238.8f, 86f, 98.4f, 98f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_home_1, 0.24f, 7f, 0f, 3.91f, 18.4f, 110f, 248.4f, 54f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_home_2, 0.3f, 1f, 0f, 5.27f, 54f, 96f, 220f, 136f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_home_3, 0.42f, 6f, 2f, 0.07f, -44f, 144.4f, 456f, 181.6f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_home_4, 0.55f, 13f, 4f, 1.87f, 190f, 130.4f, 78f, 80f, 0f, true),
            Cut(SHEET, R.drawable.paper_sea_home_5, 0.68f, 10f, 4f, 3.14f, -44f, 132.8f, 456f, 193.2f, 0f, false),
            Cut(PAGE, R.drawable.paper_sea_home_6, 1f, 11f, 3f, 5.29f, -44f, 110.4f, 456f, 225.6f, 0f, false),
        ), listOf(262f, 400f, 562f, 712f, 880f, 1060f), 296f),
        "play" to View(listOf(
            Cut(SKY, R.drawable.paper_sea_play_sky, 0f, 0f, 0f, 2.9f, 0f, 0f, 368f, 760f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_play_0, 0.12f, 1f, 0f, 0.66f, 207.2f, 50.4f, 141.6f, 141.2f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_play_1, 0.24f, 7f, 0f, 5.04f, 2.4f, 170f, 369.2f, 86f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_play_2, 0.3f, 1f, 0f, 0.09f, -44f, 240f, 273.6f, 162f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_play_3, 0.42f, 6f, 2f, 5.12f, -44f, 306.4f, 456f, 193.6f, 0f, false),
            Cut(COVER, 0, 0.5f, 3f, 3f, 1f, 0f, 0f, 0f, 0f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_play_4, 0.55f, 13f, 4f, 0.03f, 126.8f, 281.6f, 101.2f, 104f, 0f, true),
            Cut(SHEET, R.drawable.paper_sea_play_5, 0.68f, 10f, 4f, 2.58f, -44f, 288.8f, 456f, 211.2f, 0f, false),
            Cut(PAGE, R.drawable.paper_sea_play_6, 1f, 11f, 3f, 5.35f, -44f, 308f, 456f, 198f, 0f, false),
        ), listOf(418f, 434f, 449f, 708f, 756f), 470f),
        "feed" to View(listOf(
            Cut(SKY, R.drawable.paper_sea_home_sky, 0f, 0f, 0f, 1.93f, 0f, 0f, 368f, 586f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_home_0, 0.12f, 1f, 0f, 4.93f, 238.8f, 86f, 98.4f, 98f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_home_1, 0.24f, 7f, 0f, 3.91f, 18.4f, 110f, 248.4f, 54f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_home_2, 0.3f, 1f, 0f, 5.27f, 54f, 96f, 220f, 136f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_home_3, 0.42f, 6f, 2f, 0.07f, -44f, 144.4f, 456f, 181.6f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_feed_0, 0.5f, 2f, 0.6f, 5.73f, 267.6f, 112.8f, 80f, 112.4f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_feed_1, 0.56f, 9f, 3.5f, 1f, 136.8f, 172.4f, 62f, 36.4f, 0f, true),
            Cut(SHEET, R.drawable.paper_sea_feed_2, 0.56f, 9f, 3.5f, 2.4f, 208.4f, 171.6f, 47.2f, 28.8f, 0f, true),
            Cut(SHEET, R.drawable.paper_sea_feed_3, 0.56f, 9f, 3.5f, 4f, 100f, 185.2f, 43.6f, 26.8f, 0f, true),
            Cut(SHEET, R.drawable.paper_sea_home_5, 0.68f, 10f, 4f, 3.14f, -44f, 132.8f, 456f, 193.2f, 0f, false),
            Cut(PAGE, R.drawable.paper_sea_home_6, 1f, 11f, 3f, 5.29f, -44f, 110.4f, 456f, 225.6f, 0f, false),
        ), listOf(262f, 430f, 600f, 770f, 940f, 1110f), 296f),
        "lib" to View(listOf(
            Cut(SKY, R.drawable.paper_sea_lib_sky, 0f, 0f, 0f, 1f, 0f, 0f, 368f, 560f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_lib_0, 0.1f, 5f, 0f, 5.35f, 12.4f, -90f, 320.8f, 353.6f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_lib_1, 0.22f, 2f, 1f, 4.6f, -44f, -90f, 456f, 374.8f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_lib_2, 0.36f, 3f, 1f, 2.73f, -44f, -90f, 456f, 374.8f, 0f, false),
            Cut(FISH, R.drawable.paper_fish_a, 0.45f, 0f, 0f, 1f, 126f, 118.9f, 0f, 0f, 1.032f, false),
            Cut(FISH, R.drawable.paper_fish_g, 0.45f, 0f, 0f, 2f, 238f, 81.1f, 0f, 0f, 0.526f, false),
            Cut(FISH, R.drawable.paper_fish_g, 0.45f, 0f, 0f, 2.1f, 272f, 104.1f, 0f, 0f, 0.442f, false),
            Cut(FISH, R.drawable.paper_fish_g, 0.45f, 0f, 0f, 2.2f, 234f, 113.6f, 0f, 0f, 0.4f, false),
            Cut(FISH, R.drawable.paper_fish_b, 0.45f, 0f, 0f, 3f, 76f, 100.6f, 0f, 0f, 0.484f, false),
            Cut(SHEET, R.drawable.paper_sea_lib_3, 0.55f, 4f, 1f, 4.62f, -44f, -90f, 456f, 374.8f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_lib_4, 0.7f, 5f, 1f, 5.5f, -44f, 145.2f, 456f, 139.6f, 0f, false),
        ), listOf(236f, 352f, 498f, 668f, 850f, 1040f), 270f),
        "list" to View(listOf(
            Cut(SKY, R.drawable.paper_sea_home_sky, 0f, 0f, 0f, 1.93f, 0f, 0f, 368f, 586f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_home_0, 0.12f, 1f, 0f, 4.93f, 238.8f, 176f, 98.4f, 98f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_home_1, 0.24f, 7f, 0f, 3.91f, 18.4f, 200f, 248.4f, 54f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_home_2, 0.3f, 1f, 0f, 5.27f, 54f, 186f, 220f, 136f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_home_3, 0.42f, 6f, 2f, 0.07f, -44f, 234.4f, 456f, 181.6f, 0f, false),
            Cut(COVER, 0, 0.5f, 3f, 3f, 1f, 0f, 0f, 0f, 0f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_home_4, 0.55f, 13f, 4f, 1.87f, 190f, 220.4f, 78f, 80f, 0f, true),
            Cut(SHEET, R.drawable.paper_sea_home_5, 0.68f, 10f, 4f, 3.14f, -44f, 222.8f, 456f, 193.2f, 0f, false),
            Cut(PAGE, R.drawable.paper_sea_home_6, 1f, 11f, 3f, 5.29f, -44f, 200.4f, 456f, 225.6f, 0f, false),
        ), listOf(352f, 500f, 660f, 820f, 980f, 1140f), 392f),
        "search" to View(listOf(
            Cut(SKY, R.drawable.paper_sea_home_sky, 0f, 0f, 0f, 1.93f, 0f, 0f, 368f, 586f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_home_0, 0.12f, 1f, 0f, 4.93f, 238.8f, 70f, 98.4f, 98f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_home_1, 0.24f, 7f, 0f, 3.91f, 18.4f, 94f, 248.4f, 54f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_home_2, 0.3f, 1f, 0f, 5.27f, 54f, 80f, 220f, 136f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_home_3, 0.42f, 6f, 2f, 0.07f, -44f, 128.4f, 456f, 181.6f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_home_4, 0.55f, 13f, 4f, 1.87f, 190f, 114.4f, 78f, 80f, 0f, true),
            Cut(SHEET, R.drawable.paper_sea_home_5, 0.68f, 10f, 4f, 3.14f, -44f, 116.8f, 456f, 193.2f, 0f, false),
            Cut(PAGE, R.drawable.paper_sea_home_6, 1f, 11f, 3f, 5.29f, -44f, 94.4f, 456f, 225.6f, 0f, false),
        ), listOf(246f, 390f, 550f, 710f, 870f, 1030f), 284f),
        "live" to View(listOf(
            Cut(SKY, R.drawable.paper_sea_play_sky, 0f, 0f, 0f, 2.9f, 0f, 0f, 368f, 760f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_play_0, 0.12f, 1f, 0f, 0.66f, 207.2f, 50.4f, 141.6f, 141.2f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_play_1, 0.24f, 7f, 0f, 5.04f, 2.4f, 170f, 369.2f, 86f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_play_2, 0.3f, 1f, 0f, 0.09f, -44f, 240f, 273.6f, 162f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_play_3, 0.42f, 6f, 2f, 5.12f, -44f, 306.4f, 456f, 193.6f, 0f, false),
            Cut(COVER, 0, 0.5f, 3f, 3f, 1f, 0f, 0f, 0f, 0f, 0f, false),
            Cut(SHEET, R.drawable.paper_sea_play_4, 0.55f, 13f, 4f, 0.03f, 126.8f, 281.6f, 101.2f, 104f, 0f, true),
            Cut(SHEET, R.drawable.paper_sea_play_5, 0.68f, 10f, 4f, 2.58f, -44f, 288.8f, 456f, 211.2f, 0f, false),
            Cut(PAGE, R.drawable.paper_sea_play_6, 1f, 11f, 3f, 5.35f, -44f, 308f, 456f, 198f, 0f, false),
        ), listOf(424f, 444f, 640f), 470f),
    )
}

internal val SEA_HOME: List<Land> by lazy(LazyThreadSafetyMode.NONE) { listOf(
    Land(R.drawable.paper_sea_home_land_0, 3f, 1.4f, 5.73f, -44f, 262f, -26.4f, 456f, 72.4f, Color(0xFF325D80)),
    Land(R.drawable.paper_sea_home_land_1, 4f, 1.4f, 0.78f, -44f, 400f, -29.2f, 456f, 74.8f, Color(0xFF2D5475)),
    Land(R.drawable.paper_sea_home_land_2, 5f, 1.4f, 0.36f, -44f, 562f, -53.6f, 456f, 99.6f, Color(0xFF254867)),
    Land(R.drawable.paper_sea_home_land_3, 6f, 1.4f, 4.21f, -44f, 712f, -25.6f, 456f, 71.6f, Color(0xFF1F3B56)),
    Land(R.drawable.paper_sea_home_land_4, 7f, 1.4f, 2.56f, -44f, 880f, -41.2f, 456f, 87.2f, Color(0xFF183047)),
    Land(R.drawable.paper_sea_home_land_5, 8f, 1.4f, 0.91f, -44f, 1060f, -28f, 456f, 74f, Color(0xFF16283B)),
) }

internal val SEA_PLAY: List<Land> by lazy(LazyThreadSafetyMode.NONE) { listOf(
    Land(R.drawable.paper_sea_play_land_0, 3f, 1.4f, 4.6f, -44f, 418f, -23.6f, 456f, 69.6f, Color(0xFF325D80)),
    Land(R.drawable.paper_sea_play_land_1, 4f, 1.4f, 2.73f, -44f, 434f, -25.2f, 456f, 70.8f, Color(0xFF2D5475)),
    Land(R.drawable.paper_sea_play_land_2, 5f, 1.4f, 1.99f, -44f, 449f, -25.6f, 456f, 71.6f, Color(0xFF254867)),
    Land(R.drawable.paper_sea_play_land_3, 6f, 1.4f, 2.12f, -44f, 708f, -22.8f, 456f, 68.4f, Color(0xFF1F3B56)),
    Land(R.drawable.paper_sea_play_land_4, 7f, 1.4f, 5.29f, -44f, 756f, -23.6f, 456f, 69.6f, Color(0xFF183047)),
) }

internal val SEA_LANDS: List<Land> by lazy(LazyThreadSafetyMode.NONE) { listOf(
    Land(R.drawable.paper_sea_home_land_0, 3f, 1.4f, 5.73f, -44f, 262f, -26.4f, 456f, 72.4f, Color(0xFF325D80)),
    Land(R.drawable.paper_sea_home_land_1, 4f, 1.4f, 0.78f, -44f, 400f, -29.2f, 456f, 74.8f, Color(0xFF2D5475)),
    Land(R.drawable.paper_sea_edge_2, 5f, 1.4f, 0.36f, -44f, 562f, -29.6f, 456f, 75.6f, Color(0xFF254867)),
    Land(R.drawable.paper_sea_home_land_3, 6f, 1.4f, 4.21f, -44f, 712f, -25.6f, 456f, 71.6f, Color(0xFF1F3B56)),
    Land(R.drawable.paper_sea_edge_4, 7f, 1.4f, 2.56f, -44f, 880f, -26.4f, 456f, 72f, Color(0xFF183047)),
    Land(R.drawable.paper_sea_home_land_5, 8f, 1.4f, 0.91f, -44f, 1060f, -28f, 456f, 74f, Color(0xFF16283B)),
) }

internal val FOREST_VIEWS: Map<String, View> by lazy(LazyThreadSafetyMode.NONE) {
    mapOf(
        "home" to View(listOf(
            Cut(SKY, R.drawable.paper_forest_home_sky, 0f, 0f, 0f, 1.93f, 0f, 0f, 368f, 586f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_home_0, 0.12f, 1f, 0f, 4.93f, 238.8f, 86f, 98.4f, 98f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_home_1, 0.2f, 7f, 0f, 3.91f, 16.8f, 110.4f, 88.4f, 53.2f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_home_2, 0.26f, 2f, 0.6f, 5.27f, -44f, 93.2f, 456f, 230f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_home_3, 0.42f, 2.4f, 0.7f, 1f, -44f, 120f, 456f, 203.2f, 0f, false),
            Cut(FALL, R.drawable.paper_forest_fall_1, 0.42f, 2.4f, 0.7f, 1f, 178f, 159f, 60f, 79f, 240f, false),
            Cut(SHEET, R.drawable.paper_forest_home_4, 0.42f, 2.4f, 0.7f, 1f, 7.6f, 116f, 394.8f, 185.2f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_home_5, 0.42f, 2.4f, 0.7f, 1f, 137.2f, 224f, 137.6f, 38.8f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_home_6, 0.5f, 3f, 0.9f, 0.78f, -44f, 113.2f, 456f, 212.8f, 0f, false),
            Cut(PAGE, R.drawable.paper_forest_home_7, 1f, 3f, 1.2f, 4.7f, -44f, 91.2f, 456f, 244.8f, 0f, false),
        ), listOf(262f, 400f, 562f, 712f, 880f, 1060f), 296f),
        "play" to View(listOf(
            Cut(SKY, R.drawable.paper_forest_play_sky, 0f, 0f, 0f, 2.9f, 0f, 0f, 368f, 760f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_play_0, 0.12f, 1f, 0f, 0.66f, 207.2f, 50.4f, 141.6f, 141.2f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_play_1, 0.2f, 7f, 0f, 5.04f, -9.2f, 154.4f, 403.2f, 84.4f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_home_2, 0.26f, 2f, 0.6f, 0.09f, -44f, 263.2f, 456f, 230f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_home_3, 0.42f, 2.4f, 0.7f, 1f, -44f, 290f, 456f, 203.2f, 0f, false),
            Cut(FALL, R.drawable.paper_forest_fall_1, 0.42f, 2.4f, 0.7f, 1f, 178f, 329f, 60f, 79f, 240f, false),
            Cut(SHEET, R.drawable.paper_forest_home_4, 0.42f, 2.4f, 0.7f, 1f, 7.6f, 286f, 394.8f, 185.2f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_home_5, 0.42f, 2.4f, 0.7f, 1f, 137.2f, 394f, 137.6f, 38.8f, 0f, false),
            Cut(COVER, 0, 0.5f, 3f, 3f, 1f, 0f, 0f, 0f, 0f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_home_6, 0.5f, 3f, 0.9f, 2.73f, -44f, 283.2f, 456f, 212.8f, 0f, false),
            Cut(PAGE, R.drawable.paper_forest_home_7, 1f, 3f, 1.2f, 1.99f, -44f, 261.2f, 456f, 244.8f, 0f, false),
        ), listOf(418f, 434f, 449f, 708f, 756f), 470f),
        "feed" to View(listOf(
            Cut(SKY, R.drawable.paper_forest_home_sky, 0f, 0f, 0f, 1.93f, 0f, 0f, 368f, 586f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_home_0, 0.12f, 1f, 0f, 4.93f, 238.8f, 86f, 98.4f, 98f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_home_1, 0.2f, 7f, 0f, 3.91f, 16.8f, 110.4f, 88.4f, 53.2f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_home_2, 0.26f, 2f, 0.6f, 5.27f, -44f, 93.2f, 456f, 230f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_home_3, 0.42f, 2.4f, 0.7f, 1f, -44f, 120f, 456f, 203.2f, 0f, false),
            Cut(FALL, R.drawable.paper_forest_fall_1, 0.42f, 2.4f, 0.7f, 1f, 178f, 159f, 60f, 79f, 240f, false),
            Cut(SHEET, R.drawable.paper_forest_home_4, 0.42f, 2.4f, 0.7f, 1f, 7.6f, 116f, 394.8f, 185.2f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_home_5, 0.42f, 2.4f, 0.7f, 1f, 137.2f, 224f, 137.6f, 38.8f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_feed_0, 0.6f, 12f, 5f, 1f, 185.2f, 102.4f, 66.4f, 54.4f, 0f, true),
            Cut(SHEET, R.drawable.paper_forest_feed_1, 0.6f, 12f, 5f, 2.2f, 253.6f, 96f, 51.6f, 42.4f, 0f, true),
            Cut(SHEET, R.drawable.paper_forest_feed_2, 0.6f, 12f, 5f, 3.6f, 136f, 126.8f, 46f, 37.6f, 0f, true),
            Cut(SHEET, R.drawable.paper_forest_home_6, 0.5f, 3f, 0.9f, 0.78f, -44f, 113.2f, 456f, 212.8f, 0f, false),
            Cut(PAGE, R.drawable.paper_forest_home_7, 1f, 3f, 1.2f, 4.7f, -44f, 91.2f, 456f, 244.8f, 0f, false),
        ), listOf(262f, 430f, 600f, 770f, 940f, 1110f), 296f),
        "lib" to View(listOf(
            Cut(SKY, R.drawable.paper_forest_home_sky, 0f, 0f, 0f, 1f, 0f, 0f, 368f, 586f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_lib_0, 0.1f, 1f, 0f, 2.58f, 160f, 49.2f, 92f, 92f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_lib_1, 0.18f, 6f, 0f, 5.35f, 88.8f, 84f, 216.8f, 58f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_lib_2, 0.24f, 2f, 0.4f, 4.6f, -44f, 121.6f, 456f, 163.2f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_lib_3, 0.34f, 2.6f, 0.5f, 2.73f, -44f, 137.2f, 456f, 147.6f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_lib_4, 0.5f, 3.4f, 0.8f, 1.99f, -44f, 124.4f, 456f, 160.4f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_lib_5, 0.8f, 4f, 1.5f, 2.12f, -15.2f, 18.8f, 400.4f, 137.6f, 0f, false),
        ), listOf(236f, 352f, 498f, 668f, 850f, 1040f), 270f),
        "list" to View(listOf(
            Cut(SKY, R.drawable.paper_forest_home_sky, 0f, 0f, 0f, 1.93f, 0f, 0f, 368f, 586f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_home_0, 0.12f, 1f, 0f, 4.93f, 238.8f, 176f, 98.4f, 98f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_home_1, 0.2f, 7f, 0f, 3.91f, 16.8f, 200.4f, 88.4f, 53.2f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_home_2, 0.26f, 2f, 0.6f, 5.27f, -44f, 183.2f, 456f, 230f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_home_3, 0.42f, 2.4f, 0.7f, 1f, -44f, 210f, 456f, 203.2f, 0f, false),
            Cut(FALL, R.drawable.paper_forest_fall_1, 0.42f, 2.4f, 0.7f, 1f, 178f, 249f, 60f, 79f, 240f, false),
            Cut(SHEET, R.drawable.paper_forest_home_4, 0.42f, 2.4f, 0.7f, 1f, 7.6f, 206f, 394.8f, 185.2f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_home_5, 0.42f, 2.4f, 0.7f, 1f, 137.2f, 314f, 137.6f, 38.8f, 0f, false),
            Cut(COVER, 0, 0.5f, 3f, 3f, 1f, 0f, 0f, 0f, 0f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_home_6, 0.5f, 3f, 0.9f, 0.78f, -44f, 203.2f, 456f, 212.8f, 0f, false),
            Cut(PAGE, R.drawable.paper_forest_home_7, 1f, 3f, 1.2f, 4.7f, -44f, 181.2f, 456f, 244.8f, 0f, false),
        ), listOf(352f, 500f, 660f, 820f, 980f, 1140f), 392f),
        "search" to View(listOf(
            Cut(SKY, R.drawable.paper_forest_home_sky, 0f, 0f, 0f, 1.93f, 0f, 0f, 368f, 586f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_home_0, 0.12f, 1f, 0f, 4.93f, 238.8f, 70f, 98.4f, 98f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_home_1, 0.2f, 7f, 0f, 3.91f, 16.8f, 94.4f, 88.4f, 53.2f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_home_2, 0.26f, 2f, 0.6f, 5.27f, -44f, 77.2f, 456f, 230f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_home_3, 0.42f, 2.4f, 0.7f, 1f, -44f, 104f, 456f, 203.2f, 0f, false),
            Cut(FALL, R.drawable.paper_forest_fall_1, 0.42f, 2.4f, 0.7f, 1f, 178f, 143f, 60f, 79f, 240f, false),
            Cut(SHEET, R.drawable.paper_forest_home_4, 0.42f, 2.4f, 0.7f, 1f, 7.6f, 100f, 394.8f, 185.2f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_home_5, 0.42f, 2.4f, 0.7f, 1f, 137.2f, 208f, 137.6f, 38.8f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_home_6, 0.5f, 3f, 0.9f, 0.78f, -44f, 97.2f, 456f, 212.8f, 0f, false),
            Cut(PAGE, R.drawable.paper_forest_home_7, 1f, 3f, 1.2f, 4.7f, -44f, 75.2f, 456f, 244.8f, 0f, false),
        ), listOf(246f, 390f, 550f, 710f, 870f, 1030f), 284f),
        "live" to View(listOf(
            Cut(SKY, R.drawable.paper_forest_play_sky, 0f, 0f, 0f, 2.9f, 0f, 0f, 368f, 760f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_play_0, 0.12f, 1f, 0f, 0.66f, 207.2f, 50.4f, 141.6f, 141.2f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_play_1, 0.2f, 7f, 0f, 5.04f, -9.2f, 154.4f, 403.2f, 84.4f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_home_2, 0.26f, 2f, 0.6f, 0.09f, -44f, 263.2f, 456f, 230f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_home_3, 0.42f, 2.4f, 0.7f, 1f, -44f, 290f, 456f, 203.2f, 0f, false),
            Cut(FALL, R.drawable.paper_forest_fall_1, 0.42f, 2.4f, 0.7f, 1f, 178f, 329f, 60f, 79f, 240f, false),
            Cut(SHEET, R.drawable.paper_forest_home_4, 0.42f, 2.4f, 0.7f, 1f, 7.6f, 286f, 394.8f, 185.2f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_home_5, 0.42f, 2.4f, 0.7f, 1f, 137.2f, 394f, 137.6f, 38.8f, 0f, false),
            Cut(COVER, 0, 0.5f, 3f, 3f, 1f, 0f, 0f, 0f, 0f, 0f, false),
            Cut(SHEET, R.drawable.paper_forest_home_6, 0.5f, 3f, 0.9f, 2.73f, -44f, 283.2f, 456f, 212.8f, 0f, false),
            Cut(PAGE, R.drawable.paper_forest_home_7, 1f, 3f, 1.2f, 1.99f, -44f, 261.2f, 456f, 244.8f, 0f, false),
        ), listOf(424f, 444f, 640f), 470f),
    )
}

internal val FOREST_HOME: List<Land> by lazy(LazyThreadSafetyMode.NONE) { listOf(
    Land(R.drawable.paper_forest_home_land_0, 3f, 1.4f, 1.08f, -44f, 262f, -26.4f, 456f, 72.4f, Color(0xFF347666)),
    Land(R.drawable.paper_forest_home_land_1, 4f, 1.4f, 2.61f, -44f, 400f, -29.2f, 456f, 74.8f, Color(0xFF2D695A)),
    Land(R.drawable.paper_forest_home_land_2, 5f, 1.4f, 0.36f, -44f, 562f, -58.8f, 456f, 104.8f, Color(0xFF26594D)),
    Land(R.drawable.paper_forest_home_land_3, 6f, 1.4f, 4.21f, -44f, 712f, -25.6f, 456f, 71.6f, Color(0xFF214E45)),
    Land(R.drawable.paper_forest_home_land_4, 7f, 1.4f, 2.41f, -44f, 880f, -54.4f, 456f, 100f, Color(0xFF183B35)),
    Land(R.drawable.paper_forest_home_land_5, 8f, 1.4f, 3.52f, -44f, 1060f, -28f, 456f, 74f, Color(0xFF16312C)),
) }

internal val FOREST_PLAY: List<Land> by lazy(LazyThreadSafetyMode.NONE) { listOf(
    Land(R.drawable.paper_forest_play_land_0, 3f, 1.4f, 2.12f, -44f, 418f, -23.6f, 456f, 69.6f, Color(0xFF347666)),
    Land(R.drawable.paper_forest_play_land_1, 4f, 1.4f, 5.29f, -44f, 434f, -25.2f, 456f, 70.8f, Color(0xFF2D695A)),
    Land(R.drawable.paper_forest_play_land_2, 5f, 1.4f, 3.9f, -44f, 449f, -25.6f, 456f, 71.6f, Color(0xFF26594D)),
    Land(R.drawable.paper_forest_play_land_3, 6f, 1.4f, 1.63f, -44f, 708f, -22.8f, 456f, 68.4f, Color(0xFF214E45)),
    Land(R.drawable.paper_forest_play_land_4, 7f, 1.4f, 4.62f, -44f, 756f, -23.6f, 456f, 69.6f, Color(0xFF183B35)),
) }

internal val FOREST_LANDS: List<Land> by lazy(LazyThreadSafetyMode.NONE) { listOf(
    Land(R.drawable.paper_forest_home_land_0, 3f, 1.4f, 1.08f, -44f, 262f, -26.4f, 456f, 72.4f, Color(0xFF347666)),
    Land(R.drawable.paper_forest_home_land_1, 4f, 1.4f, 2.61f, -44f, 400f, -29.2f, 456f, 74.8f, Color(0xFF2D695A)),
    Land(R.drawable.paper_forest_edge_2, 5f, 1.4f, 0.36f, -44f, 562f, -29.6f, 456f, 75.6f, Color(0xFF26594D)),
    Land(R.drawable.paper_forest_home_land_3, 6f, 1.4f, 4.21f, -44f, 712f, -25.6f, 456f, 71.6f, Color(0xFF214E45)),
    Land(R.drawable.paper_forest_edge_4, 7f, 1.4f, 2.41f, -44f, 880f, -26.4f, 456f, 72f, Color(0xFF183B35)),
    Land(R.drawable.paper_forest_home_land_5, 8f, 1.4f, 3.52f, -44f, 1060f, -28f, 456f, 74f, Color(0xFF16312C)),
) }
