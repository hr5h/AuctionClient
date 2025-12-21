package com.example.auctionclient.domain

import kotlinx.serialization.Serializable


sealed class Assistant {

    @Serializable
    data class GeneratedLot(
        val title: String,
        val imageUrl: String,
        val description: String,
        val startPrice: Float
    ): Assistant()

    @Serializable
    data class ClarificationQuestion(
        val question: String,
        val missingFields: List<String>
    ): Assistant()

    @Serializable
    data class ErrorResponse(
        val error: String,
        val details: String? = null
    ): Assistant()
}