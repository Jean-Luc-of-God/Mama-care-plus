package com.example.mamacarebygroupce

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class ChatRequest(val message: String, val context: String? = null)

@Serializable
data class ChatResponse(val reply: String)

class ApiService {
    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                prettyPrint = true
                isLenient = true
            })
        }
        install(Logging) {
            level = LogLevel.BODY
        }
    }

    // Replace with your actual backend URL
    private val BASE_URL = "https://api.mamacare.example.com"

    suspend fun syncUserData(user: User): Boolean {
        return try {
            val response = client.post("$BASE_URL/sync") {
                contentType(ContentType.Application.Json)
                setBody(user)
            }
            response.status.isSuccess()
        } catch (e: Exception) {
            println("Sync Error: ${e.message}")
            false
        }
    }

    suspend fun getAiReply(message: String, userContext: String): String {
        return try {
            // This is a placeholder for a real AI API call (e.g., OpenAI, Gemini, or your own backend)
            // For now, we simulate a network delay
            val response = client.post("$BASE_URL/chat") {
                contentType(ContentType.Application.Json)
                setBody(ChatRequest(message, userContext))
            }
            val result: ChatResponse = response.body()
            result.reply
        } catch (e: Exception) {
            // Fallback for demo if backend is not ready
            "I'm having trouble connecting to my knowledge base right now. Please try again later."
        }
    }
}
