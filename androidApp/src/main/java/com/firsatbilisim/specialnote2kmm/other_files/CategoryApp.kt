package com.firsatbilisim.specialnote2kmm.other_files

import android.app.Application
import com.firsatbilisim.specialnote2kmm.android.admob.InterstitialAdManager
import dagger.hilt.android.HiltAndroidApp
import com.google.android.gms.ads.MobileAds

@HiltAndroidApp
class CategoryApp: Application() {
    override fun onCreate() {
        super.onCreate()
        MobileAds.initialize(this) {}
        InterstitialAdManager.loadInterstitialAd(this) // BURADA YÜKLEME BAŞLIYOR
    }
}