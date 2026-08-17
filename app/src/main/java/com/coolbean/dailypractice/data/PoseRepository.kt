package com.coolbean.dailypractice.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * Nguồn dữ liệu bài tập: đọc một lần từ `assets/poses.json` rồi giữ trong bộ nhớ.
 *
 * Bản cũ chép file SQLite từ assets sang thư mục databases ngay trên main thread
 * mỗi lần mở app; ở đây chỉ còn một lần đọc file nhỏ trên [Dispatchers.IO].
 */
class PoseRepository(context: Context) {

    private val assets = context.applicationContext.assets

    @Volatile
    private var cached: List<Pose>? = null

    suspend fun poses(): List<Pose> {
        cached?.let { return it }
        val loaded = withContext(Dispatchers.IO) {
            val raw = assets.open(ASSET_NAME).use { it.readBytes().decodeToString() }
            json.decodeFromString<List<Pose>>(raw)
        }
        cached = loaded
        return loaded
    }

    private companion object {
        const val ASSET_NAME = "poses.json"
        val json = Json { ignoreUnknownKeys = true }
    }
}
