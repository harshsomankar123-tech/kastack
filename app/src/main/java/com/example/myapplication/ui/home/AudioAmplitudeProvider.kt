package com.example.myapplication.ui.home

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.log10
import kotlin.math.max
import kotlin.random.Random

class AudioAmplitudeProvider(private val context: Context) {

    private val _amplitude = MutableStateFlow(0f)
    val amplitude: StateFlow<Float> = _amplitude.asStateFlow()

    private var audioRecord: AudioRecord? = null
    private var recordingJob: Job? = null
    private var isRecording = false

    private val sampleRate = 16000
    private val channelConfig = AudioFormat.CHANNEL_IN_MONO
    private val audioFormat = AudioFormat.ENCODING_PCM_16BIT

    @SuppressLint("MissingPermission")
    fun startListening(scope: CoroutineScope) {
        if (isRecording) return
        isRecording = true

        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasPermission) {
            // Permission not granted, fallback to mocked amplitude
            startMockListening(scope)
            return
        }

        try {
            val minBufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)
            if (minBufferSize == AudioRecord.ERROR || minBufferSize == AudioRecord.ERROR_BAD_VALUE) {
                startMockListening(scope)
                return
            }

            audioRecord = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                channelConfig,
                audioFormat,
                minBufferSize * 2
            )

            if (audioRecord?.state != AudioRecord.STATE_INITIALIZED) {
                startMockListening(scope)
                return
            }

            audioRecord?.startRecording()

            recordingJob = scope.launch(Dispatchers.IO) {
                val audioBuffer = ShortArray(minBufferSize)
                while (isRecording) {
                    val readResult = audioRecord?.read(audioBuffer, 0, audioBuffer.size) ?: 0
                    if (readResult > 0) {
                        var sum = 0.0
                        for (i in 0 until readResult) {
                            sum += audioBuffer[i] * audioBuffer[i]
                        }
                        val rms = Math.sqrt(sum / readResult)
                        // Convert RMS to DB
                        val db = if (rms > 0) 20 * log10(rms) else 0.0
                        // Normalize DB to 0.0 - 1.0 (assuming 0 to 90 db range)
                        val normalized = max(0.0, db / 90.0).toFloat()
                        _amplitude.value = normalized
                    }
                    kotlinx.coroutines.delay(50)
                }
            }
        } catch (e: Exception) {
            startMockListening(scope)
        }
    }

    fun stopListening() {
        isRecording = false
        recordingJob?.cancel()
        recordingJob = null
        try {
            audioRecord?.stop()
            audioRecord?.release()
        } catch (e: Exception) {
            // Ignore
        }
        audioRecord = null
        _amplitude.value = 0f
    }

    private fun startMockListening(scope: CoroutineScope) {
        recordingJob = scope.launch(Dispatchers.Default) {
            var baseAmplitude = 0.2f
            while (isRecording) {
                // Simulate a voice wave
                val randomFactor = Random.nextFloat() * 0.4f
                val targetAmp = baseAmplitude + randomFactor
                _amplitude.value = targetAmp.coerceIn(0.1f, 0.9f)
                kotlinx.coroutines.delay(100)
            }
        }
    }
}
