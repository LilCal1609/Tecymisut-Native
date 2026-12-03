package com.tecymisut.player.data

import android.content.Context
import android.os.Build
import android.os.Bundle
import com.google.firebase.Firebase
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.analytics
import com.google.firebase.crashlytics.crashlytics
import com.google.firebase.messaging.messaging
import com.google.firebase.remoteconfig.ConfigUpdate
import com.google.firebase.remoteconfig.ConfigUpdateListener
import com.google.firebase.remoteconfig.FirebaseRemoteConfigException
import com.google.firebase.remoteconfig.remoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import com.tecymisut.player.BuildConfig
import com.tecymisut.player.R

/**
 * Trung tâm Firebase Android (Analytics + Crashlytics + Remote Config + FCM Push).
 * Thiết kế an toàn (runCatching) để không bao giờ gây crash và chạy êm trên JVM unit test.
 */
object FirebaseTelemetry {
    private const val DEFAULT_YT_ANDROID_VERSION = "20.10.38"
    private const val DEFAULT_YT_WEB_REMIX_VERSION = "1.20261101.01.00"
    const val FCM_TOPIC_UPDATES = "tecymisut_updates"

    @Volatile
    private var initialized = false

    @Volatile
    private var cachedYtAndroidVer: String = DEFAULT_YT_ANDROID_VERSION

    @Volatile
    private var cachedYtWebRemixVer: String = DEFAULT_YT_WEB_REMIX_VERSION

    fun init(context: Context) {
        if (initialized) return
        initialized = true

        // 1. Crashlytics: gắn sẵn thông tin phiên bản & dòng máy để khoanh lỗi nhanh
        runCatching {
            val cr = Firebase.crashlytics
            cr.setCustomKey("app_version", BuildConfig.VERSION_NAME)
            cr.setCustomKey("version_code", BuildConfig.VERSION_CODE)
            cr.setCustomKey("device_model", "${Build.MANUFACTURER} ${Build.MODEL}")
            cr.setCustomKey("android_sdk", Build.VERSION.SDK_INT)
        }

        // 2. Remote Config: nạp mặc định ngay lập tức, fetch nền + lắng nghe cập nhật realtime
        runCatching {
            val rc = Firebase.remoteConfig
            rc.setConfigSettingsAsync(
                remoteConfigSettings {
                    minimumFetchIntervalInSeconds = 3600L
                }
            )
            rc.setDefaultsAsync(R.xml.remote_config_defaults)
            refreshCachedConfig()
            rc.fetchAndActivate().addOnCompleteListener {
                refreshCachedConfig()
            }
            rc.addOnConfigUpdateListener(object : ConfigUpdateListener {
                override fun onUpdate(configUpdate: ConfigUpdate) {
                    rc.activate().addOnCompleteListener { refreshCachedConfig() }
                }

                override fun onError(error: FirebaseRemoteConfigException) = Unit
            })
        }

        // 3. FCM Push: tự đăng ký kênh thông báo cập nhật & tin tức Tecymisut
        runCatching {
            Firebase.messaging.subscribeToTopic(FCM_TOPIC_UPDATES)
        }

        // 4. Analytics: đánh dấu phiên mở app
        runCatching {
            FirebaseAnalytics.getInstance(context).logEvent(FirebaseAnalytics.Event.APP_OPEN, null)
        }
    }

    private fun refreshCachedConfig() {
        runCatching {
            val rc = Firebase.remoteConfig
            rc.getString("yt_android_client_version").trim().takeIf { it.isNotEmpty() }?.let {
                cachedYtAndroidVer = it
            }
            rc.getString("yt_web_remix_version").trim().takeIf { it.isNotEmpty() }?.let {
                cachedYtWebRemixVer = it
            }
        }
    }

    fun ytAndroidClientVersion(): String = cachedYtAndroidVer

    fun ytWebRemixVersion(): String = cachedYtWebRemixVer

    fun setUserId(userId: String?) {
        runCatching {
            Firebase.crashlytics.setUserId(userId.orEmpty())
            Firebase.analytics.setUserId(userId)
        }
    }

    fun recordNonFatal(tag: String, error: Throwable) {
        runCatching {
            Firebase.crashlytics.log(tag)
            Firebase.crashlytics.recordException(error)
        }
    }

    fun logEvent(name: String, params: Map<String, String> = emptyMap()) {
        runCatching {
            val bundle = Bundle().apply {
                params.forEach { (k, v) -> putString(k, v.take(80)) }
            }
            Firebase.analytics.logEvent(name, bundle)
        }
    }
}
