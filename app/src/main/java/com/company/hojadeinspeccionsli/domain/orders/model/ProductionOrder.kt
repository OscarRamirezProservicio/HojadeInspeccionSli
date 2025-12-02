package com.company.hojadeinspeccionsli.domain.orders.model

/** Entidad de dominio */
data class ProductionOrder(
    val number: String,
    val material: String,
    val date: String,
    val statuses: List<String>,
    val machineName: String,
    val salesOrder: String,
    val clients: String,
    val changeNumber: String
)

/** Filtros de la lista */
data class OrdersFilter(
    val plant: String = "8010",
    val sli: String = "SLI 1",
    val statusQuick: String = "All"
)
