package ru.mondeosonycan.adg.services

import android.content.pm.PackageManager
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import ru.mondeosonycan.adg.container
import ru.mondeosonycan.adg.source.NavigationSource

/** Reads navigation guidance from the notifications of Yandex Navigator. */
class MyNotificationListener : NotificationListenerService() {

    private val container get() = applicationContext.container

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        // Any notification is a good moment to make sure the emulator runs
        EndlessService.start(applicationContext)

        val notification = sbn?.notification ?: return
        if (sbn.packageName != NavigationSource.NAVIGATOR_PACKAGE) return
        // The names of the icon resources are looked up in the app they belong to
        val resources = try {
            packageManager.getResourcesForApplication(sbn.packageName)
        } catch (e: PackageManager.NameNotFoundException) {
            return
        }
        container.navigation.onNavigatorNotification(notification, resources)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        if (sbn?.packageName == NavigationSource.NAVIGATOR_PACKAGE) container.navigation.stop()
    }
}
