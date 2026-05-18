package com.myra.assistant.ai

import android.content.Context
import android.media.*
import android.util.Log
import kotlinx.coroutines.*
import java.util.concurrent.LinkedBlockingQueue
import kotlin.math.sqrt

class AudioEngine(private val context: Context) {
    private val TAG = "AudioEngine"
    private var audioRecord: AudioRecord? = null
    private var audioTrack: AudioTrack? = null
    private val audioQueue = LinkedBlockingQueue<ByteArray>()
    private var isMuted = false
    private var isRecording = false
    private var isPlaying = false
    private var recordingJob: Job? = null
    private var playbackJob: Job? = null

    var onAmplitudeChanged: (Float) -> Unit = {}
    var onSpeakingStarted: () -> Unit = {}
    var onSpeakingStopped: () -> Unit = {}

    fun startRecording() {
        if (isRecording) return
        try {
            val minBufferSize = AudioRecord.getMinBufferSize(16000, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
            audioRecord = AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION, 16000, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, minBufferSize * 2)
            audioRecord?.startRecording()
            isRecording = true
            recordingJob = GlobalScope.launch(Dispatchers.Default) {
                val buffer = ByteArray(1024)
                while (isRecording && isActive) {
                    try {
                        val readSize = audioRecord?.read(buffer, 0, buffer.size) ?: 0
                        if (readSize > 0 && !isMuted && !isPlaying) {
                            onAmplitudeChanged(calculateRMS(buffer, readSize))
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Recording error: ${e.message}")
                    }
                }
            }
            Log.d(TAG, "Recording started")
        } catch (e: Exception) {
            Log.e(TAG, "Error: ${e.message}")
        }
    }

    fun startPlayback() {
        if (isPlaying) return
        try {
            val minBufferSize = AudioTrack.getMinBufferSize(24000, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
            audioTrack = AudioTrack(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANT).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build(),
                AudioFormat.Builder().setSampleRate(24000).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).setEncoding(AudioFormat.ENCODING_PCM_16BIT).build(),
                minBufferSize * 2, AudioTrack.MODE_STREAM)
            audioTrack?.play()
            isPlaying = true
            onSpeakingStarted()
            playbackJob = GlobalScope.launch(Dispatchers.Default) {
                while (isPlaying && isActive) {
                    val chunk = audioQueue.poll() ?: run { delay(10); continue }
                    audioTrack?.write(chunk, 0, chunk.size)
                }
            }
            Log.d(TAG, "Playback started")
        } catch (e: Exception) {
            Log.e(TAG, "Error: ${e.message}")
        }
    }

    fun queueAudio(audioBytes: ByteArray) {
        audioQueue.offer(audioBytes)
    }

    fun setMuted(muted: Boolean) {
        isMuted = muted
    }

    fun interrupt() {
        audioQueue.clear()
        audioTrack?.stop()
        isPlaying = false
        onSpeakingStopped()
    }

    fun release() {
        isRecording = false
        isPlaying = false
        audioRecord?.stop()
        audioRecord?.release()
        audioTrack?.stop()
        audioTrack?.release()
        recordingJob?.cancel()
        playbackJob?.cancel()
    }

    private fun calculateRMS(audioData: ByteArray, size: Int): Float {
        var sum = 0.0
        for (i in 0 until size step 2) {
            val sample = ((audioData[i + 1].toInt() shl 8) or (audioData[i].toInt() and 0xFF)).toShort()
            sum += (sample * sample).toDouble()
        }
        val rms = sqrt(sum / (size / 2))
        return (rms / 32768.0f).coerceIn(0f, 1f)
    }
}