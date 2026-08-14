package com.example.waautosend

import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class MyAccessibilityService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var attempts = 0

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val packageName = event?.packageName?.toString() ?: return
        if (packageName != "com.whatsapp" && packageName != "com.whatsapp.w4b") return

        // Only act if our app actually scheduled a message that is waiting to be sent
        val pendingMessage = ScheduleStore.getPendingAutoSend(applicationContext) ?: return

        // The chat screen can take a moment to finish loading, so retry a few times
        attempts = 0
        handler.removeCallbacksAndMessages(null)
        tryClickSend(pendingMessage)
    }

    private fun tryClickSend(expectedMessage: String) {
        attempts++
        val root = rootInActiveWindow
        if (root != null) {
            // WhatsApp's send button resource id (may vary slightly between versions)
            val sendButtons = root.findAccessibilityNodeInfosByViewId("com.whatsapp:id/send")
            if (sendButtons.isNotEmpty()) {
                val button = sendButtons[0]
                if (button.isClickable) {
                    button.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    ScheduleStore.clearPendingAutoSend(applicationContext)
                    return
                }
            }
        }
        // Retry for up to ~5 seconds while the chat screen finishes loading
        if (attempts < 10) {
            handler.postDelayed({ tryClickSend(expectedMessage) }, 500)
        } else {
            // Give up silently; user can send manually this time
            ScheduleStore.clearPendingAutoSend(applicationContext)
        }
    }

    override fun onInterrupt() {}
}
