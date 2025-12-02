package com.company.hojadeinspeccionsli.di

import com.company.hojadeinspeccionsli.data.orders.ProductionOrdersRepository
import com.company.hojadeinspeccionsli.domain.orders.repository.OrdersRepository
import com.company.hojadeinspeccionsli.domain.orders.usecase.GetOrderDetailsUseCase
import com.company.hojadeinspeccionsli.domain.orders.usecase.GetOrdersUseCase

import com.company.hojadeinspeccionsli.domain.inspection.usecase.GetInspectionStepInfoUseCase
import com.company.hojadeinspeccionsli.domain.inspection.usecase.GetInspectionTotalStepsUseCase

object OrdersGraph {

    // Órdenes
    private val ordersRepository: OrdersRepository by lazy { ProductionOrdersRepository() }
    fun provideOrdersRepository() = ordersRepository
    fun provideGetOrdersUseCase() = GetOrdersUseCase(ordersRepository)
    fun provideGetOrderDetailsUseCase() = GetOrderDetailsUseCase(ordersRepository)

    // Inspección (3ª ventana y siguientes)
    private val inspectionRepository: com.company.hojadeinspeccionsli.domain.inspection.repository.InspectionRepository by lazy { com.company.hojadeinspeccionsli.data.inspection.InspectionRepository() }
    fun provideGetInspectionStepInfoUseCase() = GetInspectionStepInfoUseCase(inspectionRepository)
    fun provideGetInspectionTotalStepsUseCase() = GetInspectionTotalStepsUseCase(inspectionRepository)
}