package com.ghostpixel.torchlightlauncher.notifications

import android.app.ActivityOptions
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle

internal fun sendNotificationPendingIntent(
    context: Context,
    pendingIntent: PendingIntent,
): Boolean {
    return sendPendingIntent(
        context = context,
        pendingIntent = pendingIntent,
        fillInIntent = Intent().addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        options = pendingIntentLaunchOptions(),
    )
}

internal fun sendNotificationActionPendingIntent(
    context: Context,
    pendingIntent: PendingIntent,
    fillInIntent: Intent? = null,
): Boolean {
    return sendPendingIntent(
        context = context,
        pendingIntent = pendingIntent,
        fillInIntent = fillInIntent,
        options = pendingIntentLaunchOptions(),
    )
}

private fun sendPendingIntent(
    context: Context,
    pendingIntent: PendingIntent,
    fillInIntent: Intent?,
    options: Bundle?,
): Boolean {
    return runCatching {
        if (fillInIntent != null || options != null) {
            pendingIntent.send(context, 0, fillInIntent, null, null, null, options)
        } else {
            pendingIntent.send()
        }
        true
    }.recoverCatching {
        pendingIntent.send()
        true
    }.getOrDefault(false)
}

private fun pendingIntentLaunchOptions(): Bundle? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null

    return ActivityOptions.makeBasic().apply {
        // Android 14+ requires sender opt-in when a visible app relays a PendingIntent that opens UI.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            setPendingIntentBackgroundActivityStartMode(
                ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED,
            )
        } else {
            @Suppress("DEPRECATION")
            setPendingIntentBackgroundActivityLaunchAllowed(true)
        }
    }.toBundle()
}
