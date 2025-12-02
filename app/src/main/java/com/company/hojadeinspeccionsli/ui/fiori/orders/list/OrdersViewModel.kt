package com.company.hojadeinspeccionsli.ui.fiori.orders.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.company.hojadeinspeccionsli.domain.orders.model.OrdersFilter
import com.company.hojadeinspeccionsli.domain.orders.usecase.GetOrdersUseCase
import com.company.hojadeinspeccionsli.domain.orders.repository.OrdersRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class OrdersViewModel(
    private val getOrders: GetOrdersUseCase,
    private val ordersRepository: OrdersRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrdersUiState(isLoading = true))
    val uiState: StateFlow<OrdersUiState> = _uiState

    init { loadOrders(_uiState.value.filter) }

    private fun loadOrders(filter: OrdersFilter) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            runCatching { getOrders(filter) }
                .onSuccess { orders ->
                    _uiState.value = _uiState.value.copy(isLoading = false, orders = orders, filter = filter)
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
                }
        }
    }

    fun searchOrderByNumber(orderNumber: String) {
        if (orderNumber.isBlank()) {
            resetSearch()
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            runCatching { ordersRepository.getOrderByNumber(orderNumber) }
                .onSuccess { order ->
                    val orders = if (order != null) listOf(order) else emptyList()
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        orders = orders,
                        error = if (order == null) "Order not found: $orderNumber" else null
                    )
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Error searching order"
                    )
                }
        }
    }

    fun resetSearch() {
        loadOrders(_uiState.value.filter)
    }

    fun onApplyFilters(plant: String, sli: String, status: String) {
        val newFilter = _uiState.value.filter.copy(
            plant = plant, sli = sli, statusQuick = status
        )
        loadOrders(newFilter)
    }

    fun onLoadMore() {
        // Implementar cuando sea necesario
    }
}

@Suppress("UNCHECKED_CAST")
class OrdersViewModelFactory(
    private val getOrders: GetOrdersUseCase,
    private val ordersRepository: OrdersRepository
) : ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        return OrdersViewModel(getOrders, ordersRepository) as T
    }
}