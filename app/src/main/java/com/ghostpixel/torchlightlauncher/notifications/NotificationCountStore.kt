package com.ghostpixel.torchlightlauncher.notifications

import android.app.PendingIntent
import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.ConcurrentHashMap

data class NotificationActionPreview(
    val index: Int,
    val title: String,
    val hasRemoteInput: Boolean,
    val replyHint: String?,
)

data class NotificationPreview(
    val key: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val postedAt: Long,
    val channelId: String?,
    val isConversation: Boolean,
    val isPriority: Boolean,
    val isSilent: Boolean,
    val isMissed: Boolean,
    val actions: List<NotificationActionPreview>,
)

object NotificationCountStore {
    private val _counts = MutableStateFlow<Map<String, Int>>(emptyMap())
    val counts: StateFlow<Map<String, Int>> = _counts.asStateFlow()

    private val _previews = MutableStateFlow<List<NotificationPreview>>(emptyList())
    val previews: StateFlow<List<NotificationPreview>> = _previews.asStateFlow()

    private val actionIntents = ConcurrentHashMap<String, PendingIntent>()

    @Volatile
    private var clearAllAction: (() -> Boolean)? = null
    @Volatile
    private var clearOneAction: ((String) -> Boolean)? = null
    @Volatile
    private var snoozeOneAction: ((String, Long) -> Boolean)? = null
    @Volatile
    private var performActionHandler: ((String, Int, String?) -> Boolean)? = null
    @Volatile
    private var openNotificationHandler: ((String) -> Boolean)? = null

    fun update(
        counts: Map<String, Int>,
        previews: List<NotificationPreview>,
        intents: Map<String, PendingIntent?>,
    ) {
        _counts.value = counts
        _previews.value = previews

        actionIntents.clear()
        intents.forEach { (key, pendingIntent) ->
            if (pendingIntent != null) {
                actionIntents[key] = pendingIntent
            }
        }
    }

    fun clear() {
        _counts.value = emptyMap()
        _previews.value = emptyList()
        actionIntents.clear()
        clearAllAction = null
        clearOneAction = null
        snoozeOneAction = null
        performActionHandler = null
        openNotificationHandler = null
    }

    fun openNotification(context: Context, key: String): Boolean {
        actionIntents[key]?.let { pendingIntent ->
            if (sendNotificationPendingIntent(context, pendingIntent)) {
                return true
            }
        }

        return openNotificationHandler?.invoke(key) == true
    }

    fun registerControls(
        clearAll: () -> Boolean,
        clearOne: (String) -> Boolean,
        snoozeOne: (String, Long) -> Boolean,
        performAction: (String, Int, String?) -> Boolean,
        openNotification: (String) -> Boolean,
    ) {
        clearAllAction = clearAll
        clearOneAction = clearOne
        snoozeOneAction = snoozeOne
        performActionHandler = performAction
        openNotificationHandler = openNotification
    }

    fun unregisterControls() {
        clearAllAction = null
        clearOneAction = null
        snoozeOneAction = null
        performActionHandler = null
        openNotificationHandler = null
    }

    fun clearAllNotifications(): Boolean = clearAllAction?.invoke() ?: false

    fun clearNotification(key: String): Boolean = clearOneAction?.invoke(key) ?: false

    fun snoozeNotification(key: String, durationMillis: Long): Boolean {
        return snoozeOneAction?.invoke(key, durationMillis) ?: false
    }

    fun performNotificationAction(notificationKey: String, actionIndex: Int, replyText: String? = null): Boolean {
        return performActionHandler?.invoke(notificationKey, actionIndex, replyText) ?: false
    }
}
