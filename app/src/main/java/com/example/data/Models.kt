package com.example.gachasim.data

enum class Rarity(val stars: Int) {
    THREE(3), FOUR(4), FIVE(5);

    companion object {
        fun fromStars(stars: Int): Rarity = values().first { it.stars == stars }
    }
}

enum class ItemType(val label: String) {
    CHARACTER("角色"), WEAPON("武器")
}

data class Item(
    val name: String,
    val rarity: Rarity,
    val type: ItemType,
    val imageKey: String? = null   // 對應 res/drawable-nodpi 內的圖片名稱，null = 只顯示星級色
)

/**
 * 祈願池。
 * isEvent = true 時使用「UP 池」規則（五星 50/50 + 大保底、四星 50/50 + 大保底）。
 */
data class Banner(
    val id: String,
    val name: String,
    val description: String,
    val isEvent: Boolean,
    val featuredFive: Item?,
    val featuredFours: List<Item>,
    val fivePool: List<Item>,   // 非 UP 的五星池
    val fourPool: List<Item>,   // 非 UP 的四星池
    val threePool: List<Item>
)

/** 每個祈願池各自的保底狀態 */
data class BannerState(
    val pity5: Int = 0,               // 距離上次五星已經抽了幾次
    val pity4: Int = 0,               // 距離上次四星已經抽了幾次
    val guaranteed5: Boolean = false, // 下次五星必為 UP（大保底）
    val guaranteed4: Boolean = false, // 下次四星必為 UP
    val totalPulls: Int = 0
)

data class PullRecord(
    val item: Item,
    val bannerId: String,
    val pityCount: Int,       // 五星 = 第幾抽出貨；四星 = 第幾抽出貨；三星 = 0
    val isFeatured: Boolean,
    val isNew: Boolean = false   // 這次是否第一次獲得（不存檔，只用於顯示 NEW）
)
