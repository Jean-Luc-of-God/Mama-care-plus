package com.example.mamacarebygroupce.data

actual class AudioRecorder {
    actual suspend fun startRecording(): Result<Unit> {
        return Result.failure(Exception("Audio recording not supported on this platform"))
    }

    actual suspend fun stopRecording(): Result<ByteArray> {
        return Result.failure(Exception("Audio recording not supported on this platform"))
    }
}

actual fun createAudioRecorder(): AudioRecorder = AudioRecorder()



