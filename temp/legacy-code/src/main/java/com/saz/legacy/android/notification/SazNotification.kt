package com.saz.wallet.android.notification

import android.content.Context
import androidx.core.app.NotificationCompat

class SazNotification(
    context: Context,
    val sazChannel: SazNotificationChannel
) : NotificationCompat.Builder(context, sazChannel.channelId)
