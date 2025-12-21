package com.example.auctionclient.data.repo

import android.util.Log
import com.example.auctionclient.data.entities.FollowUpGenerationRequest
import com.example.auctionclient.data.entities.LotApi
import com.example.auctionclient.data.entities.LotGenerationRequest
import com.example.auctionclient.data.services.LotListService
import com.example.auctionclient.data.sockets.StompClient
import com.example.auctionclient.data.utils.InternetChecker
import com.example.auctionclient.domain.Assistant
import com.example.auctionclient.domain.Lot
import com.example.auctionclient.domain.mapToDomain
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import javax.inject.Inject

interface LotListRepository {

    suspend fun getLots(): List<Lot>
    suspend fun getSearchingLots(query: String): List<Lot>
    suspend fun getWinningLots(): List<Lot>
    suspend fun createLot(title: String, description: String, imageUrl: String, startPrice: Float)
    suspend fun generateLot(request: String): Assistant
    suspend fun changeGenerateLot(request: String, generatedLot: Assistant.GeneratedLot): Assistant
}

class LotListRepositoryImpl @Inject constructor(
    private val lotListService: LotListService,
    private val stompClient: StompClient,
    private val internetChecker: InternetChecker,
): LotListRepository {

    override suspend fun getLots(): List<Lot> {
        if (!internetChecker.isInternetAvailable()) return emptyList()
        return lotListService.getLots("Bearer ${stompClient.token}").map { lot ->
            lot.copy(endTime = extractTime(lot.endTime ?: ""))
        }
    }

    override suspend fun getSearchingLots(query: String): List<Lot> {
        if (!internetChecker.isInternetAvailable()) return emptyList()
        return lotListService.getSearchingLots("Bearer ${stompClient.token}", query).map { lot ->
            Log.d("MyLog", lot.toString())
            lot.copy(endTime = extractTime(lot.endTime ?: ""))
        }
    }

    override suspend fun getWinningLots(): List<Lot> {
        if (!internetChecker.isInternetAvailable()) return emptyList()
        return lotListService.getWinningLots("Bearer ${stompClient.token}").map { lot ->
            Log.d("MyLog", lot.toString())
            lot.copy(endTime = extractTime(lot.endTime ?: ""))
        }
    }

    override suspend fun createLot(title: String, description: String, imageUrl: String, startPrice: Float) {
        if (!internetChecker.isInternetAvailable()) return
        lotListService.createLot("Bearer ${stompClient.token}", LotApi(title, description, imageUrl, startPrice))
    }

    private fun extractTime(isoString: String): String {
        if(isoString == "") return ""
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
        inputFormat.timeZone = TimeZone.getTimeZone("UTC")
        val date = inputFormat.parse(isoString)

        date.time += 3 * 60 * 60 * 1000

        val outputFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        return date?.let { outputFormat.format(it) } ?: ""
    }

    override suspend fun generateLot(request: String): Assistant {
        val result = lotListService.generateLot(
            token = "Bearer ${stompClient.token}",
            sessionId = "0",
            userRequest = LotGenerationRequest(request)
        )

        return result.mapToDomain()
    }

    override suspend fun changeGenerateLot(request: String, generatedLot: Assistant.GeneratedLot): Assistant {
        val result = lotListService.changeGenerateLot(
            token = "Bearer ${stompClient.token}",
            request = FollowUpGenerationRequest(
                userRequest = request,
                sessionId = "0",
                generatedLot = generatedLot
            )
        )

        return result.mapToDomain()
    }
}