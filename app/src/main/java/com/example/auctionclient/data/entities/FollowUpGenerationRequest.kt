package com.example.auctionclient.data.entities

import com.example.auctionclient.domain.Assistant

data class FollowUpGenerationRequest(
    val userRequest: String,
    val sessionId: String,
    val generatedLot: Assistant.GeneratedLot? = null
)
