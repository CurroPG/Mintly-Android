package com.example.mintly_kotlin.features.collection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mintly_kotlin.data.CollectionItem
import com.example.mintly_kotlin.data.CollectionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject
import com.example.mintly_kotlin.data.Card
import com.example.mintly_kotlin.data.CardCondition

data class CollectionScreenState (
    val text: String = "",
    val items: List<CollectionItem> = emptyList(),
    val totalAmount: Double = 0.0,
    val isLoading: Boolean = false,
    val isOffline: Boolean = false,
    val canLoadMore: Boolean = true
)

@HiltViewModel
class CollectionViewModel @Inject constructor(private val repository: CollectionRepository) : ViewModel() {
    private val _state = MutableStateFlow(CollectionScreenState())
    val state: StateFlow<CollectionScreenState>
        get() = _state.asStateFlow()

    private var allItems: List<CollectionItem> = emptyList()
    private var nextPage = 1

    init {
        viewModelScope.launch {
            repository.observeCollection().collect { items ->
                allItems = items
                _state.value = buildState(_state.value.text)
            }
        }
        loadNextPage()
    }

    fun loadNextPage() {
        if (_state.value.isLoading || !_state.value.canLoadMore) return

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, isOffline = false)
            try {
                val hasMore = if (nextPage == 1) repository.refresh() else repository.loadPage(nextPage)
                nextPage++
                _state.value = _state.value.copy(canLoadMore = hasMore)
            } catch (e: IOException) {
                _state.value = _state.value.copy(isOffline = true)
            } finally {
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }

    private fun buildState(text: String): CollectionScreenState {
        val items = allItems
            .filter { it.card.name.contains(text, ignoreCase = true) }
            .sortedByDescending { it.card.price ?: -1.0 }
        return _state.value.copy(
            text = text,
            items = items,
            totalAmount = allItems.sumOf { (it.card.price ?: 0.0) * it.quantity }
        )
    }

    fun changeText(newText: String) {
        _state.value = buildState(newText)
    }

    fun addCard(card: Card, quantity: Int, condition: String) {
        viewModelScope.launch {
            repository.addCard(card, quantity, condition)
        }
    }

    fun updateItem(item: CollectionItem, quantity: Int, condition: String) {
        viewModelScope.launch {
            repository.updateItem(item.localId, quantity, condition)
        }
    }

    fun removeItem(item: CollectionItem) {
        viewModelScope.launch {
            repository.removeItem(item.localId)
        }
    }

    fun changeQuantity(item: CollectionItem, delta: Int) {
        val newQuantity = item.quantity + delta
        if (newQuantity < 1) return
        updateItem(item, newQuantity, item.condition)
    }

    fun changeCondition(item: CollectionItem) {
        val taken = allItems
            .filter { it.card.id == item.card.id && it.localId != item.localId }
            .map { it.condition }
        val current = CardCondition.entries.indexOfFirst { it.name == item.condition }
        val next = (1..CardCondition.entries.size)
            .map { CardCondition.entries[(current + it) % CardCondition.entries.size] }
            .firstOrNull { it.name !in taken } ?: return
        updateItem(item, item.quantity, next.name)
    }
}
