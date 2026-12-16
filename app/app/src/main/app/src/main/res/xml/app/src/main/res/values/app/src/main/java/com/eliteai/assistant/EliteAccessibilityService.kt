package com.eliteai.assistant

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.net.Uri
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast

class EliteAccessibilityService : AccessibilityService() {

    companion object {
        var instance: EliteAccessibilityService? = null
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {}

    override fun onDestroy() {
        super.onDestroy()
        instance = null
    }

    fun closeCurrentAppToHome() {
        performGlobalAction(GLOBAL_ACTION_HOME)
    }

    fun pressSystemBack() {
        performGlobalAction(GLOBAL_ACTION_BACK)
    }

    fun closeYouTubeAndOpenWhatsApp(messageText: String = "") {
        performGlobalAction(GLOBAL_ACTION_HOME)

        val launchIntent = if (messageText.isNotEmpty()) {
            Intent(Intent.ACTION_VIEW, Uri.parse("https://api.whatsapp.com/send?text=${Uri.encode(messageText)}")).apply {
                setPackage("com.whatsapp")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        } else {
            packageManager.getLaunchIntentForPackage("com.whatsapp")?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }

        if (launchIntent != null) {
            startActivity(launchIntent)
        } else {
            Toast.makeText(this, "WhatsApp install nahi hai", Toast.LENGTH_SHORT).show()
        }
    }

    fun openYouTubeApp(searchQuery: String = "") {
        val intent = if (searchQuery.isNotEmpty()) {
            Intent(Intent.ACTION_SEARCH).apply {
                setPackage("com.google.android.youtube")
                putExtra("query", searchQuery)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        } else {
            packageManager.getLaunchIntentForPackage("com.google.android.youtube")?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }

        if (intent != null) {
            startActivity(intent)
        }
    }
}
