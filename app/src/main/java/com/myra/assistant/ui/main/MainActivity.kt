package com.myra.assistant.ui.main

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.myra.assistant.ai.AudioEngine
import com.myra.assistant.ai.GeminiLiveClient
import com.myra.assistant.databinding.ActivityMainBinding
import com.myra.assistant.viewmodel.MainViewModel
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: MainViewModel
    private lateinit var geminiLive: GeminiLiveClient
    private lateinit var audioEngine: AudioEngine
    private lateinit var chatAdapter: ChatAdapter
    private var isRecording = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        viewModel = ViewModelProvider(this)[MainViewModel::class.java]
        chatAdapter = ChatAdapter()
        setupUI()
        checkPermissions()
    }

    private fun setupUI() {
        binding.chatRecycler.adapter = chatAdapter
        binding.micButton.setOnClickListener { toggleMic() }
        binding.orbView.setState(OrbAnimationView.OrbState.IDLE)
        binding.statusText.text = "Tap karke bolo 💬"
    }

    private fun checkPermissions() {
        val permissions = arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.INTERNET, Manifest.permission.READ_CONTACTS)
        val needPermission = permissions.filter { ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED }
        if (needPermission.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, needPermission.toTypedArray(), 101)
        } else {
            initGeminiLive()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (grantResults.all { it == PackageManager.PERMISSION_GRANTED }) { initGeminiLive() }
    }

    private fun initGeminiLive() {
        val apiKey = getSharedPreferences("myra_prefs", Context.MODE_PRIVATE).getString("api_key", "") ?: return
        if (apiKey.isEmpty()) {
            Toast.makeText(this, "API Key set karni padegi Settings mein", Toast.LENGTH_LONG).show()
            return
        }
        geminiLive = GeminiLiveClient(
            context = this,
            apiKey = apiKey,
            onConnected = { onGeminiConnected() },
            onDisconnected = { onGeminiDisconnected() },
            onAudioReceived = { audio -> onAudioReceived(audio) },
            onInputTranscript = { text -> onInputTranscript(text) },
            onOutputTranscript = { text -> onOutputTranscript(text) },
            onTurnComplete = { onTurnComplete() }
        )
        audioEngine = AudioEngine(this)
        geminiLive.connect()
    }

    private fun onGeminiConnected() {
        runOnUiThread {
            binding.statusText.text = "Connected ✓"
            binding.orbView.setState(OrbAnimationView.OrbState.IDLE)
            GlobalScope.launch { geminiLive.sendText("Hey! Main MYRA hoon. Kaise ho tum?") }
        }
        audioEngine.startRecording()
        audioEngine.startPlayback()
    }

    private fun onGeminiDisconnected() {
        runOnUiThread { binding.statusText.text = "Disconnected ❌" }
        audioEngine.release()
    }

    private fun onAudioReceived(audio: ByteArray) { audioEngine.queueAudio(audio) }

    private fun onInputTranscript(text: String) {
        runOnUiThread {
            if (text.isNotEmpty()) {
                chatAdapter.addMessage(ChatMessage(text, isUser = true))
                binding.chatRecycler.scrollToPosition(chatAdapter.itemCount - 1)
            }
        }
    }

    private fun onOutputTranscript(text: String) {
        runOnUiThread {
            if (text.isNotEmpty()) {
                binding.orbView.setState(OrbAnimationView.OrbState.SPEAKING)
                binding.statusText.text = "Bol rahi hoon... 💬"
            }
        }
    }

    private fun onTurnComplete() {
        runOnUiThread {
            binding.orbView.setState(OrbAnimationView.OrbState.LISTENING)
            binding.statusText.text = "Sun rahi hoon... 🎤"
        }
    }

    private fun toggleMic() {
        isRecording = !isRecording
        audioEngine.setMuted(!isRecording)
        if (isRecording) {
            binding.orbView.setState(OrbAnimationView.OrbState.LISTENING)
            binding.statusText.text = "Sun rahi hoon..."
        } else {
            binding.orbView.setState(OrbAnimationView.OrbState.IDLE)
            binding.statusText.text = "Tap karke bolo 💬"
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        geminiLive.disconnect()
        audioEngine.release()
    }
}