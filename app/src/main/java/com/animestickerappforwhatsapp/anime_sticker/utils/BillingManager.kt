package com.animestickerappforwhatsapp.anime_sticker.utils

import android.app.Activity
import android.content.Context
import android.util.Log
import com.android.billingclient.api.*
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.PlanType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class BillingManager(private val context: Context) {

    private val subscriptionProductIds = mapOf(
        PlanType.STARTER to "starter_1_month",
        PlanType.PLUS to "plus_3_month",
        PlanType.PRO to "pro_6_month",
        PlanType.ULTIMATE to "ultimate_12_month",
    )
    private val oneTimeProductId = "one_time_payment"

    private val productDetailsCache = mutableMapOf<String, ProductDetails>()

    private val _isPremium = MutableStateFlow(false)
    val isPremium: StateFlow<Boolean> = _isPremium.asStateFlow()

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private val _prices = MutableStateFlow<Map<PlanType, String?>>(emptyMap())
    val prices: StateFlow<Map<PlanType, String?>> = _prices.asStateFlow()

    private val _isLoadingProducts = MutableStateFlow(true)
    val isLoadingProducts: StateFlow<Boolean> = _isLoadingProducts.asStateFlow()

    private val _purchaseError = MutableStateFlow<String?>(null)
    val purchaseError: StateFlow<String?> = _purchaseError.asStateFlow()

    fun clearPurchaseError() {
        _purchaseError.value = null
    }

    private val scope = CoroutineScope(Dispatchers.Main)

    private val purchasesUpdatedListener = PurchasesUpdatedListener { billingResult, purchases ->
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                purchases?.forEach { purchase -> handlePurchase(purchase) }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                Log.d("BillingManager", "User canceled purchase")
            }
            else -> {
                Log.e("BillingManager", "Purchase error: ${billingResult.debugMessage}")
                _purchaseError.value = "Purchase failed: ${billingResult.debugMessage}"
            }
        }
    }

    private val billingClient: BillingClient = BillingClient.newBuilder(context)
        .setListener(purchasesUpdatedListener)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build()
        )
        .enableAutoServiceReconnection()
        .build()

    // -------------------------------------------------------------------
    // 1. Koneksi ke Google Play
    // -------------------------------------------------------------------
    fun startConnection() {
        Log.d("BillingManager", "startConnection() dipanggil")
        if (billingClient.isReady) {
            _isConnected.value = true
            scope.launch {
                queryAllProductDetails()
                queryExistingPurchases()
            }
            return
        }

        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    _isConnected.value = true
                    scope.launch {
                        queryAllProductDetails()
                        queryExistingPurchases()
                    }
                } else {
                    Log.e("BillingManager", "Setup gagal: ${billingResult.debugMessage}")
                    _isLoadingProducts.value = false
                    _purchaseError.value = "Billing setup failed: ${billingResult.debugMessage}"
                }
            }

            override fun onBillingServiceDisconnected() {
                _isConnected.value = false
            }
        })
    }

    fun endConnection() {
        if (billingClient.isReady) {
            billingClient.endConnection()
        }
    }

    // -------------------------------------------------------------------
    // 2. Query Detail Produk (FIXED: Dipisah antara SUBS dan INAPP)
    // -------------------------------------------------------------------
    private suspend fun queryAllProductDetails() {
        _isLoadingProducts.value = true
        productDetailsCache.clear()

        val allReturnedProducts = mutableListOf<ProductDetails>()

        // --- A. Query Produk Subscription (SUBS) ---
        val subsProducts = subscriptionProductIds.values.map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }

        if (subsProducts.isNotEmpty()) {
            val subsParams = QueryProductDetailsParams.newBuilder()
                .setProductList(subsProducts)
                .build()

            val subsResult = withContext(Dispatchers.IO) {
                billingClient.queryProductDetails(subsParams)
            }

            if (subsResult.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                subsResult.productDetailsList?.let { allReturnedProducts.addAll(it) }
            } else {
                Log.e("BillingManager", "Query SUBS gagal: ${subsResult.billingResult.debugMessage}")
            }
        }

        // --- B. Query Produk One-Time / In-App (INAPP) secara terpisah ---
        val inAppProducts = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(oneTimeProductId)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        )

        val inAppParams = QueryProductDetailsParams.newBuilder()
            .setProductList(inAppProducts)
            .build()

        val inAppResult = withContext(Dispatchers.IO) {
            billingClient.queryProductDetails(inAppParams)
        }

        if (inAppResult.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            inAppResult.productDetailsList?.let { allReturnedProducts.addAll(it) }
        } else {
            Log.e("BillingManager", "Query INAPP gagal: ${inAppResult.billingResult.debugMessage}")
        }

        // --- C. Simpan hasil gabungan ke Cache & Refresh UI ---
        allReturnedProducts.forEach { details ->
            productDetailsCache[details.productId] = details
            Log.d("BillingManager", "Produk berhasil di-load: ${details.productId}")
        }

        refreshPricesState()

        val expectedIds = subscriptionProductIds.values + oneTimeProductId
        val missingIds = expectedIds.filterNot { id -> allReturnedProducts.any { it.productId == id } }
        if (missingIds.isNotEmpty()) {
            Log.w("BillingManager", "Produk belum ditemukan/belum sync di Play Console: $missingIds")
        }

        _isLoadingProducts.value = false
    }

    private fun refreshPricesState() {
        _prices.value = PlanType.entries.associateWith { plan -> getFormattedPrice(plan) }
    }

    // -------------------------------------------------------------------
    // 3. Launch Purchase Flow
    // -------------------------------------------------------------------
    fun launchPurchase(activity: Activity, plan: PlanType) {
        val productId = if (plan == PlanType.ONE_TIME) oneTimeProductId else subscriptionProductIds[plan]
        val productDetails = productDetailsCache[productId]

        if (productDetails == null) {
            val msg = if (_isLoadingProducts.value) {
                "Sedang memuat harga dari Google Play..."
            } else {
                "Produk ($productId) tidak ditemukan. Cek koneksi / Play Console."
            }
            Log.e("BillingManager", "ProductDetails null untuk ID: $productId")
            _purchaseError.value = msg

            if (!_isLoadingProducts.value && billingClient.isReady) {
                scope.launch { queryAllProductDetails() }
            }
            return
        }

        val productDetailsParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(productDetails)

        // SUBSCRIPTION butuh Offer Token dari Base Plan, INAPP (One-Time) TIDAK butuh Offer Token
        if (plan != PlanType.ONE_TIME) {
            val subOffer = productDetails.subscriptionOfferDetails?.firstOrNull()
            if (subOffer == null) {
                Log.e("BillingManager", "Base plan/Offer tidak ditemukan untuk SUBS: $productId")
                _purchaseError.value = "Active offer not found for $productId."
                return
            }
            productDetailsParamsBuilder.setOfferToken(subOffer.offerToken)
        }

        val billingFlowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productDetailsParamsBuilder.build()))
            .build()

        val launchResult = billingClient.launchBillingFlow(activity, billingFlowParams)
        if (launchResult.responseCode != BillingClient.BillingResponseCode.OK) {
            Log.e("BillingManager", "launchBillingFlow gagal: ${launchResult.debugMessage}")
            _purchaseError.value = "Gagal membuka menu pembayaran: ${launchResult.debugMessage}"
        }
    }

    // -------------------------------------------------------------------
    // 4. Query Purchase yang sudah dimiliki
    // -------------------------------------------------------------------
    private suspend fun queryExistingPurchases() {
        var foundValidPurchase = false

        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        val subsResult = withContext(Dispatchers.IO) { billingClient.queryPurchasesAsync(subsParams) }
        subsResult.purchasesList.forEach { purchase ->
            if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                foundValidPurchase = true
            }
            handlePurchase(purchase)
        }

        val inAppParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        val inAppResult = withContext(Dispatchers.IO) { billingClient.queryPurchasesAsync(inAppParams) }
        inAppResult.purchasesList.forEach { purchase ->
            if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                foundValidPurchase = true
            }
            handlePurchase(purchase)
        }

        _isPremium.value = foundValidPurchase
        Log.d("BillingManager", "queryExistingPurchases selesai. isPremium = $foundValidPurchase")
    }

    // -------------------------------------------------------------------
    // 5. Handle & Acknowledge Purchase
    // -------------------------------------------------------------------
    private fun handlePurchase(purchase: Purchase) {
        if (purchase.purchaseState != Purchase.PurchaseState.PURCHASED) return

        Log.d("BillingManager", "Purchase ditemukan: products=${purchase.products}, acknowledged=${purchase.isAcknowledged}")

        if (!purchase.isAcknowledged) {
            scope.launch {
                val ackParams = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build()
                val ackResult = withContext(Dispatchers.IO) {
                    billingClient.acknowledgePurchase(ackParams)
                }
                if (ackResult.responseCode != BillingClient.BillingResponseCode.OK) {
                    Log.e("BillingManager", "Gagal acknowledge: ${ackResult.debugMessage}")
                }
            }
        }
    }

    // -------------------------------------------------------------------
    // 6. Get Formatted Price
    // -------------------------------------------------------------------
    fun getFormattedPrice(plan: PlanType): String? {
        val productId = if (plan == PlanType.ONE_TIME) oneTimeProductId else subscriptionProductIds[plan]
        val details = productDetailsCache[productId] ?: return null

        return if (plan == PlanType.ONE_TIME) {
            details.oneTimePurchaseOfferDetails?.formattedPrice
        } else {
            details.subscriptionOfferDetails
                ?.firstOrNull()
                ?.pricingPhases
                ?.pricingPhaseList
                ?.firstOrNull()
                ?.formattedPrice
        }
    }
}