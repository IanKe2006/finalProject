package com.example.gachasim.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.example.gachasim.data.BannerData
import com.example.gachasim.data.BannerState
import com.example.gachasim.data.GachaEngine
import com.example.gachasim.data.GachaRepository
import com.example.gachasim.data.PullRecord

class GachaViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = GachaRepository(app)
    private val engine = GachaEngine()

    var selectedBanner by mutableStateOf(0)
        private set

    var states by mutableStateOf(
        BannerData.all.associate { it.id to repo.loadState(it.id) }
    )
        private set

    var history by mutableStateOf(repo.loadHistory())
        private set

    var collection by mutableStateOf(repo.loadCollection(history))
        private set

    var lastResults by mutableStateOf<List<PullRecord>>(emptyList())
        private set

    fun selectBanner(index: Int) {
        selectedBanner = index
    }

    fun pull(times: Int) {
        val banner = BannerData.all[selectedBanner]
        var state: BannerState = states.getValue(banner.id)
        val results = mutableListOf<PullRecord>()
        repeat(times) {
            val (record, newState) = engine.pull(banner, state)
            results += record
            state = newState
        }
        // 標記「第一次獲得」(NEW)，並更新圖鑑
        val known = collection.filterValues { it > 0 }.keys.toMutableSet()
        val marked = results.map { it.copy(isNew = known.add(it.item.name)) }
        val newCollection = collection.toMutableMap()
        marked.forEach { newCollection[it.item.name] = (newCollection[it.item.name] ?: 0) + 1 }
        collection = newCollection
        repo.saveCollection(newCollection)

        states = states + (banner.id to state)
        repo.saveState(banner.id, state)
        history = (history + marked).takeLast(GachaRepository.MAX_HISTORY)
        repo.saveHistory(history)
        lastResults = marked
    }

    fun dismissResults() {
        lastResults = emptyList()
    }

    fun resetAll() {
        repo.clearAll()
        states = BannerData.all.associate { it.id to BannerState() }
        history = emptyList()
        collection = emptyMap()
        lastResults = emptyList()
    }
}
