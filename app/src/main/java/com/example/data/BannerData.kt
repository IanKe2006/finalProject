package com.example.gachasim.data

/**
 * 祈願池資料。
 * Item 的最後一個參數是圖片名稱（對應 res/drawable-nodpi/），沒有填就只顯示星級背景色。
 * 想新增物品：把圖片放進 drawable-nodpi，在 ui/ItemImages.kt 登記，再在這裡加一個 Item 即可。
 */
object BannerData {

    // ★3
    private val threePool = listOf(
        Item("雪", Rarity.THREE, ItemType.WEAPON, "three_snow")
    )

    // ★4
    private val fourPool = listOf(
        Item("天珠丸", Rarity.FOUR, ItemType.WEAPON, "four_tianzhu")
    )
    private val featuredFours = listOf(
        Item("★4 UP 角色 甲", Rarity.FOUR, ItemType.CHARACTER),
        Item("★4 UP 角色 乙", Rarity.FOUR, ItemType.CHARACTER),
        Item("★4 UP 角色 丙", Rarity.FOUR, ItemType.CHARACTER)
    )

    // ★5：歪掉時（非 UP）會從這裡出
    private val fivePool = listOf(
        Item("禽", Rarity.FIVE, ItemType.CHARACTER, "five_guard"),
        Item("六七", Rarity.FIVE, ItemType.CHARACTER, "five_bird"),
        Item("迪克", Rarity.FIVE, ItemType.CHARACTER, "five_dick")
    )
    private val featuredFive = Item("遊戲王", Rarity.FIVE, ItemType.CHARACTER, "five_yugioh")

    val eventBanner = Banner(
        id = "event",
        name = "角色活動祈願",
        description = "五星 UP 機率 50%，歪了下次必中（大保底）",
        isEvent = true,
        featuredFive = featuredFive,
        featuredFours = featuredFours,
        fivePool = fivePool,
        fourPool = fourPool,
        threePool = threePool
    )

    val standardBanner = Banner(
        id = "standard",
        name = "常駐祈願",
        description = "沒有 UP，五星從常駐池平均抽出",
        isEvent = false,
        featuredFive = null,
        featuredFours = emptyList(),
        fivePool = fivePool,
        fourPool = fourPool,
        threePool = threePool
    )

    val all: List<Banner> = listOf(eventBanner, standardBanner)

    /** 圖鑑用：所有可獲得的物品（依名稱去重，星級高的排前面） */
    val allItems: List<Item> = all
        .flatMap { b -> listOfNotNull(b.featuredFive) + b.featuredFours + b.fivePool + b.fourPool + b.threePool }
        .distinctBy { it.name }
        .sortedByDescending { it.rarity.stars }

    fun nameOf(id: String): String = all.firstOrNull { it.id == id }?.name ?: id
}
