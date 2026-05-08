package com.example.pestcalendar.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pestcalendar.data.repository.PestRepository
import com.example.pestcalendar.model.Crop
import com.example.pestcalendar.model.Pest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PestUiState(
    val query: String = "",
    val selectedCropId: String? = null,
    val crops: List<Crop> = emptyList(),
    val pests: List<Pest> = emptyList(),
    val selectedPest: Pest? = null,
    val sources: List<String> = emptyList(),
    val isLoading: Boolean = true,
    val lastUpdated: String = "",
    val datasetVersion: String = ""
)

class PestViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PestRepository.getInstance(application)
    private data class FilterState(val query: String = "", val cropId: String? = null)

    private val filterFlow = MutableStateFlow(FilterState())
    private val _uiState = MutableStateFlow(PestUiState())
    val uiState: StateFlow<PestUiState> = _uiState.asStateFlow()

    private val cropsFlow = repository.observeCrops().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private val pestsFlow = filterFlow.flatMapLatest { filter ->
        repository.observePests(filter.query, filter.cropId)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeedData()
            val meta = repository.getDatasetMeta()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    lastUpdated = meta?.fetchedAt.orEmpty(),
                    datasetVersion = meta?.version.orEmpty()
                )
            }
        }

        viewModelScope.launch {
            cropsFlow.collect { crops ->
                _uiState.update { state ->
                    state.copy(
                        crops = crops,
                        sources = crops.flatMap { crop -> crop.pests.map { pest -> pest.sourceInfo.organization } }.distinct()
                    )
                }
            }
        }

        viewModelScope.launch {
            pestsFlow.collect { pests ->
                _uiState.update { state ->
                    val selected = state.selectedPest?.id?.let { id -> pests.firstOrNull { it.id == id } } ?: pests.firstOrNull()
                    state.copy(pests = pests, selectedPest = selected)
                }
            }
        }
    }

    fun updateQuery(query: String) {
        filterFlow.value = filterFlow.value.copy(query = query)
        _uiState.update { it.copy(query = query) }
    }

    fun updateCropFilter(cropId: String?) {
        filterFlow.value = filterFlow.value.copy(cropId = cropId)
        _uiState.update { it.copy(selectedCropId = cropId) }
    }

    fun selectPest(pestId: String) {
        _uiState.update { state -> state.copy(selectedPest = state.pests.firstOrNull { it.id == pestId }) }
    }
}
