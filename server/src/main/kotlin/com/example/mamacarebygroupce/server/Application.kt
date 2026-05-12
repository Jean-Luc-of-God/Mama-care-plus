package com.example.mamacarebygroupce.server

import com.example.mamacarebygroupce.domain.models.ChatRequest
import com.example.mamacarebygroupce.domain.models.ChatResponse
import com.example.mamacarebygroupce.domain.models.User
import com.example.mamacarebygroupce.domain.models.UserSyncDto
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.calllogging.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.statements.*
import org.jetbrains.exposed.sql.transactions.transaction

// Database Schema
object Users : Table("users") {
    val email = varchar("email", 128).uniqueIndex()
    val fullName = varchar("full_name", 128)
    val phoneNumber = varchar("phone_number", 32).default("")
    val location = varchar("location", 128).default("Unknown")
    val countryOfOrigin = varchar("country_of_origin", 128).default("Unknown")
    val countryOfResidence = varchar("country_of_residence", 128).default("Unknown")
    val dueDate = varchar("due_date", 64).default("Unknown")
    val bloodGroup = varchar("blood_group", 16).default("Unknown")
    val pregnancyWeek = integer("pregnancy_week")
    val riskLevel = varchar("risk_level", 64)
    val lmpDate = varchar("lmp_date", 64).default("")
    val healthScore = integer("health_score")
    val nextVisit = varchar("next_visit", 128).default("Not Scheduled")
    
    override val primaryKey = PrimaryKey(email)
}

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    // 1. Setup Database
    val props = java.util.Properties()
    val propFile = java.io.File("../local.properties")
    if (propFile.exists()) {
        propFile.inputStream().use { props.load(it) }
    }

    val dbUrl = System.getenv("DB_URL") ?: props.getProperty("db.url")
    val dbUser = System.getenv("DB_USER") ?: props.getProperty("db.user") ?: ""
    val dbPassword = System.getenv("DB_PASSWORD") ?: props.getProperty("db.password") ?: ""

    if (dbUrl != null) {
        println("Connecting to PostgreSQL at $dbUrl")
        Database.connect(
            url = dbUrl,
            driver = "org.postgresql.Driver",
            user = dbUser,
            password = dbPassword
        )
    } else {
        println("Connecting to local H2 database")
        Database.connect("jdbc:h2:./mamacare_db;DB_CLOSE_DELAY=-1;", driver = "org.h2.Driver")
    }
    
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

        // Endpoint for App Data Sync
        post("/sync") {
            val receivedUser = call.receive<User>()
            
            transaction {
                Users.upsert {
                    it[email] = receivedUser.email
                    it[fullName] = receivedUser.fullName
                    it[phoneNumber] = receivedUser.phoneNumber
                    it[location] = receivedUser.location
                    it[countryOfOrigin] = receivedUser.countryOfOrigin
                    it[countryOfResidence] = receivedUser.countryOfResidence
                    it[dueDate] = receivedUser.dueDate
                    it[bloodGroup] = receivedUser.bloodGroup
                    it[pregnancyWeek] = receivedUser.pregnancyWeek
                    it[riskLevel] = receivedUser.riskLevel
                    it[lmpDate] = receivedUser.lmpDate
                    it[healthScore] = receivedUser.healthScore
                    it[nextVisit] = receivedUser.nextVisit
                }
            }
            
            call.respond(mapOf("status" to "success"))
        }

        // FHIR-like endpoint for UserSyncDto
        post("/api/fhir/patient") {
            val dto = call.receive<UserSyncDto>()
            
            transaction {
                Users.upsert {
                    it[email] = dto.email
                    it[fullName] = dto.fullName
                    it[pregnancyWeek] = dto.pregnancyWeek
                    it[riskLevel] = "Unknown" // DTO doesn't have it, keep default or old
                    it[healthScore] = 100 // Default
                }
            }
            
            call.respond(mapOf("status" to "success", "fhirId" to "PAT-${dto.email.hashCode()}"))
        }

        // Endpoint for AI Chat
        post("/chat") {
            val request = call.receive<ChatRequest>()
            
            // Logic: In a real app, send 'request.message' to OpenAI/Gemini here.
            // For now, we return a smart simulated response.
            val aiReply = when {
                request.message.lowercase().contains("hello") -> "Hello! I'm your MamaCare assistant. How can I help you today?"
                request.message.lowercase().contains("week") -> "It's important to monitor your nutrition as you progress. Are you getting enough folic acid?"
                else -> "I've analyzed your query based on your pregnancy context: ${request.context}. I recommend consulting your doctor if you feel unusual pain."
            }
            
            call.respond(ChatResponse(aiReply))
        }
    }
}
