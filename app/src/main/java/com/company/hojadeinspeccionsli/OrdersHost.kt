package com.company.hojadeinspeccionsli

import androidx.compose.runtime.Composable
import com.company.hojadeinspeccionsli.ui.fiori.orders.nav.OrdersNavGraph
import com.sap.cloud.mobile.fiori.compose.theme.FioriHorizonTheme

@Composable
fun OrdersHost() {
    FioriHorizonTheme() {
        OrdersNavGraph()
    }
}
