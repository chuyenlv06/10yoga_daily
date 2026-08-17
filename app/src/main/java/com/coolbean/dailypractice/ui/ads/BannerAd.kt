package com.coolbean.dailypractice.ui.ads

import android.graphics.Color
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import com.coolbean.dailypractice.R
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

/**
 * Banner thích ứng theo bề rộng thực tế (SMART_BANNER của bản cũ đã bị Google khai tử).
 * [AdView] được huỷ trong `onRelease` nên không giữ lại sau khi màn hình đóng.
 */
private const val MAX_BANNER_HEIGHT_DP = 60

@Composable
fun BannerAd(modifier: Modifier = Modifier) {
    // Chưa qua bước đồng ý quyền riêng tư thì không yêu cầu quảng cáo.
    if (!LocalAdsEnabled.current) return

    val adUnitId = stringResource(R.string.yoga_poses_banner)

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val widthDp = maxWidth.value.toInt()
        val context = LocalContext.current
        val adSize = remember(widthDp) {
            // Ba ham getCurrentOrientation/Portrait/Landscape...AnchoredAdaptive da bi khai tu
            // o SDK 25. Ban "large anchored" thay the lai cao toi ~100dp, an nhieu man hinh va
            // de lai vien den quanh mau quang cao thap hon. Dung inline adaptive chan o 60dp:
            // van tu co gian theo be rong, nhung khong chiem qua nhieu cho.
            AdSize.getInlineAdaptiveBannerAdSize(widthDp, MAX_BANNER_HEIGHT_DP)
        }

        AndroidView(
            modifier = Modifier.fillMaxWidth(),
            factory = { ctx ->
                AdView(ctx).apply {
                    setAdSize(adSize)
                    this.adUnitId = adUnitId
                    // Khung quang cao thich ung thuong cao hon ban than mau quang cao;
                    // de nen trong suot cho phan thua an theo nen app thay vi thanh vien den.
                    setBackgroundColor(Color.TRANSPARENT)
                    loadAd(AdRequest.Builder().build())
                }
            },
            onRelease = { adView -> adView.destroy() },
        )
    }
}
