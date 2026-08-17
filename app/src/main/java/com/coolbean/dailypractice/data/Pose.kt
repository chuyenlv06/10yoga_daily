package com.coolbean.dailypractice.data

import kotlinx.serialization.Serializable

/**
 * Một tư thế trong bộ bài tập hằng ngày.
 *
 * @param sanskrit tên Sanskrit thông dụng, hiển thị dưới tên tiếng Anh.
 * @param image tên file ảnh trong `res/drawable` (không có phần mở rộng).
 * @param seconds thời lượng gợi ý riêng của tư thế, dùng cho màn hình hướng dẫn.
 */
@Serializable
data class Pose(
    val id: Int,
    val name: String,
    val sanskrit: String = "",
    val description: String,
    val image: String,
    val seconds: Int,
)
