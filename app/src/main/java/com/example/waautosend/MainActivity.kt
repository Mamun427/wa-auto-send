package com.example.waautosend

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.text.TextUtils
import android.view.accessibility.AccessibilityManager
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var listView: ListView
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        listView = findViewById(R.id.scheduleListView)
        statusText = findViewById(R.id.statusText)

        findViewById<Button>(R.id.enableAccessibilityButton).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        findViewById<Button>(R.id.addScheduleButton).setOnClickListener {
            startActivity(Intent(this, AddScheduleActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        refreshList()
        updateAccessibilityStatus()
    }

    private fun refreshList() {
        val items = ScheduleStore.getAll(this).sortedBy { it.timeMillis }
        val fmt = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        val display = items.map {
            val appLabel = if (it.useBusiness) "WhatsApp Business" else "WhatsApp"
            "${it.phone} ($appLabel)\n${it.message.take(40)}\n${fmt.format(it.timeMillis)}"
        }
        listView.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, display)

        // Long-press to delete a schedule
        listView.setOnItemLongClickListener { _, _, position, _ ->
            val item = items[position]
            ScheduleStore.remove(this, item.id)
            AlarmScheduler.cancel(this, item.id)
            refreshList()
            true
        }
    }

    private fun updateAccessibilityStatus() {
        statusText.text = if (isAccessibilityServiceEnabled()) {
            "✅ Accessibility চালু আছে — অটো-সেন্ড কাজ করবে"
        } else {
            getString(R.string.accessibility_not_enabled)
        }
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val am = getSystemService(ACCESSIBILITY_SERVICE) as AccessibilityManager
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        val serviceId = "$packageName/${MyAccessibilityService::class.java.canonicalName}"
        return enabledServices.split(":").any { it.equals(serviceId, ignoreCase = true) }
                && am.isEnabled
    }
}