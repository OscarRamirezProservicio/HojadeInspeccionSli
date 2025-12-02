package com.company.hojadeinspeccionsli.ui.fiori.orders.detail

import com.sap.cloud.android.odata.container.OrdenProduccionType

data class OrderDetailUiState(
    val isLoading: Boolean = true,
    val order: OrdenProduccionType? = null,
    val team: String = "",
    val shift: String = "",
    val error: String? = null
)
