package com.example.showcase

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Showcase-only ViewModel.
 */
class MainViewModel : ViewModel() {

    // ----------------------------
    // UI State model
    // ----------------------------
    sealed class UiState {
        object Idle : UiState()
        object Loading : UiState()
        data class Loaded(val items: List<Item>, val sort: SortInfo) : UiState()
        data class Error(val message: String) : UiState()
    }

    data class Item(
        val id: String,
        val title: String,
        val score: Double
    )

    enum class SortColumn { TITLE, SCORE }

    data class SortInfo(val column: SortColumn, val ascending: Boolean)

    // ----------------------------
    // Backing state
    // ----------------------------
    private val _uiState = MutableLiveData<UiState>(UiState.Idle)
    val uiState: LiveData<UiState> = _uiState

    private val _infoMessage = MutableLiveData<String?>()
    val infoMessage: LiveData<String?> = _infoMessage

    private var sortInfo = SortInfo(SortColumn.SCORE, ascending = false)
    private var cachedItems: List<Item> = emptyList()

    private val _filterValue = MutableLiveData<Int>(0)
    val filterValue: LiveData<Int> = _filterValue

    fun setFilterValue(v: Int) {
        _filterValue.value = v
        applySortAndPublish()
    }

    // ----------------------------
    // Public actions
    // ----------------------------
    fun initialize() {
        if (_uiState.value !is UiState.Idle) return
        refresh()
    }

    fun refresh() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            try {
                delay(150)

                cachedItems = listOf(
                    Item(id = "a1", title = "Item A", score = 4.6),
                    Item(id = "b2", title = "Item B", score = 3.9),
                    Item(id = "c3", title = "Item C", score = 4.2)
                )

                applySortAndPublish()
                postInfo("Data refreshed")
            } catch (t: Throwable) {
                _uiState.value = UiState.Error("Unable to load data")
            }
        }
    }

    fun toggleSort(column: SortColumn) {
        val newAscending = if (sortInfo.column == column) !sortInfo.ascending else true
        sortInfo = SortInfo(column, newAscending)
        applySortAndPublish()
        postInfo("Sort updated")
    }

    fun onItemAction(itemId: String) {
        // Showcase: one-shot action handler
        postInfo("Action received for $itemId")
    }

    fun consumeInfoMessage() {
        _infoMessage.value = null
    }

    // ----------------------------
    // Internal helpers
    // ----------------------------
    private fun applySortAndPublish() {
        val filtered = cachedItems.filter { it.title.isNotBlank() } // placeholder filter logic

        val sorted = when (sortInfo.column) {
            SortColumn.TITLE ->
                if (sortInfo.ascending) filtered.sortedBy { it.title }
                else filtered.sortedByDescending { it.title }

            SortColumn.SCORE ->
                if (sortInfo.ascending) filtered.sortedBy { it.score }
                else filtered.sortedByDescending { it.score }
        }

        _uiState.value = UiState.Loaded(sorted, sortInfo)
    }

    private fun postInfo(msg: String) {
        _infoMessage.value = msg
    }
}
