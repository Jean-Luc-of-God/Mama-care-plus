package com.example.mamacarebygroupce.data

import io.ktor.client.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlinx.serialization.json.*

@Serializable
data class SpeechRecognitionAudio(val content: String)

@Serializable
data class SpeechRecognitionConfig(
    val encoding: String = "LINEAR16",
    val languageCode: String = "en-US",
    val sampleRateHertz: Int = 16000,
    val maxAlternatives: Int = 1
)

@Serializable
data class SpeechRecognitionRequest(
    val config: SpeechRecognitionConfig,
    val audio: SpeechRecognitionAudio
)

@Serializable
data class SpeechRecognitionResponse(
    val results: List<RecognitionResult>? = null,
    val error: ErrorInfo? = null
)

@Serializable
data class RecognitionResult(
    val alternatives: List<RecognitionAlternative>? = null,
    val isFinal: Boolean = false
)

@Serializable
data class RecognitionAlternative(
    val transcript: String = "",
    val confidence: Float = 0f
)

@Serializable
data class ErrorInfo(
    val code: Int,
    val message: String,
    val details: List<ErrorDetail>? = null
)

@Serializable
data class ErrorDetail(
    @SerialName("@type")
    val type: String = "",
    val detail: String = ""
)

class SpeechToTextService(apiKey: String, private val isKinyarwanda: Boolean = false) {

    private val cleanedApiKey = apiKey.trim().removeSurrounding("\"").removeSurrounding("'")
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val client = HttpClient { install(ContentNegotiation) { json(json) } }
    private val baseUrl = "https://speech.googleapis.com/v1/speech:recognize"

    suspend fun transcribeAudio(audioBase64: String): Pair<String, String?> {
        if (cleanedApiKey.isBlank() || cleanedApiKey == "YOUR_API_KEY_HERE") {
            return Pair("[ERROR] Speech API Key is missing. Please check local.properties.", null)
        }

        return try {
            val languageCode = if (isKinyarwanda) "rw-RW" else "en-US"

            val requestBody = buildJsonObject {
                put("config", buildJsonObject {
                    put("encoding", "LINEAR16")
                    put("languageCode", languageCode)
                    put("sampleRateHertz", 16000)
                    put("maxAlternatives", 1)
                })
                put("audio", buildJsonObject {
                    put("content", audioBase64)
                })
            }

            val recognizeUrl = "$baseUrl?key=$cleanedApiKey"
            val response: HttpResponse = client.post(recognizeUrl) {
                contentType(ContentType.Application.Json)
                setBody(requestBody)
            }

            val rawJson = response.bodyAsText()

            if (response.status == HttpStatusCode.Forbidden) {
                return Pair("[ERROR] Speech API is not enabled. Please enable it in the Google Cloud Console for your project.", null)
            }

            if (response.status != HttpStatusCode.OK) {
                return Pair("[ERROR] Speech API failed ${response.status}: $rawJson", null)
            }

            val root = json.parseToJsonElement(rawJson).jsonObject
            
            // Check for error in response
            if (root.containsKey("error")) {
                val errorObj = root["error"]?.jsonObject
                val errorMessage = errorObj?.get("message")?.jsonPrimitive?.content
                    ?: "Unknown speech recognition error"
                return Pair("[ERROR] $errorMessage", null)
            }

            // Extract transcript from results
            val results = root["results"]?.jsonArray
            if (results == null || results.isEmpty()) {
                return Pair("[INFO] No speech detected. Please try again.", null)
            }

            val transcript = results
                .mapNotNull { result ->
                    result.jsonObject["alternatives"]
                        ?.jsonArray
                        ?.getOrNull(0)
                        ?.jsonObject
                        ?.get("transcript")
                        ?.jsonPrimitive
                        ?.content
                }
                .joinToString(" ")
                .trim()

            if (transcript.isEmpty()) {
                return Pair("[INFO] Could not understand speech. Please speak clearly and try again.", null)
            }

            Pair(transcript, null)

        } catch (e: Exception) {
            val trace = e.stackTraceToString().take(300)
            Pair("[ERROR] Exception: ${e.message}\n$trace", null)
        }
    }
}

