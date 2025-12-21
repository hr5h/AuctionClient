package com.example.auctionclient.domain

import kotlinx.serialization.Serializable

@Serializable
data class AssistantResponse(
    val title: String? = null,
    val imageUrl: String? = null,
    val description: String? = null,
    val startPrice: Float? = null,
    val question: String? = null,
    val missingFields: List<String>? = null,
    val error: String? = null,
    val details: String? = null
)

fun AssistantResponse.mapToDomain(): Assistant {
    return when {
        this.title != null
                && this.imageUrl != null
                && this.description != null
                && this.startPrice != null -> Assistant.GeneratedLot(
            title = this.title,
            imageUrl = this.imageUrl,
            description = this.description,
            startPrice = this.startPrice,
        )
        this.question != null
                && this.missingFields != null -> Assistant.ClarificationQuestion(
            question = this.question,
            missingFields = this.missingFields
        )
        this.error != null -> Assistant.ErrorResponse(
            error = this.error,
            details = this.details
        )

        else -> Assistant.ErrorResponse(
            error = "parse error"
        )
    }
}