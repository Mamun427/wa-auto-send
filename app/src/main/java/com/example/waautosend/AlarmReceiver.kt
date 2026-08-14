package com.example.waautosend

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val phone = intent.getStringExtra("phone") ?: return
        val message = intent.getStringExtra("message") ?: ""
        val id = intent.getIntExtra("id", -1)
        val useBusiness = intent.getBooleanExtra("useBusiness", false)
        val targetPackage = if (useBusiness) "com.whatsapp.w4b" else "com.whatsapp"

        // Tell the accessibility service what message it should confirm/send
        ScheduleStore.setPendingAutoSend(context, message)

        // Open WhatsApp directly into the chat with the message pre-filled.
        // wa.me deep link works without needing the contact saved as a phone contact.
        val uri = Uri.parse("https://wa.me/$phone?text=${Uri.encode(message)}")
        val waIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage(targetPackage)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        try {
            context.startActivity(waIntent)
        } catch (e: Exception) {
            // WhatsApp not installed or link failed - clear the pending flag
            ScheduleStore.clearPendingAutoSend(context)
        }

        // Remove the one-shot schedule entry now that it has fired
        if (id != -1) {
            ScheduleStore.remove(context, id)
        }
    }
}