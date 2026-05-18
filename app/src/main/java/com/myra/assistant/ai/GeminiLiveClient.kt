package com.myra.assistant.ai

import android.content.Context
import android.util.Log
import kotlinx.coroutines.*
import okhttp3.*
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class GeminiLiveClient(
    private val context: Context,
    private val apiKey: String,
    private val onConnected: () -> Unit = {},
    private val onDisconnected: () -> Unit = {},
    private val onAudioReceived: (ByteArray) -> Unit = {},
    private val onInputTranscript: (String) -> Unit = {},
    private val onOutputTranscript: (String) -> Unit = {},
    private val onTurnComplete: () -> Unit = {}
) {
    private val TAG = "GeminiLiveClient"
    private var webSocket: WebSocket? = null
    private val okHttpClient = OkHttpClient.Builder().readTimeout(60, TimeUnit.SECONDS).build()
    private var keepaliveJob: Job? = null

    fun connect(model: String = "models/gemini-2.5-flash-native-audio-preview-12-2025") {
        val wsUrl = "wss://generativelanguage.googleapis.com/ws/google.ai.generativelanguage.v1alpha.GenerativeService.BidiGenerateContent?key=$apiKey"
        val request = Request.Builder().url(wsUrl).build()
        webSocket = okHttpClient.newWebSocket(request, WebSocketListener())
    }

    fun disconnect() {
        keepaliveJob?.cancel()
        webSocket?.close(1000, "Closing")
        webSocket = null
    }

    fun sendText(text: String) {
        val message = JSONObject()
        val turns = JSONArray()
        val turn = JSONObject().apply {
            put("role", "user")
            put("parts", JSONArray().put(JSONObject().put("text", text)))
        }
        turns.put(turn)
        message.put("client_content", JSONObject().put("turns", turns).put("turn_complete", true))
        webSocket?.send(message.toString())
    }

    fun sendAudio(audioBytes: ByteArray) {
        val base64Audio = android.util.Base64.encodeToString(audioBytes, android.util.Base64.NO_WRAP)
        val message = JSONObject().put("realtime_input", JSONObject().put("media_chunks", JSONArray().put(JSONObject().apply {
            put("mime_type", "audio/pcm;rate=16000")
            put("data", base64Audio)
        })))
        webSocket?.send(message.toString())
    }

    private inner class WebSocketListener : okhttp3.WebSocketListener() {
        override fun onOpen(webSocket: WebSocket, response: Response) {
            Log.d(TAG, "WebSocket Connected!")
            sendSetupMessage()
            onConnected()
            startKeepalive()
        }

        override fun onMessage(webSocket: WebSocket, text: String) {
            try {
                val json = JSONObject(text)
                if (json.has("serverContent")) {
                    val serverContent = json.getJSONObject("serverContent")
                    if (serverContent.has("modelTurn")) {
                        val modelTurn = serverContent.getJSONObject("modelTurn")
                        if (modelTurn.has("parts")) {
                            val parts = modelTurn.getJSONArray("parts")
                            for (i in 0 until parts.length()) {
                                val part = parts.getJSONObject(i)
                                if (part.has("inlineData")) {
                                    val base64Data = part.getJSONObject("inlineData").getString("data")
                                    val audioBytes = android.util.Base64.decode(base64Data, android.util.Base64.DEFAULT)
                                    onAudioReceived(audioBytes)
                                }
                            }
                        }
                    }
                    if (serverContent.has("outputTranscription")) {
                        onOutputTranscript(serverContent.getJSONObject("outputTranscription").optString("text", ""))
                    }
                    if (serverContent.has("inputTranscription")) {
                        onInputTranscript(serverContent.getJSONObject("inputTranscription").optString("text", ""))
                    }
                    if (serverContent.optBoolean("turnComplete")) onTurnComplete()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error: ${e.message}")
            }
        }

        override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
            Log.e(TAG, "Error: ${t.message}")
            onDisconnected()
        }

        override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
            onDisconnected()
        }
    }

    private fun sendSetupMessage() {
        val setup = JSONObject().put("setup", JSONObject().apply {
            put("model", "models/gemini-2.5-flash-native-audio-preview-12-2025")
            put("system_instruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", "You are MYRA. Respond in Hinglish. Keep it short (2-3 sentences).")))
            put("generation_config", JSONObject().apply {
                put("response_modalities", JSONArray().put("AUDIO"))
                put("speech_config", JSONObject().put("voice_config", JSONObject().put("prebuilt_voice_config", JSONObject().put("voice_name", "Aoede"))))
                put("temperature", 0.9)
            })
            put("output_audio_transcription", JSONObject())
            put("input_audio_transcription", JSONObject())
        })
        webSocket?.send(setup.toString())
    }

    private fun startKeepalive() {
        keepaliveJob = GlobalScope.launch(Dispatchers.Default) {
            while (isActive) {
                delay(8000)
                try {
                    sendAudio(ByteArray(1024))
                } catch (e: Exception) {
                    Log.e(TAG, "Keepalive error: ${e.message}")
                }
            }
        }
    }
}