package com.example.auctionclient.data.services

import com.example.auctionclient.data.entities.FollowUpGenerationRequest
import com.example.auctionclient.data.entities.LotApi
import com.example.auctionclient.data.entities.LotGenerationRequest
import com.example.auctionclient.domain.AssistantResponse
import com.example.auctionclient.domain.Lot
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

interface LotListService {

    @GET("lots/")
    suspend fun getLots(@Header("Authorization") token: String): List<Lot>

    @GET("lots/search")
    suspend fun getSearchingLots(@Header("Authorization") token: String, @Query("query") query: String): List<Lot>

    @GET("lots/me")
    suspend fun getWinningLots(@Header("Authorization") token: String): List<Lot>

    @POST("lots/")
    suspend fun createLot(@Header("Authorization") token: String, @Body lotApi: LotApi)

    @POST("assistant/generate")
    suspend fun generateLot(
        @Header("Authorization") token: String,
        @Header("X-Session-Id") sessionId: String = "0",
        @Body userRequest: LotGenerationRequest,
    ): AssistantResponse

    @POST("assistant/generate/follow-up")
    suspend fun changeGenerateLot(
        @Header("Authorization") token: String,
        @Body request: FollowUpGenerationRequest,
    ): AssistantResponse
}