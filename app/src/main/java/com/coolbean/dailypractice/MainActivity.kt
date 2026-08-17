package com.coolbean.dailypractice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.coolbean.dailypractice.ui.ads.ConsentManager
import com.coolbean.dailypractice.ui.ads.LocalConsentManager
import com.coolbean.dailypractice.ui.ads.ProvideInterstitialAds
import com.coolbean.dailypractice.ui.navigation.EasyDailyYogaApp
import com.coolbean.dailypractice.ui.theme.EasyDailyYogaTheme
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Activity duy nhất của app; toàn bộ màn hình là Compose. */
class MainActivity : ComponentActivity() {

    private lateinit var consentManager: ConsentManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        var adsEnabled by mutableStateOf(false)

        consentManager = ConsentManager(this)
        consentManager.gatherConsent {
            lifecycleScope.launch {
                // Khởi tạo SDK ngoài main thread để không giật lúc mở app.
                withContext(Dispatchers.IO) { MobileAds.initialize(this@MainActivity) }
                adsEnabled = true
            }
        }

        setContent {
            EasyDailyYogaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    CompositionLocalProvider(LocalConsentManager provides consentManager) {
                        ProvideInterstitialAds(adsEnabled = adsEnabled) {
                            EasyDailyYogaApp(onQuitApp = { finish() })
                        }
                    }
                }
            }
        }
    }
}
