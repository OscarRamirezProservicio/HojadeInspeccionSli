package com.company.hojadeinspeccionsli.ui.fiori.orders.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.company.hojadeinspeccionsli.domain.orders.usecase.GetOrderDetailsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class OrderDetailViewModel(
    private val orderNumber: String,
    private val getOrderDetails: GetOrderDetailsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderDetailUiState(isLoading = true))
    val uiState: StateFlow<OrderDetailUiState> = _uiState

    init { load() }

    private fun load() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            runCatching { getOrderDetails(orderNumber) }
                .onSuccess { order ->
                    _uiState.value = _uiState.value.copy(isLoading = false, order = order)
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
                }
        }
    }

    fun onTeamSelected(value: String) {
        _uiState.value = _uiState.value.copy(team = value)
    }

    fun onShiftSelected(value: String) {
        _uiState.value = _uiState.value.copy(shift = value)
    }
}

@Suppress("UNCHECKED_CAST")
class OrderDetailViewModelFactory(
    private val orderNumber: String,
    private val getOrderDetails: GetOrderDetailsUseCase
) : ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        return OrderDetailViewModel(orderNumber, getOrderDetails) as T
    }
}
