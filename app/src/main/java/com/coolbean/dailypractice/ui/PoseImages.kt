package com.coolbean.dailypractice.ui

import androidx.annotation.DrawableRes
import com.coolbean.dailypractice.R

/**
 * Ánh xạ tên ảnh trong `poses.json` sang tài nguyên drawable.
 *
 * Bản cũ tra ảnh bằng `Resources.getIdentifier()` (phản chiếu, R8 không thấy được nên
 * dễ mất ảnh khi bật minify). Bảng tĩnh này an toàn hơn và lỗi sẽ lộ ngay khi biên dịch.
 */
@DrawableRes
fun poseImageRes(name: String): Int = when (name) {
    "e1" -> R.drawable.e1
    "e2" -> R.drawable.e2
    "e3" -> R.drawable.e3
    "e4" -> R.drawable.e4
    "e5" -> R.drawable.e5
    "e6" -> R.drawable.e6
    "e7" -> R.drawable.e7
    "e8" -> R.drawable.e8
    "e9" -> R.drawable.e9
    "e10" -> R.drawable.e10
    else -> R.drawable.e1
}
