package com.kalo

import android.app.Application
import com.google.android.gms.ads.MobileAds

class KaloApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize Google Mobile Ads SDK
        MobileAds.initialize(this) {}
    }
}
