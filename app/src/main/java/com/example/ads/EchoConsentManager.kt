package com.example.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Wraps the Google User Messaging Platform (UMP) SDK for EEA / UK / US privacy consent compliance.
 * Always gates AdMob initialization behind [canRequestAds] and exposes [isPrivacyOptionsRequired]
 * so Settings displays a "Privacy Options" entry point whenever mandated by user region.
 */
class EchoConsentManager(context: Context) {

    private val consentInformation: ConsentInformation? = runCatching {
        UserMessagingPlatform.getConsentInformation(context.applicationContext)
    }.onFailure { err ->
        Log.w(TAG, "UMP ConsentInformation unavailable: ${err.message}")
    }.getOrNull()

    private val _isPrivacyOptionsRequired = MutableStateFlow(computePrivacyOptionsRequired())
    val isPrivacyOptionsRequired: StateFlow<Boolean> = _isPrivacyOptionsRequired.asStateFlow()

    val canRequestAds: Boolean
        get() = consentInformation?.canRequestAds() ?: false

    private fun computePrivacyOptionsRequired(): Boolean {
        return consentInformation?.privacyOptionsRequirementStatus ==
            ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED
    }

    private fun refreshPrivacyOptionsFlag() {
        _isPrivacyOptionsRequired.value = computePrivacyOptionsRequired()
    }

    /**
     * Requests updated consent info from Google UMP and presents the consent form if required.
     * Invokes [onConsentGatheringComplete] on completion with whether ads may now be requested.
     */
    fun gatherConsent(
        activity: Activity,
        onConsentGatheringComplete: (canRequestAds: Boolean) -> Unit
    ) {
        val info = consentInformation
        if (info == null) {
            onConsentGatheringComplete(false)
            return
        }

        // General Audience (13+): not tagged for under age of consent
        val params = ConsentRequestParameters.Builder()
            .setTagForUnderAgeOfConsent(false)
            .build()

        runCatching {
            info.requestConsentInfoUpdate(
                activity,
                params,
                {
                    UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                        if (formError != null) {
                            Log.w(TAG, "UMP form error (${formError.errorCode}): ${formError.message}")
                        }
                        refreshPrivacyOptionsFlag()
                        onConsentGatheringComplete(info.canRequestAds())
                    }
                },
                { requestError ->
                    Log.w(TAG, "UMP consent update failed (${requestError.errorCode}): ${requestError.message}")
                    refreshPrivacyOptionsFlag()
                    onConsentGatheringComplete(info.canRequestAds())
                }
            )
        }.onFailure { err ->
            Log.w(TAG, "UMP gatherConsent threw exception: ${err.message}")
            refreshPrivacyOptionsFlag()
            onConsentGatheringComplete(info.canRequestAds())
        }
    }

    /**
     * Opens the Google UMP privacy options form in response to explicit user interaction in Settings.
     */
    fun showPrivacyOptionsForm(
        activity: Activity,
        onComplete: (canRequestAds: Boolean) -> Unit
    ) {
        runCatching {
            UserMessagingPlatform.showPrivacyOptionsForm(activity) { formError ->
                if (formError != null) {
                    Log.w(TAG, "UMP privacy options error (${formError.errorCode}): ${formError.message}")
                }
                refreshPrivacyOptionsFlag()
                onComplete(canRequestAds)
            }
        }.onFailure { err ->
            Log.w(TAG, "UMP showPrivacyOptionsForm threw exception: ${err.message}")
            refreshPrivacyOptionsFlag()
            onComplete(canRequestAds)
        }
    }

    companion object {
        private const val TAG = "EchoConsentManager"
    }
}
