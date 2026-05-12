package com.example.mamacarebygroupce.data

import com.example.mamacarebygroupce.domain.models.UserSyncDto

import io.ktor.client.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import com.example.mamacarebygroupce.domain.models.User
import kotlinx.serialization.Serializable


class MamaApi {
    private val client by lazy {
        HttpClient {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    prettyPrint = true
                })
            }
        }
    }

    suspend fun syncUserProfile(user: User): String? {
        val dto = UserSyncDto(
            fullName = user.fullName,
            email = user.email,
            phoneNumber = user.phoneNumber,
            location = user.location,
            dueDate = user.dueDate,
            bloodGroup = user.bloodGroup,
            pregnancyWeek = user.pregnancyWeek,
            riskLevel = user.riskLevel
        )

        return try {
            val response: HttpResponse = client.post("http://10.0.2.2:8080/api/fhir/patient") {
                contentType(ContentType.Application.Json)
                setBody(dto)
            }
            if (response.status.isSuccess()) {
                response.bodyAsText()
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
