package com.lingualink.app.presentation.adv

import android.util.Log
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.yandex.mobile.ads.banner.BannerAdSize
import com.yandex.mobile.ads.banner.BannerAdView
import com.yandex.mobile.ads.common.AdRequest
import kotlinx.coroutines.delay


@Composable
fun YandexFixedSizeBannerReload(
    adUnitId: String,
    modifier: Modifier = Modifier,
    refreshIntervalMillis: Long = 30_000
) {
    Log.d("YandexFixedSizeBannerReload", "YandexFixedSizeBannerReload запущен")

    // Сохраняем экземпляр BannerAdView
    var bannerView by remember { mutableStateOf<BannerAdView?>(null) }

    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { context ->
            BannerAdView(context).apply {
                setAdUnitId(adUnitId)
                setAdSize(
                    BannerAdSize.fixedSize(
                        context,
                        width = context.resources.displayMetrics.widthPixels,
                        height = 50
                    )
                )
                loadAd(AdRequest.Builder().build())
                bannerView = this // Сохраняем экземпляр
            }
        }
    )

    LaunchedEffect(adUnitId, bannerView) {
        bannerView?.let { view ->
            while (true) {
                delay(refreshIntervalMillis)
                Log.d("YandexFixedSizeBannerReload", "Обновление рекламы")
                view.loadAd(AdRequest.Builder().build())
            }
        }
    }
}