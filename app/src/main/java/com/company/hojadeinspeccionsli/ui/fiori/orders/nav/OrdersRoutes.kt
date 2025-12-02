package com.company.hojadeinspeccionsli.ui.fiori.orders.nav

object OrdersRoutes {
    const val Orders = "orders"
    const val OrderDetailWithArg = "orderDetail/{orderNumber}"

    // Graph de inspección (pasos)
    const val InspectionGraph = "inspection"
    const val InspectionStepWithArg = "inspection/step/{step}?orderNumber={orderNumber}"

    fun toOrderDetail(orderNumber: String) = "orderDetail/$orderNumber"
    fun toInspectionStep(step: Int, orderNumber: String? = null): String {
        val base = "inspection/step/$step"
        return if (orderNumber.isNullOrBlank()) base else "$base?orderNumber=$orderNumber"
    }
}
