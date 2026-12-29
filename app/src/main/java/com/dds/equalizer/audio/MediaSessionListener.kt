package com.dds.equalizer.audio

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class MediaSessionListener : NotificationListenerService() {
    override fun onListenerConnected() { super.onListenerConnected(); EqEngine.attach(0) }
    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (EqEngine.enabled) EqEngine.attach(0)
    }
}
