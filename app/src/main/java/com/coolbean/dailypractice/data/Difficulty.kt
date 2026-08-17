package com.coolbean.dailypractice.data

import kotlin.math.abs

/** Ba mức độ khó, khác nhau ở thời lượng giữ mỗi tư thế. */
enum class Difficulty(val seconds: Int) {
    EASY(30),
    MEDIUM(45),
    HARD(60);

    companion object {
        val DEFAULT = EASY

        /** Suy ra mức độ từ số giây đã lưu (kể cả giá trị cũ không khớp chính xác). */
        fun fromSeconds(seconds: Int): Difficulty =
            entries.minBy { abs(it.seconds - seconds) }
    }
}
