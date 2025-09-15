package com.firsatbilisim.specialnote2kmm.android.admob

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

object InterstitialAdManager {

    private const val TAG = "InterstitialAdManager"
    private var mInterstitialAd: InterstitialAd? = null

    fun loadInterstitialAd(context: Context) {
        val adRequest = AdRequest.Builder().build()
        InterstitialAd.load(context,
            "ca-app-pub-3952893430741480/7310326370",
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    Log.d(TAG, "Interstitial Ad failed to load: ${adError.message}")
                    mInterstitialAd = null
                }
                override fun onAdLoaded(interstitialAd: InterstitialAd) {
                    Log.d(TAG, "Interstitial Ad was loaded successfully.")
                    mInterstitialAd = interstitialAd
                }
            }
        )
    }

    fun showInterstitialAd(activity: Activity, onAdDismissed: () -> Unit) {
        if (mInterstitialAd != null) {
            mInterstitialAd?.fullScreenContentCallback = object: FullScreenContentCallback() {
                override fun onAdClicked() {
                    Log.d(TAG, "Interstitial Ad was clicked.")
                }
                override fun onAdDismissedFullScreenContent() {
                    Log.d(TAG, "Interstitial Ad was dismissed.")
                    mInterstitialAd = null
                    loadInterstitialAd(activity)
                    onAdDismissed()
                }
                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    Log.e(TAG, "Interstitial Ad failed to show content: ${adError.message}")
                    mInterstitialAd = null
                    loadInterstitialAd(activity)
                    onAdDismissed()
                }
                override fun onAdImpression() {
                    Log.d(TAG, "Interstitial Ad recorded an impression.")
                }
                override fun onAdShowedFullScreenContent() {
                    Log.d(TAG, "Interstitial Ad showed full-screen content.")
                }
            }
            mInterstitialAd?.show(activity)
        } else {
            Log.d(TAG, "The interstitial ad wasn't ready yet or an error occurred.")
            onAdDismissed()
        }
    }
}