package com.familygrid.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra(ReminderNotificationHelper.EXTRA_REMINDER_ID, 0)
        val title = intent.getStringExtra(ReminderNotificationHelper.EXTRA_TITLE)
            ?: "Familygrid Measurement Reminder"
        val message = intent.getStringExtra(ReminderNotificationHelper.EXTRA_MESSAGE)
            ?: "Time to update family clothing measurements."

        ReminderNotificationHelper.showNotification(context, id, title, message)
    }
}
