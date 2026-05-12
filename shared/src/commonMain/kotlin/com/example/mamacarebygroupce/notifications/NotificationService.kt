package com.example.mamacarebygroupce.notifications

import com.example.mamacarebygroupce.domain.logic.PregnancyEngine

interface NotificationService {
    fun scheduleANCNotifications(visits: List<PregnancyEngine.ANCVisit>)
    fun scheduleRiskFollowUp()
}
