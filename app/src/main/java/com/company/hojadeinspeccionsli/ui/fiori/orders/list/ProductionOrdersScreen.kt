package com.company.hojadeinspeccionsli.ui.fiori.orders.list

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.company.hojadeinspeccionsli.ui.fiori.orders.util.statusTag
import com.sap.cloud.android.odata.container.OrdenProduccionType
import com.sap.cloud.mobile.fiori.compose.listpicker.model.ListPickerItem
import com.sap.cloud.mobile.fiori.compose.objectcell.model.FioriObjectCellData
import com.sap.cloud.mobile.fiori.compose.objectcell.ui.FioriObjectCellList
import com.sap.cloud.mobile.fiori.compose.sort.model.*
import com.sap.cloud.mobile.fiori.compose.sort.ui.FioriFilterFeedbackBar
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductionOrdersScreen(
    viewModel: OrdersViewModel,
    state: OrdersUiState,
    onOrderClick: (orderNumber: String) -> Unit
) {
    var isSearching by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    // Memoizar los pickers para evitar recrearlos
    val plantPicker = remember(state.filter.plant) {
        FioriListPickerFilterUiState(
            id = "plant",
            filterCriteria = mutableListOf(0),
            draftFilterCriteria = mutableListOf(0),
            initialDisplayValue = state.filter.plant,
            config = FioriListPickerFilterConfig.Builder()
                .setPickerTitle("Plant")
                .setIsSingleSelect(true)
                .setListPickerItems(listOf(lp("8010", 0), lp("8020", 1), lp("8030", 2)))
                .build()
        )
    }

    val sliPicker = remember(state.filter.sli) {
        FioriListPickerFilterUiState(
            id = "sli",
            filterCriteria = mutableListOf(0),
            draftFilterCriteria = mutableListOf(0),
            initialDisplayValue = state.filter.sli,
            config = FioriListPickerFilterConfig.Builder()
                .setPickerTitle("SLI")
                .setIsSingleSelect(true)
                .setListPickerItems(listOf(lp("SLI 1", 0), lp("SLI 2", 1), lp("SLI 3", 2)))
                .build()
        )
    }

    val statusPicker = remember(state.filter.statusQuick) {
        FioriListPickerFilterUiState(
            id = "status",
            filterCriteria = mutableListOf(0),
            draftFilterCriteria = mutableListOf(0),
            initialDisplayValue = state.filter.statusQuick,
            config = FioriListPickerFilterConfig.Builder()
                .setPickerTitle("Status")
                .setIsSingleSelect(true)
                .setListPickerItems(
                    listOf(lp("Deviation", 0), lp("All", 1), lp("Open", 2), lp("Closed", 3))
                )
                .build()
        )
    }

    val fastFilterChips = remember(plantPicker, sliPicker, statusPicker) {
        mutableStateListOf(
            FioriFilterChipData(
                id = 0, text = "Plant",
                fastFilterList = listOf(plantPicker), alwaysExist = true,
                isSelected = plantPicker.isActive(),
                overrideText = { "Plant: ${plantPicker.displayValue}" }
            ),
            FioriFilterChipData(
                id = 1, text = "SLI",
                fastFilterList = listOf(sliPicker), alwaysExist = true,
                isSelected = sliPicker.isActive(),
                overrideText = { sliPicker.displayValue }
            ),
            FioriFilterChipData(
                id = 2, text = "Status",
                fastFilterList = listOf(statusPicker), alwaysExist = true,
                isSelected = statusPicker.isActive(),
                overrideText = { "Status: ${statusPicker.displayValue}" }
            )
        )
    }

    val filterValue = remember { FioriFilterChipValue(fastFilterChips) }

    Scaffold(
        topBar = {
            if (isSearching) {
                TopAppBar(
                    title = {
                        TextField(
                            value = searchQuery,
                            onValueChange = { newValue ->
                                searchQuery = newValue
                            },
                            placeholder = { Text("Search production order") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 8.dp),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                unfocusedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                                unfocusedIndicatorColor = MaterialTheme.colorScheme.outline
                            ),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    if (searchQuery.isNotBlank()) {
                                        viewModel.searchOrderByNumber(searchQuery)
                                    }
                                }
                            )
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            isSearching = false
                            searchQuery = ""
                            viewModel.resetSearch()
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Close search")
                        }
                    }
                )
            } else {
                TopAppBar(
                    title = { Text("Production Orders") },
                    actions = {
                        IconButton(onClick = { isSearching = true }) {
                            Icon(Icons.Default.Search, contentDescription = "Search Production Order")
                        }
                    }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            if (!isSearching) {
                FioriFilterFeedbackBar(
                    value = filterValue,
                    singleRow = true,
                    onApply = {
                        viewModel.onApplyFilters(
                            plantPicker.displayValue,
                            sliPicker.displayValue,
                            statusPicker.displayValue
                        )
                    }
                )
                Spacer(Modifier.height(8.dp))
            }

            // ---------------------------
            // Lista
            // ---------------------------
            if (state.isLoading && state.orders.isEmpty()) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            val cells = remember(state.orders) {
                state.orders.map { it.toObjectCell() }.toMutableStateList()
            }

            if (state.error != null && state.orders.isEmpty()) {
                Text(
                    text = state.error,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                FioriObjectCellList(
                    cellList = cells,
                    loadMore = { viewModel.onLoadMore() },
                    onClick = { index, _ ->
                        onOrderClick(state.orders[index].productionOrder)
                    }
                )
            }
        }
    }
}

private fun lp(text: String, id: Int): ListPickerItem =
    ListPickerItem(item = { Text(text) }, contentDescription = text, id = id)

private fun OrdenProduccionType.toObjectCell(): FioriObjectCellData =
    FioriObjectCellData.Builder()
        .setHeadline(productionOrder)
        .setSubheadline(product)
        .setFootnote(plannedStartDate.toString())
        .setTags(statuses.map { statusTag(it.shortName) })
        .build()