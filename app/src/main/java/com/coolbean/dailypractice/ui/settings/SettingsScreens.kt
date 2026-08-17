package com.coolbean.dailypractice.ui.settings

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.StarRate
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.coolbean.dailypractice.R
import com.coolbean.dailypractice.data.Difficulty
import com.coolbean.dailypractice.ui.ads.LocalConsentManager

@Composable
fun SettingsScreen(
    onOpenDifficulty: () -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = viewModel(),
) {
    val context = LocalContext.current
    val difficulty by viewModel.difficulty.collectAsStateWithLifecycle()
    val appName = stringResource(R.string.app_name)
    val shareLabel = stringResource(R.string.setting_share)
    val moreAppsUrl = stringResource(R.string.play_more_apps)
    val privacyPolicyUrl = stringResource(R.string.privacy_policy_url)

    fun openUrl(url: String) {
        context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    }

    fun storeLink() = "https://play.google.com/store/apps/details?id=${context.packageName}"

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineMedium,
        )

        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        ) {
            SettingsRow(
                icon = Icons.Outlined.Tune,
                title = stringResource(R.string.setting_difficulty),
                subtitle = pluralStringResource(
                    R.plurals.seconds_hold, difficulty.seconds, difficulty.seconds
                ),
                onClick = onOpenDifficulty,
            )
            HorizontalDivider()
            SettingsRow(
                icon = Icons.Outlined.Info,
                title = stringResource(R.string.setting_about),
                subtitle = stringResource(R.string.setting_about_subtitle),
                onClick = onOpenAbout,
            )
        }

        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        ) {
            SettingsRow(
                icon = Icons.Outlined.StarRate,
                title = stringResource(R.string.setting_rate),
                subtitle = stringResource(R.string.setting_rate_subtitle),
                onClick = { openUrl(storeLink()) },
            )
            HorizontalDivider()
            SettingsRow(
                icon = Icons.Outlined.Share,
                title = stringResource(R.string.setting_share),
                subtitle = stringResource(R.string.setting_share_subtitle),
                onClick = {
                    val share = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, appName)
                        putExtra(Intent.EXTRA_TEXT, "$appName: ${storeLink()}")
                    }
                    context.startActivity(Intent.createChooser(share, shareLabel))
                },
            )
            HorizontalDivider()
            SettingsRow(
                icon = Icons.Outlined.Storefront,
                title = stringResource(R.string.setting_more_apps),
                subtitle = stringResource(R.string.setting_more_apps_subtitle),
                onClick = { openUrl(moreAppsUrl) },
            )
        }

        val consentManager = LocalConsentManager.current
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        ) {
            // Google Play bắt buộc app có quảng cáo phải cho mở được privacy policy.
            SettingsRow(
                icon = Icons.Outlined.Policy,
                title = stringResource(R.string.setting_privacy_policy),
                subtitle = stringResource(R.string.setting_privacy_policy_subtitle),
                onClick = { openUrl(privacyPolicyUrl) },
            )
            // Chỉ hiện với người dùng thuộc vùng bắt buộc lấy đồng ý (EEA/UK).
            if (consentManager?.isPrivacyOptionsRequired == true) {
                HorizontalDivider()
                SettingsRow(
                    icon = Icons.Outlined.PrivacyTip,
                    title = stringResource(R.string.setting_privacy_options),
                    subtitle = stringResource(R.string.setting_privacy_options_subtitle),
                    onClick = { consentManager.showPrivacyOptionsForm() },
                )
            }
        }
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun DifficultyScreen(
    onSaved: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = viewModel(),
) {
    val context = LocalContext.current
    val current by viewModel.difficulty.collectAsStateWithLifecycle()
    val savedMessage = stringResource(R.string.difficulty_saved)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.difficulty_explainer),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Card(
            modifier = Modifier.selectableGroup(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        ) {
            Difficulty.entries.forEachIndexed { index, level ->
                if (index > 0) HorizontalDivider()
                DifficultyRow(
                    level = level,
                    selected = level == current,
                    onSelect = { viewModel.setDifficulty(level) },
                )
            }
        }

        Button(
            onClick = {
                Toast.makeText(context, savedMessage, Toast.LENGTH_SHORT).show()
                onSaved()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = MaterialTheme.shapes.large,
        ) {
            Text(
                text = stringResource(R.string.save),
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Composable
private fun DifficultyRow(level: Difficulty, selected: Boolean, onSelect: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Column(modifier = Modifier.padding(start = 8.dp)) {
            Text(
                text = stringResource(
                    when (level) {
                        Difficulty.EASY -> R.string.easy
                        Difficulty.MEDIUM -> R.string.medium
                        Difficulty.HARD -> R.string.hard
                    }
                ),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = pluralStringResource(
                    R.plurals.seconds_hold, level.seconds, level.seconds
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun AboutScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = stringResource(R.string.about_body),
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(
            text = stringResource(R.string.health_disclaimer),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 24.dp),
        )
    }
}
