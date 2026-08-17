package com.coolbean.dailypractice.ui.poses

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.coolbean.dailypractice.R
import com.coolbean.dailypractice.audio.rememberSessionSounds
import com.coolbean.dailypractice.ui.components.CircularTimer
import com.coolbean.dailypractice.ui.components.PoseImage
import kotlinx.coroutines.delay

/**
 * Xem một tư thế và tự bấm giờ theo thời lượng riêng của nó — tương ứng màn
 * "PlayYogaGuide" của bản cũ, nhưng đồng hồ dừng theo vòng đời màn hình.
 */
@Composable
fun PoseDetailScreen(
    poseId: Int,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PosesViewModel = viewModel(),
) {
    val poses by viewModel.poses.collectAsStateWithLifecycle()
    val pose = poses.firstOrNull { it.id == poseId } ?: return

    val sounds = rememberSessionSounds()
    var running by remember(poseId) { mutableStateOf(false) }
    var secondsLeft by remember(poseId) { mutableIntStateOf(pose.seconds) }
    val currentOnFinished by rememberUpdatedState(onFinished)

    // Rời khỏi màn hình thì dừng đếm ngược, quay lại thì chạy tiếp từ số giây còn lại —
    // tránh việc đồng hồ chạy và tiếng chuông kêu khi app đang ở dưới nền.
    var screenResumed by remember { mutableStateOf(true) }
    LifecycleResumeEffect(Unit) {
        screenResumed = true
        onPauseOrDispose { screenResumed = false }
    }

    // Giữ màn hình sáng trong lúc đang bấm giờ.
    val view = LocalView.current
    DisposableEffect(view, running) {
        view.keepScreenOn = running
        onDispose { view.keepScreenOn = false }
    }

    LaunchedEffect(poseId, running, screenResumed) {
        if (!running || !screenResumed) return@LaunchedEffect
        while (secondsLeft > 0) {
            delay(1_000)
            secondsLeft--
        }
        sounds.playDone()
        running = false
        currentOnFinished()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PoseImage(
            pose = pose,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.4f),
        )

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(text = pose.name, style = MaterialTheme.typography.headlineSmall)
            if (pose.sanskrit.isNotEmpty()) {
                Text(
                    text = pose.sanskrit,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (running) {
            CircularTimer(
                secondsLeft = secondsLeft,
                totalSeconds = pose.seconds,
                label = stringResource(R.string.timer_hold),
                diameter = 200.dp,
            )
        }

        Button(
            onClick = {
                if (running) {
                    sounds.playDone()
                    running = false
                    currentOnFinished()
                } else {
                    sounds.playStart()
                    secondsLeft = pose.seconds
                    running = true
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = MaterialTheme.shapes.large,
        ) {
            Icon(
                imageVector = if (running) Icons.Filled.Check else Icons.Filled.PlayArrow,
                contentDescription = null,
            )
            Text(
                text = stringResource(if (running) R.string.done else R.string.start_pose_timer),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = 8.dp),
            )
        }

        Text(
            text = pose.description,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(bottom = 24.dp),
        )
    }
}
