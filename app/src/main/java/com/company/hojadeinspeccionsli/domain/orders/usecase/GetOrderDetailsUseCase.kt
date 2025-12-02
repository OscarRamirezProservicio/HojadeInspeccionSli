package com.company.hojadeinspeccionsli.domain.orders.usecase

import com.company.hojadeinspeccionsli.domain.orders.model.ProductionOrder
import com.company.hojadeinspeccionsli.domain.orders.repository.OrdersRepository
import com.sap.cloud.android.odata.container.OrdenProduccionType

class GetOrderDetailsUseCase(private val repo: OrdersRepository) {
    suspend operator fun invoke(number: String): OrdenProduccionType? =
        repo.getOrderByNumber(number)
}
