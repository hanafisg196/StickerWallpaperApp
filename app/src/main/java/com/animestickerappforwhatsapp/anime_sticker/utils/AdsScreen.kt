@file:Suppress("unused")

package com.animestickerappforwhatsapp.anime_sticker.utils

import android.app.Activity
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize
import com.google.android.libraries.ads.mobile.sdk.banner.AdView
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd

fun android.content.Context.findActivity(): Activity {
    var ctx = this
    while (ctx is android.content.ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    throw IllegalStateException("Context bukan Activity")
}

enum class BannerSize {
    STANDARD,
    LARGE,
    MEDIUM_RECTANGLE,
    ADAPTIVE_NORMAL,
    ADAPTIVE_LARGE,
}

private fun BannerSize.toAdSize(activity: Activity, widthDp: Int): AdSize {
    return when (this) {
        BannerSize.STANDARD -> AdSize.BANNER
        BannerSize.LARGE -> AdSize.LARGE_BANNER
        BannerSize.MEDIUM_RECTANGLE -> AdSize.MEDIUM_RECTANGLE
        BannerSize.ADAPTIVE_NORMAL ->
            AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(activity, widthDp)
        BannerSize.ADAPTIVE_LARGE ->
            AdSize.getLargeAnchoredAdaptiveBannerAdSize(activity, widthDp)
    }
}

private fun attachToContainer(adView: AdView, container: FrameLayout) {
    (adView.parent as? android.view.ViewGroup)?.removeView(adView)
    container.removeAllViews()
    container.addView(adView)
}

private enum class AdLoadStatus { LOADING, LOADED, FAILED }

@Composable
fun AdMobBanner(
    modifier: Modifier = Modifier,
    size: BannerSize = BannerSize.STANDARD,
    adaptiveWidthDp: Int = 360,
    cacheKey: String? = null,
) {
    val context = LocalContext.current
    val activity = context.findActivity()

    var adView by remember { mutableStateOf<AdView?>(null) }
    var status by remember(cacheKey) { mutableStateOf(AdLoadStatus.LOADING) }

    val targetHeightDp = if (status == AdLoadStatus.LOADED) size.toEstimatedHeightDp() else 0
    val animatedHeight by animateDpAsState(
        targetValue = targetHeightDp.dp,
        animationSpec = tween(200)
    )

    AndroidView(
        modifier = modifier
            .fillMaxWidth()
            .height(animatedHeight),
        factory = { ctx ->
            FrameLayout(ctx).also { container ->
                val cached = cacheKey?.let { BannerAdCache.get(it) }
                if (cached != null) {
                    attachToContainer(cached, container)
                    adView = cached
                    status = AdLoadStatus.LOADED
                } else {
                    val adSize = size.toAdSize(activity, adaptiveWidthDp)
                    AdManager.loadBannerAd(
                        activity = activity,
                        adViewContainer = container,
                        widthDp = adaptiveWidthDp,
                        adSize = adSize,
                        onLoaded = { loadedAdView ->
                            adView = loadedAdView
                            status = AdLoadStatus.LOADED
                            cacheKey?.let { BannerAdCache.put(it, loadedAdView) }
                        },
                        onFailed = {
                            status = AdLoadStatus.FAILED
                        }
                    )
                }
            }
        }
    )
    DisposableEffect(Unit) {
        onDispose {
            if (cacheKey == null) {
                AdManager.destroyBannerAd(adView)
            }
        }
    }
}

private fun BannerSize.toEstimatedHeightDp(): Int = when (this) {
    BannerSize.STANDARD -> 50
    BannerSize.LARGE -> 100
    BannerSize.MEDIUM_RECTANGLE -> 250
    BannerSize.ADAPTIVE_NORMAL -> 90
    BannerSize.ADAPTIVE_LARGE -> 100
}

@Composable
fun AdMobNativeCard(modifier: Modifier = Modifier) {
    var nativeAd by remember { mutableStateOf<NativeAd?>(null) }
    DisposableEffect(Unit) {
        AdManager.loadNativeAd(
            onLoaded = { ad -> nativeAd = ad },
            onFailed = { }
        )
        onDispose {
            AdManager.destroyNativeAd(nativeAd)
        }
    }

    val ad = nativeAd
    if (ad != null) {
        AndroidView(
            modifier = modifier,
            factory = { ctx -> FrameLayout(ctx) }
        )
    }
}

@Composable
fun AdMobCardBanner(
    modifier: Modifier = Modifier,
    heightDp: Int = 250,
    cacheKey: String,
) {
    val context = LocalContext.current
    val activity = context.findActivity()
    var status by remember(cacheKey) { mutableStateOf(AdLoadStatus.LOADING) }
    val isDisposed = remember(cacheKey) { booleanArrayOf(false) } // simple mutable flag

    val targetHeight = if (status == AdLoadStatus.LOADED) heightDp.dp else 0.dp
    val animatedHeight by animateDpAsState(targetValue = targetHeight, animationSpec = tween(200))

    BoxWithConstraints(modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))) {
        val widthDp = maxWidth.value.toInt()
        AndroidView(
            modifier = Modifier.fillMaxWidth().height(animatedHeight),
            factory = { ctx ->
                val container = FrameLayout(ctx)
                val cached = BannerAdCache.get(cacheKey)
                if (cached != null) {
                    attachToContainer(cached, container)
                    status = AdLoadStatus.LOADED
                } else {
                    AdManager.loadBannerAd(
                        activity = activity,
                        adViewContainer = container,
                        widthDp = widthDp,
                        adSize = AdSize.MEDIUM_RECTANGLE,
                        onLoaded = {
                            BannerAdCache.put(cacheKey, it)
                            status = AdLoadStatus.LOADED
                        },
                        onFailed = { status = AdLoadStatus.FAILED },
                        isCancelled = { isDisposed[0] }
                    )
                }
                container
            }
        )
    }

    DisposableEffect(cacheKey) {
        onDispose { isDisposed[0] = true }
    }
}