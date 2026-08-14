package com.example.waautosend

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class ScheduledMessage(
    val id: Int,
    val phone: String,
    val message: String,
    val timeMillis: Long,
    val useBusiness: Boolean = false // false = regular WhatsApp, true = WhatsApp Business
)

object ScheduleStore {
    private const val PREFS = "wa_schedules"
    private const val KEY = "schedule_list"

    fun getAll(context: Context): MutableList<ScheduledMessage> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY, "[]") ?: "[]"
        val arr = JSONArray(raw)
        val result = mutableListOf<ScheduledMessage>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            result.add(
                ScheduledMessage(
                    id = o.getInt("id"),
                    phone = o.getString("phone"),
                    message = o.getString("message"),
                    timeMillis = o.getLong("timeMillis"),
                    useBusiness = o.optBoolean("useBusiness", false)
                )
            )
        }
        return result
    }

    fun add(context: Context, item: ScheduledMessage) {
        val all = getAll(context)
        all.add(item)
        saveAll(context, all)
    }

    fun remove(context: Context, id: Int) {
        val all = getAll(context)
        all.removeAll { it.id == id }
        saveAll(context, all)
    }

    private fun saveAll(context: Context, list: List<ScheduledMessage>) {
        val arr = JSONArray()
        for (item in list) {
            val o = JSONObject()
            o.put("id", item.id)
            o.put("phone", item.phone)
            o.put("message", item.message)
            o.put("timeMillis", item.timeMillis)
            o.put("useBusiness", item.useBusiness)
            arr.put(o)
        }
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY, arr.toString()).apply()
    }

    fun nextId(context: Context): Int {
        val all = getAll(context)
        return (all.maxOfOrNull { it.id } ?: 0) + 1
    }

    // Flag used to tell the Accessibility Service that a WhatsApp chat was
    // just opened by our alarm and it should look for the Send button.
    fun setPendingAutoSend(context: Context, expectedMessage: String?) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean("pending", expectedMessage != null)
            .putString("pending_message", expectedMessage)
            .apply()
    }

    fun getPendingAutoSend(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return if (prefs.getBoolean("pending", false)) prefs.getString("pending_message", null) else null
    }

    fun clearPendingAutoSend(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit().putBoolean("pending", false).remove("pending_message").apply()
    }
}