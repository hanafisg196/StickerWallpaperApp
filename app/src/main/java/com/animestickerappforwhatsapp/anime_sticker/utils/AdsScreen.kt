@file:Suppress("unused")

package com.animestickerappforwhatsapp.anime_sticker.utils

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.libraries.ads.mobile.sdk.banner.AdView
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd

fun Context.findActivity(): Activity {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    throw IllegalStateException("Context is not an Activity instance.")
}

enum class BannerSize {
    STANDARD,
    LARGE,
    MEDIUM_RECTANGLE,
    ADAPTIVE_NORMAL,
    ADAPTIVE_LARGE,
}

private enum class AdLoadStatus { LOADING, LOADED, FAILED }

private fun BannerSize.toEstimatedHeightDp(): Int = when (this) {
    BannerSize.STANDARD -> 50
    BannerSize.LARGE -> 100
    BannerSize.MEDIUM_RECTANGLE -> 250
    BannerSize.ADAPTIVE_NORMAL -> 90
    BannerSize.ADAPTIVE_LARGE -> 100
}

private fun attachToContainer(adView: AdView, container: FrameLayout) {
    (adView.parent as? ViewGroup)?.removeView(adView)
    container.removeAllViews()
    container.addView(adView)
}

@Composable
fun AdMobNativeCard(
    modifier: Modifier = Modifier
) {
    var nativeAd by remember { mutableStateOf<NativeAd?>(null) }

    DisposableEffect(Unit) {
        AdManager.loadNativeAd(
            onLoaded = { ad -> nativeAd = ad },
            onFailed = { }
        )
        onDispose {
            nativeAd?.let { AdManager.destroyNativeAd(it) }
        }
    }

    nativeAd?.let { ad ->
        AndroidView(
            modifier = modifier,
            factory = { ctx ->
                FrameLayout(ctx).apply {
                    // Populate NativeAdView components here
                }
            }
        )
    }
}

@Composable
fun AdMobCardBanner(
    modifier: Modifier = Modifier,
    adSize: BannerSize = BannerSize.MEDIUM_RECTANGLE,
    cacheKey: String,
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }

    var status by remember(cacheKey) { mutableStateOf(AdLoadStatus.LOADING) }
    var heightDp by remember(cacheKey) { mutableIntStateOf(adSize.toEstimatedHeightDp()) }

    val targetHeight = if (status == AdLoadStatus.LOADED) heightDp.dp else 0.dp
    val animatedHeight by animateDpAsState(
        targetValue = targetHeight,
        animationSpec = tween(durationMillis = 200),
        label = "AdBannerHeightAnimation"
    )

    DisposableEffect(cacheKey) {
        var isCancelled = false
        onDispose { isCancelled = true }
    }

    if(!CheckSubs.checkSubscribe()){
        BoxWithConstraints(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
        ) {
            val widthDp = maxWidth.value.toInt().coerceAtLeast(1)

            if (status != AdLoadStatus.FAILED) {
                AndroidView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (status == AdLoadStatus.LOADING) adSize.toEstimatedHeightDp().dp else animatedHeight),
                    factory = { ctx ->
                        FrameLayout(ctx).also { container ->
                            val cached = BannerAdCache.get(cacheKey)
                            if (cached != null) {
                                attachToContainer(cached, container)
                                heightDp = adSize.toEstimatedHeightDp()
                                status = AdLoadStatus.LOADED
                            } else {
                                AdManager.loadBannerAd(
                                    activity = activity,
                                    adViewContainer = container,
                                    widthDp = widthDp,
                                    adSize = adSize,
                                    onLoaded = { adView ->
                                        BannerAdCache.put(cacheKey, adView)
                                        heightDp = adSize.toEstimatedHeightDp()
                                        status = AdLoadStatus.LOADED
                                    },
                                    onFailed = {
                                        status = AdLoadStatus.FAILED
                                    },
                                    isCancelled = { false }
                                )
                            }
                        }
                    }
                )
            }
        }
    }

}