package com.example.mintly_kotlin.features.home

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

data class HomeScreenState (
    val collection: List<CollectionItem> = emptyList(),
    val isLoading: Boolean = false,
    val isOffline: Boolean = false,
    val canLoadMore: Boolean = true
)

@HiltViewModel
class HomeViewModel @Inject constructor(private val repository: CollectionRepository) : ViewModel() {
    private val _state = MutableStateFlow(HomeScreenState())
    val state: StateFlow<HomeScreenState>
        get() = _state.asStateFlow()

    private var nextPage = 1

    init {
        viewModelScope.launch {
            repository.observeCollection().collect { items ->
                _state.value = _state.value.copy(collection = items)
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
}
