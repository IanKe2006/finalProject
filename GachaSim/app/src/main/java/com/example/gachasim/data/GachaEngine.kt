package com.example.gachasim.data

import kotlin.random.Random

/**
 * 抽卡核心邏輯（純 Kotlin，可單元測試）。
 *
 * 規則（模擬值，依社群研究的近似數據）：
 * - 五星基礎機率 0.6%，第 74 抽起每抽 +6%（軟保底），第 90 抽必出（硬保底）
 * - 四星基礎機率 5.1%，第 9 抽提高，第 10 抽必出四星以上
 * - UP 池：五星 / 四星各 50% 為 UP，歪了則下一次必為 UP
 */
class GachaEngine(private val random: Random = Random.Default) {

    companion object {
        const val HARD_PITY_5 = 90
        const val SOFT_PITY_START = 74
        const val BASE_RATE_5 = 0.006
        const val SOFT_PITY_STEP = 0.06
        const val BASE_RATE_4 = 0.051
        const val HARD_PITY_4 = 10
        const val FEATURED_CHANCE = 0.5
        const val PRIMOGEMS_PER_PULL = 160

        /** pity = 目前已累積、尚未出五星的抽數；回傳「下一抽」出五星的機率 */
        fun fiveStarRate(pity: Int): Double {
            val n = pity + 1
            return when {
                n >= HARD_PITY_5 -> 1.0
                n >= SOFT_PITY_START -> minOf(1.0, BASE_RATE_5 + SOFT_PITY_STEP * (n - SOFT_PITY_START + 1))
                else -> BASE_RATE_5
            }
        }

        fun fourStarRate(pity: Int): Double {
            val n = pity + 1
            return when {
                n >= HARD_PITY_4 -> 1.0
                n == HARD_PITY_4 - 1 -> 0.511
                else -> BASE_RATE_4
            }
        }
    }

    fun pull(banner: Banner, state: BannerState): Pair<PullRecord, BannerState> {
        val n5 = state.pity5 + 1
        val n4 = state.pity4 + 1
        val roll = random.nextDouble()
        val r5 = fiveStarRate(state.pity5)
        val r4 = fourStarRate(state.pity4)

        val rarity = when {
            roll < r5 -> Rarity.FIVE
            roll < r5 + r4 -> Rarity.FOUR
            else -> Rarity.THREE
        }

        return when (rarity) {
            Rarity.FIVE -> {
                val up = banner.featuredFive
                val featured = banner.isEvent && up != null &&
                        (state.guaranteed5 || random.nextDouble() < FEATURED_CHANCE)
                val item = if (featured && up != null) up else banner.fivePool.random(random)
                PullRecord(item, banner.id, n5, featured) to state.copy(
                    pity5 = 0,
                    pity4 = state.pity4 + 1,
                    guaranteed5 = banner.isEvent && up != null && !featured,
                    totalPulls = state.totalPulls + 1
                )
            }

            Rarity.FOUR -> {
                val hasUp = banner.isEvent && banner.featuredFours.isNotEmpty()
                val featured = hasUp &&
                        (state.guaranteed4 || random.nextDouble() < FEATURED_CHANCE)
                val item = if (featured) banner.featuredFours.random(random)
                else banner.fourPool.random(random)
                PullRecord(item, banner.id, n4, featured) to state.copy(
                    pity5 = state.pity5 + 1,
                    pity4 = 0,
                    guaranteed4 = hasUp && !featured,
                    totalPulls = state.totalPulls + 1
                )
            }

            Rarity.THREE -> {
                val item = banner.threePool.random(random)
                PullRecord(item, banner.id, 0, false) to state.copy(
                    pity5 = state.pity5 + 1,
                    pity4 = state.pity4 + 1,
                    totalPulls = state.totalPulls + 1
                )
            }
        }
    }
}
