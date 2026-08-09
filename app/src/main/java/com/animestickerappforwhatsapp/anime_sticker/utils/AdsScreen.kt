package com.animestickerappforwhatsapp.anime_sticker.utils

import android.R.attr.maxWidth
import android.annotation.SuppressLint
import android.app.Activity
import android.widget.FrameLayout
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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


/**
 * Helper untuk mendapatkan Activity dari Context Compose saat ini.
 * MobileAds Next-Gen SDK butuh Activity, bukan Context biasa, untuk show interstitial/rewarded.
 */
fun android.content.Context.findActivity(): Activity {
    var ctx = this
    while (ctx is android.content.ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    throw IllegalStateException("Context bukan Activity")
}


/**
 * Daftar ukuran banner standar yang paling umum dipakai.
 * Pilih salah satu lewat parameter `size` di AdMobBanner().
 */
enum class BannerSize {
    /** 320x50dp — fixed, paling kecil & paling umum dipakai (default). */
    STANDARD,

    /** 320x100dp — fixed, dua kali lebih tinggi dari STANDARD. */
    LARGE,

    /** 300x250dp — fixed, kotak besar, biasanya dipakai di tengah konten/feed. */
    MEDIUM_RECTANGLE,

    /** Adaptive, ikut lebar layar, tinggi sedang (~50-90dp tergantung device). */
    ADAPTIVE_NORMAL,

    /** Adaptive, ikut lebar layar, tinggi lebih besar (~90-100dp+). */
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

@Composable
fun AdMobBanner(
    modifier: Modifier = Modifier,
    size: BannerSize = BannerSize.STANDARD,
    adaptiveWidthDp: Int = 360,
) {
    val context = LocalContext.current
    val activity = context.findActivity()

    var adView by remember { mutableStateOf<AdView?>(null) }

    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { ctx ->
            FrameLayout(ctx).also { container ->
                val adSize = size.toAdSize(activity, adaptiveWidthDp)
                AdManager.loadBannerAd(
                    activity = activity,
                    adViewContainer = container,
                    widthDp = adaptiveWidthDp,
                    adSize = adSize,
                    onLoaded = { loadedAdView -> adView = loadedAdView }
                )
            }
        }
    )

    // Pastikan banner di-destroy saat composable ini keluar dari komposisi.
    DisposableEffect(Unit) {
        onDispose {
            AdManager.destroyBannerAd(adView)
        }
    }
}

// ==================== NATIVE (Compose) ====================

@Composable
fun AdMobNativeCard(modifier: Modifier = Modifier) {
    var nativeAd by remember { mutableStateOf<NativeAd?>(null) }

    // Muat native ad sekali saat composable pertama kali masuk komposisi.
    DisposableEffect(Unit) {
        AdManager.loadNativeAd(
            onLoaded = { ad -> nativeAd = ad },
            onFailed = { /* tampilkan fallback UI jika perlu */ }
        )
        onDispose {
            // Setiap instance men-destroy native ad miliknya sendiri.
            AdManager.destroyNativeAd(nativeAd)
        }
    }

    val ad = nativeAd
    if (ad != null) {
        // Native ad Next-Gen SDK tetap butuh View adapter (NativeAdView) untuk binding
        // headline/media/CTA sesuai aturan AdMob. Bungkus dengan AndroidView + NativeAdView
        // custom XML/inflater di sini, atau gunakan util NativeAdViewBinder terpisah.
        AndroidView(
            modifier = modifier,
            factory = { ctx ->
                // TODO: inflate layout NativeAdView kustom Anda di sini dan bind `ad`
                FrameLayout(ctx)
            }
        )
    }
}

@Composable
fun AdMobCardBanner(
    modifier: Modifier = Modifier,
    heightDp: Int = 330,
) {
    val context = LocalContext.current
    val activity = context.findActivity()

    var adView by remember { mutableStateOf<AdView?>(null) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
    ) {
        val widthDp = maxWidth.value.toInt()
        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .height(heightDp.dp),
            factory = { ctx ->
                FrameLayout(ctx).also { container ->
                    val customAdSize = AdSize(widthDp, heightDp)

                    AdManager.loadBannerAd(
                        activity = activity,
                        adViewContainer = container,
                        widthDp = widthDp,
                        adSize = customAdSize,
                        onLoaded = { loadedAdView -> adView = loadedAdView }
                    )
                }
            }
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            AdManager.destroyBannerAd(adView)
        }
    }
}


@Composable
fun ExampleScreen() {
    val context = LocalContext.current
    val activity = context.findActivity()

    Column {
        // Contoh pakai ukuran standar kecil (320x50, default)
        AdMobBanner(modifier = Modifier.fillMaxWidth())

        // Contoh pakai ukuran lain, tinggal ganti parameter size:
        // AdMobBanner(modifier = Modifier.fillMaxWidth(), size = BannerSize.LARGE)
        // AdMobBanner(modifier = Modifier.fillMaxWidth(), size = BannerSize.MEDIUM_RECTANGLE)
        // AdMobBanner(modifier = Modifier.fillMaxWidth(), size = BannerSize.ADAPTIVE_NORMAL)

        androidx.compose.material3.Button(onClick = {
            // Setiap klik tombol didaftarkan; interstitial otomatis tampil di klik ke-3, ke-6, dst.
            AdManager.registerClickAndMaybeShowInterstitial(activity)
        }) {
            androidx.compose.material3.Text("Aksi")
        }

        androidx.compose.material3.Button(onClick = {
            AdManager.showRewarded(
                activity = activity,
                onUserEarnedReward = { amount, type ->
                    // Tambahkan reward ke user.
                }
            )
        }) {
            androidx.compose.material3.Text("Tonton video untuk reward")
        }

        AdMobNativeCard(modifier = Modifier.fillMaxWidth())
    }
}