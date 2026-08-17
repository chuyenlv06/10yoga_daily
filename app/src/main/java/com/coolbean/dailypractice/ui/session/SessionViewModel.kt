package com.coolbean.dailypractice.ui.session

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.coolbean.dailypractice.data.Difficulty
import com.coolbean.dailypractice.data.Pose
import com.coolbean.dailypractice.data.PoseRepository
import com.coolbean.dailypractice.data.SettingsRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/** Trạng thái buổi tập hằng ngày: giữ tư thế → nghỉ → tư thế kế → ... → hoàn thành. */
sealed interface SessionUiState {

    data object Loading : SessionUiState

    data class Hold(
        val poseIndex: Int,
        val poseCount: Int,
        val pose: Pose,
        val secondsLeft: Int,
        val totalSeconds: Int,
        val running: Boolean,
    ) : SessionUiState

    data class Rest(
        val nextPoseIndex: Int,
        val poseCount: Int,
        val nextPose: Pose,
        val secondsLeft: Int,
        val totalSeconds: Int,
    ) : SessionUiState

    data class Finished(val poseCount: Int) : SessionUiState
}

sealed interface SessionCue {
    data object Start : SessionCue
    data object Done : SessionCue
}

class SessionViewModel(application: Application) : AndroidViewModel(application) {

    private val poseRepository = PoseRepository(application)
    private val settingsRepository = SettingsRepository(application)

    private val _state = MutableStateFlow<SessionUiState>(SessionUiState.Loading)
    val state: StateFlow<SessionUiState> = _state.asStateFlow()

    private val cueChannel = Channel<SessionCue>(Channel.BUFFERED)
    val cues = cueChannel.receiveAsFlow()

    private var poses: List<Pose> = emptyList()
    private var holdSeconds: Int = Difficulty.DEFAULT.seconds
    private var timer: Job? = null
    private var paused = false

    init {
        viewModelScope.launch {
            poses = poseRepository.poses()
            holdSeconds = settingsRepository.difficulty.first().seconds
            if (poses.isNotEmpty()) {
                _state.value = holdState(poseIndex = 0, running = false)
            }
        }
    }

    /** Người dùng bấm "Bắt đầu" ở tư thế đầu tiên. */
    fun startFirstPose() {
        val current = _state.value as? SessionUiState.Hold ?: return
        if (current.running) return
        _state.value = current.copy(running = true)
        cueChannel.trySend(SessionCue.Start)
        runHoldTimer()
    }

    /** Bấm "Xong" — bỏ qua phần thời gian còn lại của tư thế hiện tại. */
    fun finishPose() {
        val current = _state.value as? SessionUiState.Hold ?: return
        timer?.cancel()
        cueChannel.trySend(SessionCue.Done)
        goAfterPose(current.poseIndex)
    }

    /** Bấm "Bỏ qua" trong lúc nghỉ. */
    fun skipRest() {
        val current = _state.value as? SessionUiState.Rest ?: return
        timer?.cancel()
        beginPose(current.nextPoseIndex)
    }

    private fun goAfterPose(poseIndex: Int) {
        if (poseIndex >= poses.lastIndex) {
            _state.value = SessionUiState.Finished(poses.size)
        } else {
            beginRest(nextPoseIndex = poseIndex + 1)
        }
    }

    /**
     * Màn hình rời khỏi trạng thái hiển thị (bấm Home, chuyển app, quảng cáo che lên):
     * dừng đồng hồ để không đếm ngược và không phát tiếng báo dưới nền.
     */
    fun pause() {
        if (paused) return
        paused = true
        timer?.cancel()
        timer = null
    }

    /** Quay lại màn hình: chạy tiếp từ đúng số giây còn lại. */
    fun resume() {
        if (!paused) return
        paused = false
        when (val current = _state.value) {
            is SessionUiState.Hold -> if (current.running) runHoldTimer()
            is SessionUiState.Rest -> runRestTimer()
            else -> Unit
        }
    }

    private fun beginRest(nextPoseIndex: Int) {
        _state.value = SessionUiState.Rest(
            nextPoseIndex = nextPoseIndex,
            poseCount = poses.size,
            nextPose = poses[nextPoseIndex],
            secondsLeft = REST_SECONDS,
            totalSeconds = REST_SECONDS,
        )
        runRestTimer()
    }

    private fun runRestTimer() {
        timer?.cancel()
        timer = viewModelScope.launch {
            while (true) {
                delay(TICK_MILLIS)
                val current = _state.value as? SessionUiState.Rest ?: return@launch
                val left = current.secondsLeft - 1
                if (left <= 0) {
                    beginPose(current.nextPoseIndex)
                    return@launch
                }
                _state.value = current.copy(secondsLeft = left)
            }
        }
    }

    /** Các tư thế sau tư thế đầu tiên tự chạy ngay, giống bản cũ. */
    private fun beginPose(poseIndex: Int) {
        _state.value = holdState(poseIndex = poseIndex, running = true)
        cueChannel.trySend(SessionCue.Start)
        runHoldTimer()
    }

    private fun runHoldTimer() {
        timer?.cancel()
        timer = viewModelScope.launch {
            while (true) {
                delay(TICK_MILLIS)
                val current = _state.value as? SessionUiState.Hold ?: return@launch
                val left = current.secondsLeft - 1
                if (left <= 0) {
                    cueChannel.trySend(SessionCue.Done)
                    goAfterPose(current.poseIndex)
                    return@launch
                }
                _state.value = current.copy(secondsLeft = left)
            }
        }
    }

    private fun holdState(poseIndex: Int, running: Boolean) = SessionUiState.Hold(
        poseIndex = poseIndex,
        poseCount = poses.size,
        pose = poses[poseIndex],
        secondsLeft = holdSeconds,
        totalSeconds = holdSeconds,
        running = running,
    )

    override fun onCleared() {
        timer?.cancel()
    }

    private companion object {
        const val REST_SECONDS = 20
        const val TICK_MILLIS = 1_000L
    }
}
