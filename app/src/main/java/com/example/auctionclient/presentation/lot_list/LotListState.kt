package com.example.auctionclient.presentation.lot_list

data class LotListState(
    val showDialogLot: Boolean = false,
    val selectedList: String = "Все лоты",
    val query: String = "",
    val showSearch: Boolean = true
)
