package com.company.hojadeinspeccionsli.domain.orders.repository

import com.company.hojadeinspeccionsli.domain.orders.model.OrdersFilter
import com.company.hojadeinspeccionsli.domain.orders.model.ProductionOrder
import com.sap.cloud.android.odata.container.OrdenProduccionType

interface OrdersRepository {
    suspend fun getOrders(filter: OrdersFilter): List<OrdenProduccionType>
    suspend fun getOrderByNumber(number: String): OrdenProduccionType?
}
