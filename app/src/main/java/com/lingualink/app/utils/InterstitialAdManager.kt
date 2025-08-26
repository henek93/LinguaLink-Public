package com.lingualink.app.utils

import android.app.Activity
import android.content.Context
import android.util.Log
import com.yandex.mobile.ads.common.AdRequestConfiguration
import com.yandex.mobile.ads.common.AdRequestError
import com.yandex.mobile.ads.common.ImpressionData
import com.yandex.mobile.ads.interstitial.InterstitialAd
import com.yandex.mobile.ads.interstitial.InterstitialAdEventListener
import com.yandex.mobile.ads.interstitial.InterstitialAdLoadListener
import com.yandex.mobile.ads.interstitial.InterstitialAdLoader

class InterstitialAdManager(
    private val context: Context,
    private val adUnitId: String
) {
    private var interstitialAd: InterstitialAd? = null
    private val interstitialAdLoader = InterstitialAdLoader(context)

    init {
        interstitialAdLoader.setAdLoadListener(object : InterstitialAdLoadListener {
            override fun onAdLoaded(ad: InterstitialAd) {
                interstitialAd = ad
                Log.d("InterstitialAd", "Ad loaded successfully")
            }

            override fun onAdFailedToLoad(error: AdRequestError) {
                Log.e("InterstitialAd", "Load failed: ${error.description}")
            }
        })
    }

    fun loadAd() {
        val config = AdRequestConfiguration.Builder(adUnitId).build()
        interstitialAdLoader.loadAd(config)
    }

    fun loadAndShow(onAdDismissed: () -> Unit) {
        interstitialAdLoader.setAdLoadListener(object : InterstitialAdLoadListener {
            override fun onAdLoaded(ad: InterstitialAd) {
                interstitialAd = ad
                showAd(onAdDismissed)
            }

            override fun onAdFailedToLoad(error: AdRequestError) {
                Log.e("InterstitialAd", "Failed to load: ${error.description}")
                onAdDismissed() // Вызываем onAdDismissed, чтобы продолжить выполнение, даже если реклама не загрузилась
            }
        })
        val config = AdRequestConfiguration.Builder(adUnitId).build()
        interstitialAdLoader.loadAd(config)
    }

    fun showAd(onAdDismissed: () -> Unit) {
        interstitialAd?.apply {
            setAdEventListener(object : InterstitialAdEventListener {
                override fun onAdShown() {
                    Log.d("InterstitialAd", "Ad shown")
                }

                override fun onAdFailedToShow(adError: com.yandex.mobile.ads.common.AdError) {
                    Log.e("InterstitialAd", "Failed to show: ${adError.description}")
                    cleanup()
                    onAdDismissed()
                }

                override fun onAdDismissed() {
                    Log.d("InterstitialAd", "Ad dismissed")
                    cleanup()
                    onAdDismissed()
                }

                override fun onAdClicked() {
                    Log.d("InterstitialAd", "Ad clicked")
                }

                override fun onAdImpression(impressionData: ImpressionData?) {
                    Log.d("InterstitialAd", "Ad impression recorded")
                }
            })
            show(context as? Activity ?: return)
        } ?: run {
            Log.w("InterstitialAd", "Ad not ready")
            onAdDismissed() // Вызываем onAdDismissed, если реклама не готова
        }
    }

    private fun cleanup() {
        interstitialAd?.setAdEventListener(null)
        interstitialAd = null
    }

    fun destroy() {
        cleanup()
        interstitialAdLoader.setAdLoadListener(null)
    }
}