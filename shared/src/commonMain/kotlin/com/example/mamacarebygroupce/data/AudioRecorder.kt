package com.example.mamacarebygroupce.data

expect class AudioRecorder {
    suspend fun startRecording(): Result<Unit>
    suspend fun stopRecording(): Result<ByteArray>
}

expect fun createAudioRecorder(): AudioRecorder



