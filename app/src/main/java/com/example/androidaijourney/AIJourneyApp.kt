package com.example.androidaijourney

import android.app.Application
import com.google.firebase.Firebase
import com.google.firebase.initialize

class AIJourneyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Firebase.initialize(this)
        installAppCheck()
    }
}
