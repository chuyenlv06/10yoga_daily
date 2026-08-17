package com.coolbean.dailypractice.ui.ads

import android.app.Activity
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.activity.compose.LocalActivity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import com.coolbean.dailypractice.R
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

/**
 * Giữ sẵn một quảng cáo xen kẽ và nạp lại sau mỗi lần hiển thị.
 *
 * Chỉ hiện ở đúng những điểm bản cũ đã hiện: xem xong một tư thế, thoát buổi tập,
 * đóng màn giới thiệu, lưu độ khó, và cứ mỗi [POSES_PER_AD] lần mở tư thế.
 */
class InterstitialAdController(context: Context, private val adUnitId: String) {

    private val appContext = context.applicationContext
    private var ad: InterstitialAd? = null
    private var poseOpenCount = 0

    fun load() {
        if (ad != null) return
        InterstitialAd.load(
            appContext,
            adUnitId,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(interstitialAd: InterstitialAd) {
                    interstitialAd.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() {
                            ad = null
                            load()
                        }

                        override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                            ad = null
                            load()
                        }
                    }
                    ad = interstitialAd
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    ad = null
                }
            },
        )
    }

    fun show(activity: Activity?) {
        val loaded = ad ?: return
        if (activity == null) return
        ad = null
        loaded.show(activity)
    }

    /** Đếm số lần mở tư thế, cứ đủ [POSES_PER_AD] lần thì hiện quảng cáo một lần. */
    fun showEveryFewPoses(activity: Activity?) {
        poseOpenCount++
        if (poseOpenCount % POSES_PER_AD == 0) show(activity)
    }

    private companion object {
        const val POSES_PER_AD = 3
    }
}

val LocalInterstitialAds = compositionLocalOf<InterstitialAdController?> { null }

/** Đã được phép yêu cầu quảng cáo chưa (sau khi thu thập đồng ý và khởi tạo SDK). */
val LocalAdsEnabled = compositionLocalOf { false }

/**
 * Tạo controller ở gốc cây UI để mọi màn hình dùng chung một quảng cáo đã nạp sẵn.
 * Chỉ nạp sau khi [adsEnabled] bật, tức là người dùng đã qua bước đồng ý.
 */
@Composable
fun ProvideInterstitialAds(adsEnabled: Boolean, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val adUnitId = stringResource(R.string.yoga_poses_interstitial)
    val controller = remember { InterstitialAdController(context, adUnitId) }

    LaunchedEffect(adsEnabled) {
        if (adsEnabled) controller.load()
    }

    CompositionLocalProvider(
        LocalInterstitialAds provides controller,
        LocalAdsEnabled provides adsEnabled,
        content = content,
    )
}

/** Trả về hàm hiện quảng cáo gắn sẵn với Activity hiện tại. */
@Composable
fun rememberShowInterstitial(): () -> Unit {
    val controller = LocalInterstitialAds.current
    val activity = LocalActivity.current
    return { controller?.show(activity) }
}

@Composable
fun rememberShowInterstitialEveryFewPoses(): () -> Unit {
    val controller = LocalInterstitialAds.current
    val activity = LocalActivity.current
    return { controller?.showEveryFewPoses(activity) }
}
