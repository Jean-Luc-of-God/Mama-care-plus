package com.example.mamacarebygroupce.server

import kotlinx.serialization.Serializable
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.http.HttpStatusCode
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.statements.UpdateStatement

@Serializable
data class ChatRequest(val message: String, val context: String? = null)

@Serializable
data class ChatResponse(val reply: String)

@Serializable
data class User(
    val fullName: String = "Guest",
    val email: String = "",
    val password: String = "",
    val phoneNumber: String = "",
    val location: String = "Unknown",
    val countryOfOrigin: String = "Unknown",
    val countryOfResidence: String = "Unknown",
    val dueDate: String = "Unknown",
    val bloodGroup: String = "Unknown",
    val pregnancyWeek: Int = 1,
    val lmpDate: String = "",
    val healthScore: Int = 100,
    val riskLevel: String = "Low",
    val nextVisit: String = "Not Scheduled",
    val avatarUrl: String? = null,
    val registeredDeviceId: String? = null
)


// Database Schema
object Users : Table("users") {
    val email = varchar("email", 128).uniqueIndex()
    val password = varchar("password", 128)
    val fullName = varchar("full_name", 128)
    val pregnancyWeek = integer("pregnancy_week")
    val riskLevel = varchar("risk_level", 64)
    val healthScore = integer("health_score")
    
    override val primaryKey = PrimaryKey(email)
}

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    // 1. Setup Database (SQLite Local File)
    Database.connect("jdbc:sqlite:./mamacare_db.sqlite", driver = "org.sqlite.JDBC")
    
    transaction {
        SchemaUtils.create(Users)
    }

    // 2. Setup Plugins
    install(ContentNegotiation) {
        json()
    }
    install(CallLogging)

    // 3. Define Routes
    routing {
        get("/") {
            call.respondText("MamaCare Backend is Running!")
        }

        // Signup Endpoint
        post("/signup") {
            val receivedUser = call.receive<User>()
            
            var success = false
            transaction {
                val existing = Users.select { Users.email eq receivedUser.email }.singleOrNull()
                if (existing == null) {
                    Users.insert {
                        it[email] = receivedUser.email
                        it[password] = receivedUser.password // In production, hash this!
                        it[fullName] = receivedUser.fullName
                        it[pregnancyWeek] = receivedUser.pregnancyWeek
                        it[riskLevel] = receivedUser.riskLevel
                        it[healthScore] = receivedUser.healthScore
                    }
                    success = true
                }
            }
            
            if (success) {
                call.respond(mapOf("status" to "success"))
            } else {
                call.respond(HttpStatusCode.Conflict, mapOf("status" to "error", "message" to "Email already exists"))
            }
        }

        // Login Endpoint
        post("/login") {
            val credentials = call.receive<Map<String, String>>()
            val emailStr = credentials["email"] ?: ""
            val passwordStr = credentials["password"] ?: ""

            var authenticated = false
            transaction {
                val userRow = Users.select { Users.email eq emailStr }.singleOrNull()
                if (userRow != null && userRow[Users.password] == passwordStr) {
                    authenticated = true
                }
            }

            if (authenticated) {
                call.respond(mapOf("status" to "success", "token" to "fake-jwt-token"))
            } else {
                call.respond(HttpStatusCode.Unauthorized, mapOf("status" to "error", "message" to "Invalid credentials"))
            }
        }

        // Endpoint for App Data Sync
        post("/sync") {
            val receivedUser = call.receive<User>()
            
            transaction {
                val existing = Users.select { Users.email eq receivedUser.email }.singleOrNull()
                if (existing != null) {
                    Users.update({ Users.email eq receivedUser.email }) {
                        it[password] = receivedUser.password
                        it[fullName] = receivedUser.fullName
                        it[pregnancyWeek] = receivedUser.pregnancyWeek
                        it[riskLevel] = receivedUser.riskLevel
                        it[healthScore] = receivedUser.healthScore
                    }
                } else {
                    Users.insert {
                        it[email] = receivedUser.email
                        it[password] = receivedUser.password
                        it[fullName] = receivedUser.fullName
                        it[pregnancyWeek] = receivedUser.pregnancyWeek
                        it[riskLevel] = receivedUser.riskLevel
                        it[healthScore] = receivedUser.healthScore
                    }
                }
            }
            
            call.respond(mapOf("status" to "success"))
        }

        // Endpoint for AI Chat
        post("/chat") {
            val request = call.receive<ChatRequest>()
            
            // Simulated AI Response logic (Replaces client-side logic)
            val msg = request.message.lowercase()
            val aiReply = when {
                msg.contains("folic acid") || msg.contains("vitamin") -> "Folic acid is crucial! It helps prevent neural tube defects. You should take 400mcg daily."
                msg.contains("kick") || msg.contains("movement") -> "Feeling movement is exciting! You usually start feeling 'quickening' between 16-24 weeks."
                msg.contains("pain") || msg.contains("bleeding") -> "⚠️ I'm concerned about that. Please head to the Risk Checker immediately or call your doctor."
                msg.contains("eat") || msg.contains("food") -> "Focus on iron-rich foods, calcium, and protein. Avoid unpasteurized cheese and raw seafood."
                msg.contains("hello") || msg.contains("hi") -> "Hello! I'm your MamaCare assistant. How can I help you today?"
                else -> "I've analyzed your query based on your pregnancy context: ${request.context ?: "None"}. What other details can you share?"
            }
            
            call.respond(ChatResponse(aiReply))
        }
    }
}
