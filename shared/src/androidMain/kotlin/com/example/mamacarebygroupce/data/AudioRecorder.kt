package com.example.mamacarebygroupce.data

import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

actual class AudioRecorder {
    private var audioRecord: AudioRecord? = null
    private var isRecording = false
    private val sampleRate = 16000
    private val channelConfig = AudioFormat.CHANNEL_IN_MONO
    private val audioFormat = AudioFormat.ENCODING_PCM_16BIT
    private val bufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)

    actual suspend fun startRecording(): Result<Unit> = withContext(Dispatchers.Default) {
        @Suppress("MissingPermission")
        return@withContext try {
            audioRecord = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                channelConfig,
                audioFormat,
                bufferSize * 2
            )
            audioRecord?.startRecording()
            isRecording = true
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    actual suspend fun stopRecording(): Result<ByteArray> = withContext(Dispatchers.Default) {
        @Suppress("MissingPermission")
        return@withContext try {
            if (!isRecording || audioRecord == null) {
                return@withContext Result.failure(Exception("Recording not started"))
            }

            isRecording = false
            audioRecord?.stop()
            
            val audioData = ByteArrayOutputStream()
            val buffer = ByteArray(bufferSize)
            
            // Read remaining data from AudioRecord
            audioRecord?.let { record ->
                var bytesRead = record.read(buffer, 0, buffer.size)
                while (bytesRead > 0) {
                    audioData.write(buffer, 0, bytesRead)
                    bytesRead = record.read(buffer, 0, buffer.size)
                }
            }
            
            audioRecord?.release()
            audioRecord = null

            val result = audioData.toByteArray()
            if (result.isEmpty()) {
                Result.failure(Exception("No audio data recorded"))
            } else {
                Result.success(result)
            }
        } catch (e: Exception) {
            audioRecord?.release()
            audioRecord = null
            isRecording = false
            Result.failure(e)
        }
    }
}

actual fun createAudioRecorder(): AudioRecorder = AudioRecorder()


