package com.nbook.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.TelephonyManager

class CallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != TelephonyManager.ACTION_PHONE_STATE_CHANGED) return
        if (intent.getStringExtra(TelephonyManager.EXTRA_STATE) !=
            TelephonyManager.EXTRA_STATE_RINGING) return
        @Suppress("DEPRECATION")
        val number = intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER) ?: return

        val calls = readLog(context).filter { key(it.number) == key(number) }
        val last = calls.firstOrNull()?.let { "آخر مكالمة: ${it.time()}" }
            ?: "لا توجد مكالمات سابقة"

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel("calls", "المكالمات", NotificationManager.IMPORTANCE_HIGH))
        manager.notify(1, Notification.Builder(context, "calls")
            .setSmallIcon(android.R.drawable.sym_call_incoming)
            .setContentTitle(nameOf(context, number))
            .setContentText(last)
            .setStyle(Notification.BigTextStyle()
                .bigText("$number\n$last\nعدد المكالمات: ${calls.size}"))
            .build())
    }
}
