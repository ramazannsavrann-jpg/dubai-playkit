package com.dubaiplaykit.app.ads

import android.app.Activity
import android.os.SystemClock
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.viewinterop.AndroidView
import com.dubaiplaykit.app.BuildConfig
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Reklam yönetimi:
 *  - Açılışta Google'ın onay formu (AB/İngiltere'de zorunlu) gösterilir.
 *  - Onaydan sonra AdMob başlatılır.
 *  - Altta küçük banner, araç açılışlarında ara sıra tam ekran reklam.
 * Reklam kimlikleri app/build.gradle.kts içindeki BuildConfig alanlarından gelir.
 */
object Ads {
    /** Kaç araç açılışında bir tam ekran reklam denensin. */
    private const val TOOLS_PER_INTERSTITIAL = 4
    /** İki tam ekran reklam arasında en az bu kadar süre geçsin. */
    private const val MIN_INTERVAL_MS = 3 * 60 * 1000L

    private val initStarted = AtomicBoolean(false)
    private var consentInfo: ConsentInformation? = null
    private var interstitial: InterstitialAd? = null
    private var loadingInterstitial = false
    private var toolOpens = 0
    private var lastShownAt = 0L

    /** Banner, AdMob hazır olunca gösterilir. */
    var ready by mutableStateOf(false)
        private set

    /** Ayarlarda "Gizlilik seçenekleri" düğmesi gösterilsin mi (AB kullanıcıları için). */
    var privacyOptionsRequired by mutableStateOf(false)
        private set

    fun start(activity: Activity) {
        val info = UserMessagingPlatform.getConsentInformation(activity)
        consentInfo = info
        val params = ConsentRequestParameters.Builder().build()
        info.requestConsentInfoUpdate(
            activity,
            params,
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { _ ->
                    privacyOptionsRequired = info.privacyOptionsRequirementStatus ==
                        ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
                    if (info.canRequestAds()) initAds(activity)
                }
            },
            { _ -> if (info.canRequestAds()) initAds(activity) }
        )
        // Önceki oturumdan onay varsa beklemeden başla.
        if (info.canRequestAds()) initAds(activity)
    }

    private fun initAds(activity: Activity) {
        if (!initStarted.compareAndSet(false, true)) return
        Thread {
            MobileAds.initialize(activity.applicationContext) {
                activity.runOnUiThread {
                    ready = true
                    loadInterstitial(activity)
                }
            }
        }.start()
    }

    fun showPrivacyOptions(activity: Activity) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { _ -> }
    }

    private fun loadInterstitial(activity: Activity) {
        if (!ready || loadingInterstitial || interstitial != null) return
        loadingInterstitial = true
        InterstitialAd.load(
            activity,
            BuildConfig.ADMOB_INTERSTITIAL_ID,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitial = ad
                    loadingInterstitial = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitial = null
                    loadingInterstitial = false
                }
            }
        )
    }

    /** Bir araç açıldığında çağrılır; uygun zamansa tam ekran reklam gösterir. */
    fun onToolOpened(activity: Activity) {
        if (!ready) return
        toolOpens++
        val now = SystemClock.elapsedRealtime()
        val ad = interstitial
        val due = toolOpens >= TOOLS_PER_INTERSTITIAL &&
            (lastShownAt == 0L || now - lastShownAt >= MIN_INTERVAL_MS)
        if (due && ad != null) {
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    interstitial = null
                    loadInterstitial(activity)
                }

                override fun onAdFailedToShowFullScreenContent(e: com.google.android.gms.ads.AdError) {
                    interstitial = null
                    loadInterstitial(activity)
                }
            }
            toolOpens = 0
            lastShownAt = now
            ad.show(activity)
        } else if (ad == null) {
            loadInterstitial(activity)
        }
    }
}

/** Ekran genişliğine uyan alt banner. AdMob hazır değilse hiç yer kaplamaz. */
@Composable
fun BannerAd(modifier: Modifier = Modifier) {
    if (!Ads.ready) return
    val widthDp = LocalConfiguration.current.screenWidthDp
    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { context ->
            AdView(context).apply {
                setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, widthDp))
                adUnitId = BuildConfig.ADMOB_BANNER_ID
                adListener = object : AdListener() {}
                loadAd(AdRequest.Builder().build())
            }
        },
        onRelease = { it.destroy() }
    )
}
