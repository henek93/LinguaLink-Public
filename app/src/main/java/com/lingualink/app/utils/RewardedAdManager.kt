package com.lingualink.app.utils

import android.app.Activity
import android.content.Context
import android.util.Log
import com.yandex.mobile.ads.common.AdError
import com.yandex.mobile.ads.common.AdRequestConfiguration
import com.yandex.mobile.ads.common.AdRequestError
import com.yandex.mobile.ads.common.ImpressionData
import com.yandex.mobile.ads.rewarded.Reward
import com.yandex.mobile.ads.rewarded.RewardedAd
import com.yandex.mobile.ads.rewarded.RewardedAdEventListener
import com.yandex.mobile.ads.rewarded.RewardedAdLoadListener
import com.yandex.mobile.ads.rewarded.RewardedAdLoader

class RewardedAdManager(
    private val context: Context, private val adUnitId: String
) {
    private var rewardedAd: RewardedAd? = null
    private val rewardedAdLoader = RewardedAdLoader(context)

    init {
        rewardedAdLoader.setAdLoadListener(object : RewardedAdLoadListener {
            override fun onAdLoaded(rewarded: RewardedAd) {
                rewardedAd = rewarded
            }

            override fun onAdFailedToLoad(error: AdRequestError) {
                Log.e("RewardedAd", "Load failed: ${error.description}")
            }
        })
    }

    fun loadAd() {
        val config = AdRequestConfiguration.Builder(adUnitId).build()
        rewardedAdLoader.loadAd(config)
    }

    fun loadAndShow(onReward: () -> Unit) {
        rewardedAdLoader.setAdLoadListener(object : RewardedAdLoadListener {
            override fun onAdLoaded(rewarded: RewardedAd) {
                rewardedAd = rewarded
                showAd(onReward)
            }

            override fun onAdFailedToLoad(error: AdRequestError) {
                Log.e("RewardedAd", "Failed to load: ${error.description}")
            }
        })
        val config = AdRequestConfiguration.Builder(adUnitId).build()
        rewardedAdLoader.loadAd(config)
    }

    fun showAd(onReward: () -> Unit) {
        rewardedAd?.apply {
            setAdEventListener(object : RewardedAdEventListener {
                override fun onAdShown() {}
                override fun onAdFailedToShow(adError: AdError) {
                    cleanup()
                }

                override fun onAdDismissed() {
                    cleanup()
                }

                override fun onRewarded(reward: Reward) {
                    onReward()
                }

                override fun onAdClicked() {}
                override fun onAdImpression(impressionData: ImpressionData?) {}
            })
            show(context as? Activity ?: return)
        } ?: Log.w("RewardedAd", "Ad not ready")
    }

    private fun cleanup() {
        rewardedAd?.setAdEventListener(null)
        rewardedAd = null
    }

    fun destroy() {
        cleanup()
        rewardedAdLoader.setAdLoadListener(null)
    }
}