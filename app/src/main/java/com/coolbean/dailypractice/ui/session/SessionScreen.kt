package com.coolbean.dailypractice.ui.session

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.coolbean.dailypractice.R
import com.coolbean.dailypractice.audio.rememberSessionSounds
import com.coolbean.dailypractice.ui.components.CircularTimer
import com.coolbean.dailypractice.ui.components.PoseImage

/**
 * Buổi tập hằng ngày: giữ tư thế → nghỉ 20 giây → tư thế kế tiếp → màn chúc mừng.
 * Thay cho `PlayDailyYoga` của bản cũ.
 */
@Composable
fun SessionScreen(
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SessionViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val sounds = rememberSessionSounds()
    var confirmExit by remember { mutableStateOf(false) }

    // Người tập đặt máy xuống chiếu, không chạm màn hình — giữ màn hình sáng
    // để buổi tập không bị ngắt giữa chừng.
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    // Rời khỏi màn hình (bấm Home, chuyển app, quảng cáo che lên) thì dừng đếm ngược,
    // nếu không đồng hồ vẫn chạy và tiếng báo phát ra dưới nền.
    LifecycleResumeEffect(viewModel) {
        viewModel.resume()
        onPauseOrDispose { viewModel.pause() }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            viewModel.cues.collect { cue ->
                when (cue) {
                    SessionCue.Start -> sounds.playStart()
                    SessionCue.Done -> sounds.playDone()
                }
            }
        }
    }

    BackHandler(enabled = state !is SessionUiState.Finished) { confirmExit = true }

    if (confirmExit) {
        AlertDialog(
            onDismissRequest = { confirmExit = false },
            title = { Text(stringResource(R.string.quit_session_title)) },
            text = { Text(stringResource(R.string.quit_session_message)) },
            confirmButton = {
                TextButton(onClick = { confirmExit = false; onExit() }) {
                    Text(stringResource(R.string.quit))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmExit = false }) {
                    Text(stringResource(R.string.keep_going))
                }
            },
        )
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when (val current = state) {
            SessionUiState.Loading -> CircularProgressIndicator()

            is SessionUiState.Hold -> HoldContent(
                state = current,
                onStart = viewModel::startFirstPose,
                onDone = viewModel::finishPose,
            )

            is SessionUiState.Rest -> RestContent(
                state = current,
                onSkip = viewModel::skipRest,
            )

            is SessionUiState.Finished -> FinishedContent(
                poseCount = current.poseCount,
                onExit = onExit,
            )
        }
    }
}

@Composable
private fun HoldContent(
    state: SessionUiState.Hold,
    onStart: () -> Unit,
    onDone: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        SessionProgress(current = state.poseIndex + 1, total = state.poseCount)

        Text(text = state.pose.name, style = MaterialTheme.typography.headlineSmall)

        PoseImage(
            pose = state.pose,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.5f),
        )

        CircularTimer(
            secondsLeft = state.secondsLeft,
            totalSeconds = state.totalSeconds,
            label = stringResource(R.string.timer_hold),
            diameter = 190.dp,
        )

        if (state.running) {
            Button(
                onClick = onDone,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = MaterialTheme.shapes.large,
            ) {
                Icon(Icons.Filled.Check, contentDescription = null)
                Text(
                    text = stringResource(R.string.done),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        } else {
            Button(
                onClick = onStart,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = MaterialTheme.shapes.large,
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Text(
                    text = stringResource(R.string.start_session),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun RestContent(state: SessionUiState.Rest, onSkip: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        SessionProgress(current = state.nextPoseIndex, total = state.poseCount)

        Text(
            text = stringResource(R.string.rest_title),
            style = MaterialTheme.typography.headlineMedium,
        )

        CircularTimer(
            secondsLeft = state.secondsLeft,
            totalSeconds = state.totalSeconds,
            label = stringResource(R.string.timer_rest),
            diameter = 190.dp,
            progressColor = MaterialTheme.colorScheme.secondary,
        )

        Text(
            text = stringResource(R.string.next_pose),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            PoseImage(
                pose = state.nextPose,
                modifier = Modifier.size(72.dp),
                cornerRadius = 18.dp,
                contentPadding = 6.dp,
            )
            Text(
                text = state.nextPose.name,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = 12.dp),
            )
        }

        OutlinedButton(
            onClick = onSkip,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = MaterialTheme.shapes.large,
        ) {
            Icon(Icons.Filled.SkipNext, contentDescription = null)
            Text(
                text = stringResource(R.string.skip_rest),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
    }
}

@Composable
private fun FinishedContent(poseCount: Int, onExit: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
    ) {
        Icon(
            Icons.Outlined.EmojiEvents,
            contentDescription = null,
            modifier = Modifier.size(96.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = stringResource(R.string.session_done_title),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
        )
        Text(
            text = pluralStringResource(R.plurals.session_done_message, poseCount, poseCount),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Button(
            onClick = onExit,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = MaterialTheme.shapes.large,
        ) {
            Text(
                text = stringResource(R.string.back_home),
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Composable
private fun SessionProgress(current: Int, total: Int) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.pose_counter, current, total),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LinearProgressIndicator(
            progress = { if (total == 0) 0f else current.toFloat() / total },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
        )
    }
}
