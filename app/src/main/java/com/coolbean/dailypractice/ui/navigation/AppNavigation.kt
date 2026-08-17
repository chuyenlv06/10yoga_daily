package com.coolbean.dailypractice.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import com.coolbean.dailypractice.R
import com.coolbean.dailypractice.ui.ads.BannerAd
import com.coolbean.dailypractice.ui.ads.rememberShowInterstitial
import com.coolbean.dailypractice.ui.ads.rememberShowInterstitialEveryFewPoses
import com.coolbean.dailypractice.ui.home.HomeScreen
import com.coolbean.dailypractice.ui.poses.PoseDetailScreen
import com.coolbean.dailypractice.ui.poses.PoseListScreen
import com.coolbean.dailypractice.ui.session.SessionScreen
import com.coolbean.dailypractice.ui.settings.AboutScreen
import com.coolbean.dailypractice.ui.settings.DifficultyScreen
import com.coolbean.dailypractice.ui.settings.SettingsScreen
import com.coolbean.dailypractice.ui.tips.TipDetailScreen
import com.coolbean.dailypractice.ui.tips.TipsScreen

object Routes {
    const val HOME = "home"
    const val POSES = "poses"
    const val POSE_DETAIL = "poses/{poseId}"
    const val TIPS = "tips"
    const val TIP_DETAIL = "tips/{tipIndex}"
    const val SETTINGS = "settings"
    const val DIFFICULTY = "settings/difficulty"
    const val ABOUT = "settings/about"
    const val SESSION = "session"

    fun poseDetail(poseId: Int) = "poses/$poseId"
    fun tipDetail(tipIndex: Int) = "tips/$tipIndex"
}

private enum class TopLevel(
    val route: String,
    val icon: ImageVector,
    val labelRes: Int,
) {
    HOME(Routes.HOME, Icons.Filled.Home, R.string.tab_home),
    POSES(Routes.POSES, Icons.Filled.SelfImprovement, R.string.tab_poses),
    TIPS(Routes.TIPS, Icons.Filled.TipsAndUpdates, R.string.tab_tips),
    SETTINGS(Routes.SETTINGS, Icons.Filled.Settings, R.string.tab_settings),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EasyDailyYogaApp(onQuitApp: () -> Unit) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isSession = currentRoute == Routes.SESSION
    val isTopLevel = TopLevel.entries.any { it.route == currentRoute }

    var confirmQuit by remember { mutableStateOf(false) }
    val showInterstitial = rememberShowInterstitial()
    val showPoseInterstitial = rememberShowInterstitialEveryFewPoses()

    // Bấm Back ở màn hình gốc: hỏi trước khi thoát, giống bản cũ.
    BackHandler(enabled = currentRoute == Routes.HOME) { confirmQuit = true }

    if (confirmQuit) {
        QuitAppDialog(
            onDismiss = { confirmQuit = false },
            onQuit = { confirmQuit = false; onQuitApp() },
        )
    }

    Scaffold(
        topBar = {
            // Các tab gốc đã có tiêu đề lớn ngay trong nội dung, chỉ màn hình con mới
            // cần thanh trên cùng để có nút quay lại.
            if (!isSession && !isTopLevel) {
                TopAppBar(
                    title = { Text(screenTitle(currentRoute)) },
                    navigationIcon = {
                        IconButton(onClick = { navController.navigateUp() }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.back),
                            )
                        }
                    },
                )
            }
        },
        bottomBar = {
            Column {
                BannerAd()
                if (!isSession) {
                    NavigationBar {
                        TopLevel.entries.forEach { item ->
                            val selected = backStackEntry?.destination?.hierarchy
                                ?.any { it.route == item.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(item.icon, contentDescription = null) },
                                label = { Text(stringResource(item.labelRes)) },
                            )
                        }
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    onStartSession = { navController.navigate(Routes.SESSION) },
                    onOpenPoses = { navController.navigate(Routes.POSES) },
                    onOpenTips = { navController.navigate(Routes.TIPS) },
                )
            }

            composable(Routes.POSES) {
                PoseListScreen(
                    onPoseClick = { pose ->
                        showPoseInterstitial()
                        navController.navigate(Routes.poseDetail(pose.id))
                    },
                )
            }

            composable(
                route = Routes.POSE_DETAIL,
                arguments = listOf(navArgument("poseId") { type = NavType.IntType }),
            ) { entry ->
                val poseId = entry.arguments?.getInt("poseId") ?: return@composable
                PoseDetailScreen(
                    poseId = poseId,
                    onFinished = {
                        showInterstitial()
                        navController.navigateUp()
                    },
                )
            }

            composable(Routes.TIPS) {
                TipsScreen(onTipClick = { tip -> navController.navigate(Routes.tipDetail(tip.index)) })
            }

            composable(
                route = Routes.TIP_DETAIL,
                arguments = listOf(navArgument("tipIndex") { type = NavType.IntType }),
            ) { entry ->
                TipDetailScreen(tipIndex = entry.arguments?.getInt("tipIndex") ?: 0)
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(
                    onOpenDifficulty = { navController.navigate(Routes.DIFFICULTY) },
                    onOpenAbout = { navController.navigate(Routes.ABOUT) },
                )
            }

            composable(Routes.DIFFICULTY) {
                DifficultyScreen(
                    onSaved = {
                        showInterstitial()
                        navController.navigateUp()
                    },
                )
            }

            composable(Routes.ABOUT) { AboutScreen() }

            composable(Routes.SESSION) {
                SessionScreen(
                    onExit = {
                        showInterstitial()
                        navController.navigateUp()
                    },
                )
            }
        }
    }
}

@Composable
private fun screenTitle(route: String?): String = stringResource(
    when (route) {
        Routes.POSES -> R.string.tab_poses
        Routes.POSE_DETAIL -> R.string.pose_detail_title
        Routes.TIPS -> R.string.tab_tips
        Routes.TIP_DETAIL -> R.string.tab_tips
        Routes.SETTINGS -> R.string.tab_settings
        Routes.DIFFICULTY -> R.string.setting_difficulty
        Routes.ABOUT -> R.string.setting_about
        else -> R.string.app_name
    }
)

@Composable
private fun QuitAppDialog(onDismiss: () -> Unit, onQuit: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.quit_app_title)) },
        text = { Text(stringResource(R.string.quit_app_message)) },
        confirmButton = {
            TextButton(onClick = onQuit) { Text(stringResource(R.string.quit)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
    )
}
