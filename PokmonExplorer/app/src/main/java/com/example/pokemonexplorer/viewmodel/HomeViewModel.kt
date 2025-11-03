package com.example.pokemonexplorer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokemonexplorer.data.repository.PokemonRepository
import com.example.pokemonexplorer.domain.model.PokeType
import com.example.pokemonexplorer.domain.model.PokemonItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {

    private val repo = PokemonRepository

    data class UiState(
        val type: PokeType = PokeType.DEFAULT,
        val query: String = "",
        val items: List<PokemonItem> = emptyList(),
        val isLoading: Boolean = false,
        val canLoadMore: Boolean = true,
        val error: String? = null,
        val page: Int = 0,
        val totalCount: Int = 0
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state

    private val pageSize = 20
    private var loadingJob: Job? = null

    init {
        loadPage(0)
    }

    // Called when Pokémon type changes
    fun onTypeSelected(newType: PokeType) {
        if (newType == _state.value.type) return
        _state.update { it.copy(type = newType) }
        loadPage(0)
    }

    // Called when search query changes (debounced)
    fun onQueryChanged(q: String) {
        _state.update { it.copy(query = q) }
        loadingJob?.cancel()
        loadingJob = viewModelScope.launch {
            delay(400)
            loadPage(0)
        }
    }

    // Loads a specific page of Pokémon
    fun loadPage(page: Int) {
        loadingJob?.cancel()
        loadingJob = viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            try {
                val total = repo.listCount(
                    _state.value.type,
                    _state.value.query.ifBlank { null }
                )
                val offset = page * pageSize
                val batch = repo.loadBatch(
                    _state.value.type,
                    _state.value.query.ifBlank { null },
                    offset,
                    pageSize
                )

                _state.update {
                    it.copy(
                        items = batch,
                        isLoading = false,
                        canLoadMore = offset + pageSize < total,
                        error = null,
                        page = page,
                        totalCount = total
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Unknown error"
                    )
                }
            }
        }
    }

}
