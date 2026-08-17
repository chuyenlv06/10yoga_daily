package com.coolbean.dailypractice.ui.ads

import android.app.Activity
import android.util.Log
import androidx.compose.runtime.compositionLocalOf
import com.google.android.ump.ConsentDebugSettings
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Thu thập đồng ý về quyền riêng tư (Google User Messaging Platform).
 *
 * Bắt buộc với người dùng ở EEA/UK khi app có quảng cáo: phải hỏi trước khi
 * yêu cầu quảng cáo, và phải cho họ đổi lại lựa chọn về sau (màn "Privacy options").
 *
 * Ở ngoài vùng bắt buộc, [ConsentInformation.canRequestAds] trả về true ngay
 * nên luồng này không thêm bất kỳ màn hình nào.
 */
class ConsentManager(private val activity: Activity) {

    private val consentInformation: ConsentInformation =
        UserMessagingPlatform.getConsentInformation(activity)

    private val notified = AtomicBoolean(false)

    /** Người dùng có cần mục "Tuỳ chọn quyền riêng tư" trong Cài đặt hay không. */
    val isPrivacyOptionsRequired: Boolean
        get() = consentInformation.privacyOptionsRequirementStatus ==
            ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED

    /**
     * Cập nhật trạng thái đồng ý, hiện biểu mẫu nếu cần, rồi gọi [onCanRequestAds]
     * đúng một lần khi đã được phép yêu cầu quảng cáo.
     */
    fun gatherConsent(onCanRequestAds: () -> Unit) {
        val params = ConsentRequestParameters.Builder()
            .apply { DEBUG_TEST_DEVICE_HASHED_ID?.let { setConsentDebugSettings(debugSettings(it)) } }
            .setTagForUnderAgeOfConsent(false)
            .build()

        consentInformation.requestConsentInfoUpdate(
            activity,
            params,
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                    if (formError != null) {
                        Log.w(TAG, "Consent form: ${formError.errorCode} ${formError.message}")
                    }
                    notifyIfAllowed(onCanRequestAds)
                }
            },
            { requestError ->
                Log.w(TAG, "Consent info: ${requestError.errorCode} ${requestError.message}")
                notifyIfAllowed(onCanRequestAds)
            },
        )

        // Lựa chọn của lần chạy trước đã đủ để chạy quảng cáo ngay.
        notifyIfAllowed(onCanRequestAds)
    }

    /** Mở lại biểu mẫu để người dùng đổi lựa chọn. */
    fun showPrivacyOptionsForm() {
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { formError ->
            if (formError != null) {
                Log.w(TAG, "Privacy options: ${formError.errorCode} ${formError.message}")
            }
        }
    }

    private fun notifyIfAllowed(onCanRequestAds: () -> Unit) {
        if (consentInformation.canRequestAds() && notified.compareAndSet(false, true)) {
            onCanRequestAds()
        }
    }

    private fun debugSettings(hashedId: String) = ConsentDebugSettings.Builder(activity)
        .setDebugGeography(ConsentDebugSettings.DebugGeography.DEBUG_GEOGRAPHY_EEA)
        .addTestDeviceHashedId(hashedId)
        .build()

    private companion object {
        const val TAG = "ConsentManager"

        /**
         * Chỉ dùng khi cần thử biểu mẫu đồng ý trên máy test: điền mã băm thiết bị
         * do UMP in ra trong logcat rồi chạy lại. Để `null` cho bản phát hành.
         */
        val DEBUG_TEST_DEVICE_HASHED_ID: String? = null
    }
}

val LocalConsentManager = compositionLocalOf<ConsentManager?> { null }
