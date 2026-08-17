package com.coolbean.dailypractice.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.coolbean.dailypractice.R

/**
 * Hai tiếng báo dùng trong lúc tập: còi khi bắt đầu, chuông khi xong.
 *
 * Bản cũ tạo [android.media.MediaPlayer] mới ở mỗi màn hình và không bao giờ gọi
 * `release()`. Ở đây dùng [SoundPool] cho âm ngắn và giải phóng theo vòng đời màn hình.
 */
class SessionSounds(context: Context) {

    private val pool = SoundPool.Builder()
        .setMaxStreams(2)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val startId = pool.load(context, R.raw.whistle, 1)
    private val doneId = pool.load(context, R.raw.ding, 1)

    fun playStart() = play(startId)

    fun playDone() = play(doneId)

    private fun play(soundId: Int) {
        pool.play(soundId, 1f, 1f, 1, 0, 1f)
    }

    fun release() = pool.release()
}

@Composable
fun rememberSessionSounds(): SessionSounds {
    val context = LocalContext.current.applicationContext
    val sounds = remember { SessionSounds(context) }
    DisposableEffect(sounds) {
        onDispose { sounds.release() }
    }
    return sounds
}
