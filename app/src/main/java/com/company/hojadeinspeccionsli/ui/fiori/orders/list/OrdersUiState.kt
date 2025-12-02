package com.company.hojadeinspeccionsli.ui.fiori.orders.list

import com.company.hojadeinspeccionsli.domain.orders.model.OrdersFilter
import com.sap.cloud.android.odata.container.OrdenProduccionType

data class OrdersUiState(
    val isLoading: Boolean = false,
    val orders: List<OrdenProduccionType> = emptyList(),
    val filter: OrdersFilter = OrdersFilter(),
    val error: String? = null
)
