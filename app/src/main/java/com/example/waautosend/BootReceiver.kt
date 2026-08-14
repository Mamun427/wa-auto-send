package com.example.waautosend

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val all = ScheduleStore.getAll(context)
            for (item in all) {
                AlarmScheduler.schedule(context, item)
            }
        }
    }
}
