package com.example.gachasim.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** 用 SharedPreferences 儲存保底進度與抽卡紀錄 */
class GachaRepository(context: Context) {

    private val prefs = context.getSharedPreferences("gacha_prefs", Context.MODE_PRIVATE)

    companion object {
        const val MAX_HISTORY = 500
    }

    fun loadState(bannerId: String): BannerState = BannerState(
        pity5 = prefs.getInt("${bannerId}_pity5", 0),
        pity4 = prefs.getInt("${bannerId}_pity4", 0),
        guaranteed5 = prefs.getBoolean("${bannerId}_g5", false),
        guaranteed4 = prefs.getBoolean("${bannerId}_g4", false),
        totalPulls = prefs.getInt("${bannerId}_total", 0)
    )

    fun saveState(bannerId: String, s: BannerState) {
        prefs.edit()
            .putInt("${bannerId}_pity5", s.pity5)
            .putInt("${bannerId}_pity4", s.pity4)
            .putBoolean("${bannerId}_g5", s.guaranteed5)
            .putBoolean("${bannerId}_g4", s.guaranteed4)
            .putInt("${bannerId}_total", s.totalPulls)
            .apply()
    }

    fun loadHistory(): List<PullRecord> {
        val raw = prefs.getString("history", "[]") ?: "[]"
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                PullRecord(
                    item = Item(
                        name = o.getString("n"),
                        rarity = Rarity.fromStars(o.getInt("s")),
                        type = ItemType.valueOf(o.getString("t")),
                        imageKey = o.optString("i", "").ifEmpty { null }
                    ),
                    bannerId = o.getString("b"),
                    pityCount = o.getInt("p"),
                    isFeatured = o.getBoolean("f")
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveHistory(list: List<PullRecord>) {
        val arr = JSONArray()
        list.takeLast(MAX_HISTORY).forEach { r ->
            arr.put(
                JSONObject()
                    .put("n", r.item.name)
                    .put("s", r.item.rarity.stars)
                    .put("t", r.item.type.name)
                    .put("i", r.item.imageKey ?: "")
                    .put("b", r.bannerId)
                    .put("p", r.pityCount)
                    .put("f", r.isFeatured)
            )
        }
        prefs.edit().putString("history", arr.toString()).apply()
    }

    /** 圖鑑：物品名稱 -> 獲得次數。第一次使用時，由既有紀錄補算。 */
    fun loadCollection(history: List<PullRecord>): Map<String, Int> {
        val raw = prefs.getString("collection", null)
        if (raw == null) {
            val initial = history.groupingBy { it.item.name }.eachCount()
            saveCollection(initial)
            return initial
        }
        return try {
            val o = JSONObject(raw)
            o.keys().asSequence().associateWith { o.getInt(it) }
        } catch (e: Exception) {
            emptyMap()
        }
    }

    fun saveCollection(map: Map<String, Int>) {
        val o = JSONObject()
        map.forEach { (k, v) -> o.put(k, v) }
        prefs.edit().putString("collection", o.toString()).apply()
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }
}
