package com.company.hojadeinspeccionsli.ui.fiori.orders.detail

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.Icons
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.company.hojadeinspeccionsli.ui.fiori.orders.util.statusTag
import com.sap.cloud.mobile.fiori.compose.avatar.model.FioriAvatarData
import com.sap.cloud.mobile.fiori.compose.common.FioriDivider
import com.sap.cloud.mobile.fiori.compose.keyvaluecell.model.FioriKeyValueCellContent
import com.sap.cloud.mobile.fiori.compose.keyvaluecell.ui.FioriKeyValueCell
import com.sap.cloud.mobile.fiori.compose.listpicker.model.ListPickerData
import com.sap.cloud.mobile.fiori.compose.listpicker.ui.ListPicker
import com.sap.cloud.mobile.fiori.compose.objectheader.model.FioriObjectHeaderData
import com.sap.cloud.mobile.fiori.compose.objectheader.model.FioriObjectHeaderLabelItemData
import com.sap.cloud.mobile.fiori.compose.objectheader.ui.FioriObjectHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductionOrderDetailScreen(
    state: OrderDetailUiState,
    onBack: () -> Unit,
    onContinue: () -> Unit,
    onTeamSelected: (String) -> Unit,
    onShiftSelected: (String) -> Unit
) {
    val continueEnabled by remember(state.order, state.team, state.shift, state.isLoading) {
        derivedStateOf {
            state.order != null &&
                    state.team.isNotBlank() &&
                    state.shift.isNotBlank() &&
                    !state.isLoading
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inspection sheet - Production Order Information") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .navigationBarsPadding()
                ) {
                    Button(
                        onClick = onContinue,
                        enabled = continueEnabled,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF0A6ED1) ,                // activo / enabled
                            contentColor = Color.White,
                            disabledContainerColor = Color(0xFF0A6ED1) .copy(alpha = 0.38f),
                            disabledContentColor = Color.White.copy(alpha = 0.38f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Continue")
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            if (state.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            state.order?.let { order ->
                val header = FioriObjectHeaderData(
                    title = order.productionOrder,
                    detailImage = FioriAvatarData(text = "🏭"),
                    subtitle = order.product,
                    tags = order.statuses.map { statusTag(it.shortName) },
                    labelItems = listOf(
                        //FioriObjectHeaderLabelItemData(order.machineName),
                        FioriObjectHeaderLabelItemData("SO ${order.salesOrder}"),
                        FioriObjectHeaderLabelItemData(order.plannedStartDate.toString())
                    ),
                    //description = order.clients
                )
                FioriObjectHeader(primaryPage = header)

                FioriDivider()

                FioriKeyValueCell(
                    content = FioriKeyValueCellContent(
                        key = "Change Number",
                        value = order.changeNumber
                    )
                )

                Spacer(Modifier.height(8.dp))

                // Team (1-2)
                val items = List(2) { "Equipo $it" }

                ListPicker(
                    stringItems = items,
                    data = ListPickerData(
                        label = "Team*",
                        hint = "Select a Team",
                        pickerTitle = "Select a Team",
                        displayValue = state.team,            // usa el estado global
                        isSingleSelect = true,
                        autoSaveSelection = true,
                        isRequired = true
                    ),
                    onSelectionUpdated = { sel ->
                        val value = sel.firstOrNull()?.let(items::get).orEmpty()
                        onTeamSelected(value)
                    }
                )
                Spacer(Modifier.height(8.dp))

                // Shift (1-3)
                val turn = List(3) { "Turno $it" }

                ListPicker(
                    stringItems = turn,
                    data = ListPickerData(
                        label = "Shift*",
                        hint = "Select a shift",
                        pickerTitle = "Select a shift",
                        displayValue = state.shift,           // usa el estado global
                        isSingleSelect = true,
                        autoSaveSelection = true,             // ponlo también aquí para consistencia
                        isRequired = true
                    ),
                    onSelectionUpdated = { sel ->
                        val value = sel.firstOrNull()?.let(turn::get).orEmpty()
                        onShiftSelected(value)                // <-- ACTUALIZA state.shift
                    }
                )
            }

            state.error?.let {
                Spacer(Modifier.height(8.dp))
                Text(text = it, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

