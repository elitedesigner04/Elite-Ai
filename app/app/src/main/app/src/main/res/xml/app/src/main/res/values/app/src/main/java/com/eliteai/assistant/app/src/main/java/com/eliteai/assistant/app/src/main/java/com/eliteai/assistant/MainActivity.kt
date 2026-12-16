package com.eliteai.assistant

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(64, 120, 64, 64)
            setBackgroundColor(0xFF0B1324.toInt())
        }

        val title = TextView(this).apply {
            text = "ELITE AI"
            textSize = 28f
            setTextColor(0xFFFFFFFF.toInt())
        }

        val subtitle = TextView(this).apply {
            text = "ANY TASK • ANYTIME\nBackground Voice & App Controller"
            textSize = 14f
            setTextColor(0xFF94A3B8.toInt())
            setPadding(0, 12, 0, 48)
        }

        val btnAccessibility = Button(this).apply {
            text = "1. Enable Accessibility Permission"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                Toast.makeText(this@MainActivity, "Installed Apps mein ja kar Elite AI ON karein", Toast.LENGTH_LONG).show()
            }
        }

        val btnStart = Button(this).apply {
            text = "2. Start Background Voice (Never Stops)"
            setOnClickListener {
                if (checkAndRequestPermissions()) {
                    val serviceIntent = Intent(this@MainActivity, EliteVoiceService::class.java)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        startForegroundService(serviceIntent)
                    } else {
                        startService(serviceIntent)
                    }
                    Toast.makeText(this@MainActivity, "Elite AI Started! Ab YouTube ya WhatsApp open karein.", Toast.LENGTH_SHORT).show()
                }
            }
        }

        val btnStop = Button(this).apply {
            text = "Stop / Cut Service"
            setOnClickListener {
                val stopIntent = Intent(this@MainActivity, EliteVoiceService::class.java).apply {
                    action = EliteVoiceService.ACTION_STOP
                }
                startService(stopIntent)
                Toast.makeText(this@MainActivity, "Elite AI Stopped", Toast.LENGTH_SHORT).show()
            }
        }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(btnAccessibility)
        layout.addView(btnStart)
        layout.addView(btnStop)
        setContentView(layout)
    }

    private fun checkAndRequestPermissions(): Boolean {
        val perms = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            perms.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        val missing = perms.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        return if (missing.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, missing.toTypedArray(), 200)
            false
        } else {
            true
        }
    }
}
