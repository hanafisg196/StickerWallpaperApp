package com.animestickerappforwhatsapp.anime_sticker.utils

import android.app.Activity
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform

class ConsentManager(private val activity: Activity) {

    private val consentInformation: ConsentInformation =
        UserMessagingPlatform.getConsentInformation(activity)

    fun gatherConsent(
        onConsentGathered: (canRequestAds: Boolean) -> Unit
    ) {

        val params = ConsentRequestParameters.Builder()
            .build()

        consentInformation.requestConsentInfoUpdate(
            activity,
            params,
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                    if (formError != null) {
                        println("Consent form error: ${formError.message}")
                    }
                    onConsentGathered(consentInformation.canRequestAds())
                }
            },
            { requestConsentError ->
                println("Consent info update error: ${requestConsentError.message}")
                onConsentGathered(consentInformation.canRequestAds())
            }
        )
    }

    fun canRequestAds(): Boolean = consentInformation.canRequestAds()
}