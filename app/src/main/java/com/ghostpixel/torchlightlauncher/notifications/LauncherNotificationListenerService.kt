package com.ghostpixel.torchlightlauncher.notifications

import android.app.Notification
import android.app.NotificationManager
import android.app.RemoteInput
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.LruCache

class LauncherNotificationListenerService : NotificationListenerService() {
    // Capped LruCache prevents unbounded memory growth on devices with many apps.
    private val appNameCache = LruCache<String, String>(120)

    override fun onListenerConnected() {
        super.onListenerConnected()
        NotificationCountStore.registerControls(
            clearAll = { clearAllFromListener() },
            clearOne = { key -> clearSingleFromListener(key) },
            snoozeOne = { key, duration -> snoozeFromListener(key, duration) },
            performAction = { key, actionIndex, reply -> performActionFromListener(key, actionIndex, reply) },
            openNotification = { key -> openFromListener(key) },
        )
        publishCounts()
    }

    override fun onListenerDisconnected() {
        NotificationCountStore.unregisterControls()
        NotificationCountStore.clear()
        super.onListenerDisconnected()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        publishCounts()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        publishCounts()
    }

    private fun publishCounts() {
        val notifications = runCatching { activeNotifications }
            .getOrNull()
            .orEmpty()
            .asSequence()
            .filterNot { sbn -> (sbn.notification.flags and Notification.FLAG_ONGOING_EVENT) != 0 }
            .toList()

        val counts = notifications
            .asSequence()
            .map { it.packageName }
            .groupingBy { it }
            .eachCount()

        val previews = notifications
            .mapNotNull { sbn -> previewFrom(sbn) }
            .sortedByDescending { it.postedAt }

        val intents = notifications.associate { sbn ->
            sbn.key to (sbn.notification.contentIntent ?: sbn.notification.fullScreenIntent)
        }

        NotificationCountStore.update(
            counts = counts,
            previews = previews,
            intents = intents,
        )
    }

    private fun previewFrom(sbn: StatusBarNotification): NotificationPreview? {
        val notification = sbn.notification
        val extras = notification.extras

        val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val primaryText = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
        val bigText = extras?.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim().orEmpty()
        val text = (if (bigText.isNotBlank()) bigText else primaryText).ifBlank {
            extras?.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString()?.trim().orEmpty()
        }

        if (title.isBlank() && text.isBlank()) return null

        val ranking = Ranking()
        val hasRanking = runCatching { currentRanking.getRanking(sbn.key, ranking) }.getOrDefault(false)
        val importance = if (hasRanking) ranking.importance else NotificationManager.IMPORTANCE_DEFAULT

        val isConversation = (hasRanking && ranking.isConversationCompat()) ||
            notification.category == Notification.CATEGORY_MESSAGE

        val isPriority = importance >= NotificationManager.IMPORTANCE_HIGH ||
            notification.priority >= Notification.PRIORITY_HIGH

        val isSilent = importance <= NotificationManager.IMPORTANCE_LOW
        val isMissed = notification.category == Notification.CATEGORY_MISSED_CALL

        val actions = notification.actions
            .orEmpty()
            .mapIndexed { index, action ->
                val remoteInput = action.remoteInputs?.firstOrNull { it.allowFreeFormInput }
                NotificationActionPreview(
                    index = index,
                    title = action.title?.toString()?.ifBlank { "Action ${index + 1}" } ?: "Action ${index + 1}",
                    hasRemoteInput = remoteInput != null,
                    replyHint = remoteInput?.label?.toString(),
                )
            }

        val channelId = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            notification.channelId
        } else {
            null
        }

        return NotificationPreview(
            key = sbn.key,
            packageName = sbn.packageName,
            appName = appNameForPackage(sbn.packageName),
            title = title,
            text = text,
            postedAt = sbn.postTime,
            channelId = channelId,
            isConversation = isConversation,
            isPriority = isPriority,
            isSilent = isSilent,
            isMissed = isMissed,
            actions = actions,
        )
    }

    private fun appNameForPackage(packageName: String): String {
        val cached = appNameCache.get(packageName)
        if (cached != null) return cached

        val label = runCatching {
            val appInfo = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(appInfo).toString()
        }.getOrDefault(packageName)

        appNameCache.put(packageName, label)
        return label
    }

    // Some devices report a new enough SDK but still ship a Ranking class without isConversation().
    private fun Ranking.isConversationCompat(): Boolean {
        return runCatching {
            val method = javaClass.getMethod("isConversation")
            method.invoke(this) as? Boolean ?: false
        }.getOrDefault(false)
    }

    private fun clearAllFromListener(): Boolean {
        return runCatching {
            cancelAllNotifications()
            true
        }.getOrDefault(false)
    }

    private fun clearSingleFromListener(key: String): Boolean {
        return runCatching {
            cancelNotification(key)
            true
        }.getOrDefault(false)
    }

    private fun snoozeFromListener(key: String, duration: Long): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        return runCatching {
            snoozeNotification(key, duration)
            true
        }.getOrDefault(false)
    }

    private fun performActionFromListener(key: String, actionIndex: Int, replyText: String?): Boolean {
        val notification = runCatching { activeNotifications }.getOrNull().orEmpty().firstOrNull { it.key == key }?.notification ?: return false
        val action = notification.actions?.getOrNull(actionIndex) ?: return false
        val actionIntent = action.actionIntent ?: return false

        if (replyText.isNullOrBlank()) {
            return sendNotificationActionPendingIntent(this, actionIntent)
        }

        val remoteInputs = action.remoteInputs?.filter { it.allowFreeFormInput }.orEmpty()
        if (remoteInputs.isEmpty()) return false

        val fillInIntent = Intent()
        val bundle = Bundle()
        remoteInputs.forEach { input ->
            bundle.putCharSequence(input.resultKey, replyText)
        }
        RemoteInput.addResultsToIntent(remoteInputs.toTypedArray(), fillInIntent, bundle)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            RemoteInput.setResultsSource(fillInIntent, RemoteInput.SOURCE_FREE_FORM_INPUT)
        }

        return sendNotificationActionPendingIntent(this, actionIntent, fillInIntent)
    }

    private fun openFromListener(key: String): Boolean {
        val notification = runCatching { activeNotifications }.getOrNull().orEmpty().firstOrNull { it.key == key }?.notification ?: return false
        val intents = listOfNotNull(notification.contentIntent, notification.fullScreenIntent).distinct()
        if (intents.isEmpty()) return false

        return intents.any { pendingIntent -> sendNotificationPendingIntent(this, pendingIntent) }
    }
}
