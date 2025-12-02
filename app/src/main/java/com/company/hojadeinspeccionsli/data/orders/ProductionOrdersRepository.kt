package com.company.hojadeinspeccionsli.data.orders

import com.company.hojadeinspeccionsli.domain.orders.model.OrdersFilter
import com.company.hojadeinspeccionsli.domain.orders.repository.OrdersRepository
import com.company.hojadeinspeccionsli.service.SAPServiceManager
import com.sap.cloud.android.odata.container.OrdenProduccionType
import com.sap.cloud.android.odata.container.OrderStatusType
import com.sap.cloud.mobile.kotlin.odata.DataPath
import com.sap.cloud.mobile.kotlin.odata.DataQuery

class ProductionOrdersRepository : OrdersRepository {
    override suspend fun getOrders(filter: OrdersFilter): List<OrdenProduccionType> {
        val s = DataPath.lambda("o")
        val query = DataQuery().filter(
            OrdenProduccionType.statuses.all(
                s, s.path(OrderStatusType.statusCode).notEqual("I0045")
            )
        ).expand(OrdenProduccionType.statuses).top(5)
        val orders = SAPServiceManager.container?.getOrdenProduccion(query)?.toList()
        return orders ?: emptyList()
    }

    override suspend fun getOrderByNumber(number: String): OrdenProduccionType? {
        val query = DataQuery().expand(OrdenProduccionType.statuses)
        return SAPServiceManager.container?.getOrdenProduccionTypeWithKey(number, query)
    }

}