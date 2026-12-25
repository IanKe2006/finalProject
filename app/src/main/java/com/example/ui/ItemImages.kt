package com.example.gachasim.ui

import androidx.annotation.DrawableRes
import com.example.gachasim.R
import com.example.gachasim.data.Item

/** imageKey -> drawable 資源。新增圖片時在這裡登記。 */
object ItemImages {
    private val map: Map<String, Int> = mapOf(
        "three_snow" to R.drawable.three_snow,
        "four_tianzhu" to R.drawable.four_tianzhu,
        "five_guard" to R.drawable.five_guard,
        "five_bird" to R.drawable.five_bird,
        "five_dick" to R.drawable.five_dick,
        "five_yugioh" to R.drawable.five_yugioh
    )

    @DrawableRes
    fun of(item: Item): Int? = item.imageKey?.let { map[it] }
}
