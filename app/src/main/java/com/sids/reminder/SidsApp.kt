package com.sids.reminder

import android.app.Application
import com.sids.reminder.data.SettingsStore
import com.sids.reminder.notify.NotificationHelper

class SidsApp : Application() {
    override fun onCreate() {
        super.onCreate()
        SettingsStore.get(this)
        NotificationHelper.ensureChannel(this)
    }
}
