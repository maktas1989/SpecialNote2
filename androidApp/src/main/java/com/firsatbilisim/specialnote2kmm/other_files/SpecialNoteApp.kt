package com.firsatbilisim.specialnote2kmm.other_files

import android.app.Application
import com.firsatbilisim.specialnote2kmm.android.admob.InterstitialAdManager
import com.google.android.gms.ads.MobileAds
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class SpecialNoteApp: Application() {
    override fun onCreate() {
        super.onCreate()
        MobileAds.initialize(this) {}
        InterstitialAdManager.loadInterstitialAd(this)
    }
}