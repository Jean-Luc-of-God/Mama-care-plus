package com.example.mamacarebygroupce.data

import com.example.mamacarebygroupce.domain.models.User
import com.example.mamacarebygroupce.domain.logic.PregnancyEngine
import com.example.mamacarebygroupce.db.MamaDatabase
import com.example.mamacarebygroupce.db.DatabaseDriverFactory

class MamaRepository(databaseDriverFactory: DatabaseDriverFactory) {
    private val database = MamaDatabase(databaseDriverFactory.createDriver())
    private val dbQueries = database.mamaDatabaseQueries

    fun getUser(): User? {
        return dbQueries.getUser().executeAsOneOrNull()?.let { entity ->
            User(
                fullName = entity.fullName,
                email = entity.email,
                password = entity.password,
                phoneNumber = entity.phoneNumber,
                location = entity.location,
                countryOfOrigin = entity.countryOfOrigin,
                countryOfResidence = entity.countryOfResidence,
                dueDate = entity.dueDate,
                bloodGroup = entity.bloodGroup,
                pregnancyWeek = entity.pregnancyWeek.toInt(),
                riskLevel = entity.riskLevel,
                lmpDate = entity.lmpDate,
                healthScore = entity.healthScore.toInt(),
                nextVisit = entity.nextVisit,
                avatarUrl = entity.avatarUrl,
                registeredDeviceId = entity.registeredDeviceId
            )
        }
    }

    fun verifyUser(email: String, password: String): User? {
        return dbQueries.getUserByEmail(email, password).executeAsOneOrNull()?.let { entity ->
            User(
                fullName = entity.fullName,
                email = entity.email,
                password = entity.password,
                phoneNumber = entity.phoneNumber,
                location = entity.location,
                countryOfOrigin = entity.countryOfOrigin,
                countryOfResidence = entity.countryOfResidence,
                dueDate = entity.dueDate,
                bloodGroup = entity.bloodGroup,
                pregnancyWeek = entity.pregnancyWeek.toInt(),
                riskLevel = entity.riskLevel,
                lmpDate = entity.lmpDate,
                healthScore = entity.healthScore.toInt(),
                nextVisit = entity.nextVisit,
                avatarUrl = entity.avatarUrl,
                registeredDeviceId = entity.registeredDeviceId
            )
        }
    }

    fun isEmailRegistered(email: String): Boolean {
        return dbQueries.checkEmailExists(email).executeAsOne() > 0
    }

    fun saveUser(user: User) {
        dbQueries.insertUser(
            id = 1L, // Use fixed ID to maintain a single profile
            fullName = user.fullName,
            email = user.email,
            password = user.password,
            phoneNumber = user.phoneNumber,
            location = user.location,
            countryOfOrigin = user.countryOfOrigin,
            countryOfResidence = user.countryOfResidence,
            dueDate = user.dueDate,
            bloodGroup = user.bloodGroup,
            pregnancyWeek = user.pregnancyWeek.toLong(),
            riskLevel = user.riskLevel,
            lmpDate = user.lmpDate,
            healthScore = user.healthScore.toLong(),
            nextVisit = user.nextVisit,
            avatarUrl = user.avatarUrl,
            registeredDeviceId = user.registeredDeviceId
        )
    }

    fun getANCVisits(): List<PregnancyEngine.ANCVisit> {
        return dbQueries.getVisits().executeAsList().map { entity ->
            PregnancyEngine.ANCVisit(
                week = entity.week.toInt(),
                date = entity.date,
                purpose = entity.purpose,
                expectation = entity.expectation
            )
        }
    }

    fun saveANCVisits(visits: List<PregnancyEngine.ANCVisit>) {
        dbQueries.transaction {
            dbQueries.clearVisits()
            visits.forEach { visit ->
                dbQueries.insertVisit(
                    week = visit.week.toLong(),
                    date = visit.date,
                    purpose = visit.purpose,
                    expectation = visit.expectation,
                    isCompleted = 0L // 0 for false
                )
            }
        }
    }

    fun clearData() {
        dbQueries.transaction {
            dbQueries.clearUser()
            dbQueries.clearVisits()
            dbQueries.clearVisitNotes()
        }
    }

    fun getVisitNote(visitId: String): String {
        return dbQueries.getVisitNote(visitId).executeAsOneOrNull() ?: ""
    }

    fun saveVisitNote(visitId: String, note: String) {
        dbQueries.insertVisitNote(visitId, note)
    }
}
