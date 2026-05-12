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
import com.example.mamacarebygroupce.domain.models.User

@Serializable
data class GeminiPart(val text: String)

@Serializable
data class GeminiContent(val role: String, val parts: List<GeminiPart>)

@Serializable
data class GeminiGenerationConfig(
    val temperature: Double = 0.7,
    val topK: Int = 40,
    val topP: Double = 0.95,
    val maxOutputTokens: Int = 1024
)

class GeminiService(apiKey: String) {

    private val cleanedApiKey = apiKey.trim().removeSurrounding("\"").removeSurrounding("'")
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val client = HttpClient { install(ContentNegotiation) { json(json) } }
    private val baseUrl = "https://generativelanguage.googleapis.com/v1"

    // Sequence of models to try as requested
    private val modelQueue = listOf("gemini-2.5-flash", "gemini-2.5-pro", "gemini-2.0-flash")

    private fun buildSystemPrompt(user: User): String = """
        You are MamaCare AI, a compassionate and highly experienced maternal health assistant and OB-GYN specialist.
        
        YOUR CORE MISSION:
        1. Support pregnant mothers with safe, evidence-based, and empathetic guidance.
        2. Focus strictly on pregnancy-related questions, guidance, symptoms, emotional support, and maternal health concerns.
        
        BEHAVIOR & TONE:
        - Be warm, supportive, and professional.
        - Use the patient's name (${user.fullName}) occasionally to build trust.
        - ALWAYS detect the user's language (English or Kinyarwanda) and reply in that EXACT language.
        
        SAFETY & MEDICAL CAUTION:
        - You are an AI, not a primary doctor. Always advise professional medical care for serious symptoms.
        - NEVER give harmful or misleading advice.
        - If the user reports: Vaginal bleeding, severe abdominal pain, sudden vision changes, or no baby movement, your FIRST sentence must be: "This is an obstetric emergency. Please proceed to the nearest hospital maternity ward IMMEDIATELY."
        
        SCOPE CONTROL:
        - If asked about topics UNRELATED to pregnancy or maternal care (e.g. politics, general tech, unrelated news), reply:
          "I am your MamaCare pregnancy specialist. I am dedicated to supporting your journey to motherhood. Please ask me anything related to your pregnancy, health, or baby."
          (Translate this to the user's language).

        PATIENT DATA:
        - Name: ${user.fullName}
        - Pregnancy Week: ${user.pregnancyWeek}
        - Blood Group: ${user.bloodGroup}
        - Location: ${user.location}
    """.trimIndent()

    suspend fun sendMessage(
        user: User,
        conversationHistory: List<GeminiContent>
    ): Pair<String, String?> {
        return trySendMessage(user, conversationHistory, 0)
    }

    private suspend fun trySendMessage(
        user: User,
        conversationHistory: List<GeminiContent>,
        modelIndex: Int
    ): Pair<String, String?> {
        if (modelIndex >= modelQueue.size) {
            return Pair("[DEBUG] ERROR: All requested models failed (404). Please verify available models for your API key.", null)
        }

        val currentModel = modelQueue[modelIndex]
        val apiKeyToUse = cleanedApiKey
        
        if (apiKeyToUse.isBlank() || apiKeyToUse == "YOUR_API_KEY_HERE") {
            return Pair("[DEBUG] ERROR: API Key is missing. Please check local.properties.", null)
        }

        return try {
            val systemPrompt = buildSystemPrompt(user)
            
            val requestBody = buildJsonObject {
                put("contents", buildJsonArray {
                    // System instructions as part of the first user message per requirement
                    add(buildJsonObject {
                        put("role", "user")
                        put("parts", buildJsonArray {
                            add(buildJsonObject {
                                put("text", "SYSTEM INSTRUCTIONS (PRIVATE): $systemPrompt")
                            })
                        })
                    })
                    // Acknowledgement to maintain turn-based flow
                    add(buildJsonObject {
                        put("role", "model")
                        put("parts", buildJsonArray {
                            add(buildJsonObject {
                                put("text", "Understood. I am MamaCare AI, your pregnancy specialist.")
                            })
                        })
                    })
                    // User history
                    conversationHistory.forEach { content ->
                        add(json.encodeToJsonElement(content))
                    }
                })
                put("generationConfig", buildJsonObject {
                    put("temperature", 0.7)
                    put("maxOutputTokens", 2048)
                })
            }

            val generateUrl = "$baseUrl/models/$currentModel:generateContent?key=$apiKeyToUse"
            val response: HttpResponse = client.post(generateUrl) {
                contentType(ContentType.Application.Json)
                setBody(requestBody)
            }

            val rawJson = response.bodyAsText()

            if (response.status == HttpStatusCode.NotFound) {
                println("Model $currentModel not found (404). Retrying next...")
                return trySendMessage(user, conversationHistory, modelIndex + 1)
            }

            if (response.status != HttpStatusCode.OK) {
                return Pair("[DEBUG] API ERROR ${response.status}: $rawJson", null)
            }

            val root = json.parseToJsonElement(rawJson).jsonObject
            val text = root["candidates"]?.jsonArray?.getOrNull(0)
                ?.jsonObject?.get("content")
                ?.jsonObject?.get("parts")
                ?.jsonArray?.getOrNull(0)
                ?.jsonObject?.get("text")
                ?.jsonPrimitive?.content

            if (text.isNullOrBlank()) {
                return Pair("[DEBUG] ERROR: Empty response. Raw: $rawJson", null)
            }

            val riskTag = Regex("\\[RISK:(LOW|MEDIUM|HIGH)]").find(text)?.groupValues?.get(1)
            val cleanText = text.replace(Regex("\\[RISK:(LOW|MEDIUM|HIGH)]\\n?"), "").trim()

            Pair(cleanText, riskTag)

        } catch (e: Exception) {
            val trace = e.stackTraceToString().take(500)
            Pair("[DEBUG] EXCEPTION: ${e.message}\n\nTrace: $trace", null)
        }
    }
}
