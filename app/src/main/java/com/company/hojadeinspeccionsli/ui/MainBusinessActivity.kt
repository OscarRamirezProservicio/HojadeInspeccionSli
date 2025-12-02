package com.company.hojadeinspeccionsli.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.company.hojadeinspeccionsli.OrdersHost // <- tu composable

class MainBusinessActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            OrdersHost()
        }
    }
}
