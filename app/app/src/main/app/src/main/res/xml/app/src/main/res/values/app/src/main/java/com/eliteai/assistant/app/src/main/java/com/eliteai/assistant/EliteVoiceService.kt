package com.eliteai.assistant

import android.app.*
import android.content.Intent
import android.os.*
import android.speech.*
import android.speech.tts.TextToSpeech
import androidx.core.app.NotificationCompat
import java.util.*

class EliteVoiceService : Service(), TextToSpeech.OnInitListener {
    private var speechRecognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var isUserStopped = false
    private val mainHandler = Handler(Looper.getMainLooper())

    companion object {
        const val CHANNEL_ID = "elite_ai_voice_channel"
        const val ACTION_STOP = "ACTION_STOP_ELITE"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        tts = TextToSpeech(this, this)
        initSpeechRecognizer()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            isUserStopped = true
            speechRecognizer?.stopListening()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }
        isUserStopped = false
        startForeground(101, buildNotification("Elite AI Active — Listening in Background..."))
        startListeningLoop()
        return START_STICKY
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale.US
            tts?.setPitch(1.15f)
            tts?.setSpeechRate(1.02f)
        }
    }

    private fun initSpeechRecognizer() {
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onError(error: Int) {
                if (!isUserStopped) mainHandler.postDelayed({ startListeningLoop() }, 400)
            }
            override fun onResults(results: Bundle?) {
                val spokenText = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.trim() ?: ""
                if (spokenText.isNotEmpty()) processVoiceCommand(spokenText)
                if (!isUserStopped) mainHandler.postDelayed({ startListeningLoop() }, 300)
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
    }

    private fun startListeningLoop() {
        if (isUserStopped) return
        val recognizerIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        try {
            speechRecognizer?.startListening(recognizerIntent)
        } catch (e: Exception) {
            mainHandler.postDelayed({ startListeningLoop() }, 600)
        }
    }

    private fun processVoiceCommand(raw: String) {
        val lower = raw.lowercase(Locale.getDefault())
        val access = EliteAccessibilityService.instance
        when {
            lower.contains("whatsapp") -> {
                val msg = raw.replace(Regex("(?i)whatsapp|open|karo|bhejo|message|band"), "").trim()
                speak("Closing active app and opening WhatsApp")
                access?.closeYouTubeAndOpenWhatsApp(msg)
            }
            lower.contains("youtube") && (lower.contains("band") || lower.contains("close") || lower.contains("stop")) -> {
                speak("YouTube band kar diya hai")
                access?.closeCurrentAppToHome()
            }
            lower.contains("youtube") -> {
                val query = raw.replace(Regex("(?i)open|youtube|par|pe|chalao|play|search|kholo"), "").trim()
                speak("Opening YouTube")
                access?.openYouTubeApp(query)
            }
            lower == "back" || lower.contains("peeche jao") -> {
                access?.pressSystemBack()
            }
            lower.contains("elite stop") || lower.contains("assistant band karo") -> {
                speak("Stopping Elite AI")
                isUserStopped = true
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
    }

    private fun speak(text: String) {
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "elite_tts")
    }

    private fun buildNotification(content: String): Notification {
        val stopPending = PendingIntent.getService(
            this, 0,
            Intent(this, EliteVoiceService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("ELITE AI — ANY TASK • ANYTIME")
            .setContentText(content)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setOngoing(true)
            .addAction(android.R.drawable.ic_media_pause, "Stop / Cut", stopPending)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getSystemService(NotificationManager::class.java)?.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Elite AI Background Voice", NotificationManager.IMPORTANCE_LOW)
            )
        }
    }

    override fun onDestroy() {
        isUserStopped = true
        speechRecognizer?.destroy()
        tts?.shutdown()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
