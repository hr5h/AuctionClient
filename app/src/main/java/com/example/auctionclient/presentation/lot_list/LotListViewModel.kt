package com.example.auctionclient.presentation.lot_list

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.auctionclient.data.repo.LotListRepository
import com.example.auctionclient.domain.Assistant
import com.example.auctionclient.domain.Lot
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LotListViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val lotListRepository: LotListRepository
) : ViewModel() {

    private val _lotListState: MutableStateFlow<LotListState> = MutableStateFlow(LotListState())
    val lotListState: StateFlow<LotListState> = _lotListState.asStateFlow()

    private val _lotState: MutableStateFlow<LotState> = MutableStateFlow(LotState())
    val lotState: StateFlow<LotState> = _lotState.asStateFlow()

    val lots = mutableStateListOf<Lot>()

    init {
        viewModelScope.launch {
            getLots()
        }
    }

    fun showDialogLot(isShow: Boolean) {
        _lotListState.update { it.copy(showDialogLot = isShow) }
    }

    fun changeTitle(value: String) {
        _lotState.update { it.copy(title = value) }
    }

    fun changeDescription(value: String) {
        _lotState.update { it.copy(description = value) }
    }

    fun changeImageUrl(value: String) {
        _lotState.update { it.copy(imageUrl = value) }
    }

    fun changeStartPrice(value: String) {
        _lotState.update { it.copy(startPrice = value.toFloat()) }
    }

    fun changeEndTime(value: String) {
        _lotState.update { it.copy(endTime = value.toFloat()) }
    }

    fun changeRequest(value: String) {
        _lotState.update { it.copy(request = value) }
    }

    private fun changeGeneratedLot(value: Assistant.GeneratedLot) {
        _lotState.update { it.copy(generatedLot = value) }
    }

    fun changeLotList(value: String) {
        _lotListState.update { it.copy(selectedList = value) }
        when(value) {
            "Все лоты" -> {
                viewModelScope.launch {
                    getSearchingLots()
                    changeShowSearch(true)
                }
            }
            "Выигранные лоты" -> {
                viewModelScope.launch {
                    getWinningLots()
                    changeShowSearch(false)
                }
            }
        }
    }

    fun changeQuery(value: String) {
        _lotListState.update { it.copy(query = value) }
    }

    private fun changeShowSearch(value: Boolean) {
        _lotListState.update { it.copy(showSearch = value) }
    }

    fun submitLot() {
        if (_lotState.value.title != "" &&
            _lotState.value.description != "" &&
            _lotState.value.imageUrl != "" &&
            _lotState.value.startPrice > 0f &&
            _lotState.value.endTime > 0f
        ) {
            viewModelScope.launch {
                lotListRepository.createLot(
                    _lotState.value.title,
                    _lotState.value.description,
                    _lotState.value.imageUrl,
                    _lotState.value.startPrice
                )
                _lotState.update { LotState() }
                showDialogLot(false)
                launch(Dispatchers.Main) {
                    Toast.makeText(context, "Лот добавлен", Toast.LENGTH_SHORT).show()
                }
                getSearchingLots()
            }
        } else {
            Toast.makeText(context, "Лот не добавлен", Toast.LENGTH_SHORT).show()
        }
    }

    suspend fun getLots() {
        lots.clear()
        lots.addAll(lotListRepository.getLots())
    }

    fun getSearchingLots() {
        viewModelScope.launch {
            lots.clear()
            val query = lotListState.value.query
            if(query.isEmpty()) {
                lots.addAll(lotListRepository.getLots())
            } else {
                lots.addAll(lotListRepository.getSearchingLots(query))
            }
        }
    }

    private suspend fun getWinningLots() {
        lots.clear()
        lots.addAll(lotListRepository.getWinningLots())
    }

    fun generateLot() {
        viewModelScope.launch {
            val result = lotListRepository.generateLot(_lotState.value.request)
            when {
                result is Assistant.GeneratedLot -> changeGeneratedLot(result)
            }
        }
    }

    fun changeGenerateLot() {
        viewModelScope.launch {
            val generatedLot = _lotState.value.generatedLot ?: return@launch
            val result = lotListRepository.changeGenerateLot(_lotState.value.request, generatedLot)
            when {
                result is Assistant.GeneratedLot -> changeGeneratedLot(result)
            }
        }
    }

    fun clearRequest() {
        viewModelScope.launch {
            _lotState.update { LotState() }
        }
    }

    fun submitGenerateLot() {
        if (_lotState.value.generatedLot != null &&
            _lotState.value.generatedLot!!.title != "" &&
            _lotState.value.generatedLot!!.description != "" &&
            _lotState.value.generatedLot!!.imageUrl != "" &&
            _lotState.value.generatedLot!!.startPrice > 0f
        ) {
            viewModelScope.launch {
                lotListRepository.createLot(
                    _lotState.value.generatedLot!!.title,
                    _lotState.value.generatedLot!!.description.substring(0, 250) + "...",
                    _lotState.value.generatedLot!!.imageUrl,
                    _lotState.value.generatedLot!!.startPrice
                )
                _lotState.update { LotState() }
                showDialogLot(false)
                launch(Dispatchers.Main) {
                    Toast.makeText(context, "Лот добавлен", Toast.LENGTH_SHORT).show()
                }
                getSearchingLots()
            }
        } else {
            Toast.makeText(context, "Лот не добавлен", Toast.LENGTH_SHORT).show()
        }
    }
}