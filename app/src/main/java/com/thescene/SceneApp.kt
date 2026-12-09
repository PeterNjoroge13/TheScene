package com.thescene

import android.app.Application
import com.google.android.gms.ads.MobileAds
import com.thescene.model.SceneModel

/** App entry point: sets up the Model and the ads SDK once, before any Activity starts. */
class SceneApp : Application() {
    override fun onCreate() {
        super.onCreate()
        SceneModel.init(this)
        Thread { MobileAds.initialize(this) }.start()
    }
}
