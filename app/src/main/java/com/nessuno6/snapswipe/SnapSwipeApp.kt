package com.nessuno6.snapswipe

import android.app.Application
import com.nessuno6.snapswipe.update.UpdateCheckWorker

class SnapSwipeApp : Application() {
    override fun onCreate() {
        super.onCreate()
        UpdateCheckWorker.scheduleDailyCheck(this)
    }
}
