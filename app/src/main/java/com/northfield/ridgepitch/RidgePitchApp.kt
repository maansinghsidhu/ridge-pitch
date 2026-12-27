package com.northfield.ridgepitch

import android.app.Application
import com.google.firebase.FirebaseApp

class RidgePitchApp : Application() {
    override fun onCreate() {
        super.onCreate()
        runCatching { FirebaseApp.initializeApp(this) }
    }
}
