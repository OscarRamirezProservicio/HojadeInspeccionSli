package com.company.hojadeinspeccionsli.ui.odata.screens.hojasinspecciontype

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.company.hojadeinspeccionsli.R
import com.company.hojadeinspeccionsli.ui.odata.*
import com.company.hojadeinspeccionsli.ui.odata.screens.*
import com.company.hojadeinspeccionsli.service.SAPServiceManager
import com.company.hojadeinspeccionsli.ui.odata.data.EntityMediaResource
import com.company.hojadeinspeccionsli.ui.odata.viewmodel.*
import com.sap.cloud.mobile.fiori.compose.keyvaluecell.model.FioriKeyValueCellContent
import com.sap.cloud.mobile.fiori.compose.keyvaluecell.ui.FioriKeyValueCell
import com.sap.cloud.mobile.fiori.compose.objectheader.model.*
import com.sap.cloud.mobile.fiori.compose.objectheader.ui.FioriObjectHeader
import com.sap.cloud.mobile.kotlin.odata.EntityValue
import com.sap.cloud.mobile.kotlin.odata.Property
import com.company.hojadeinspeccionsli.ui.odata.screens.OperationScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.OperationScreenSettings
import com.company.hojadeinspeccionsli.ui.odata.screens.defaultObjectHeaderData
import com.sap.cloud.mobile.fiori.compose.theme.fioriHorizonAttributes
import com.sap.cloud.android.odata.container.HojasInspeccionType

val HojasInspeccionTypeEntityDetailScreen: @Composable (
    onNavigateProperty: (EntityValue, Property, IEntityOperationType) -> Unit,
    navigateUp: (() -> Unit)?,
    viewModel: ODataViewModel<EntityValue>,
    isExpandedScreen: Boolean
) -> Unit = { onNavigateProperty, navigateUp, odataViewModel, isExpandedScreen ->
    val viewModel = odataViewModel as EntityViewModel
    val uiState by viewModel.odataUIState.collectAsState()

    val deleteConfirm = remember {
        mutableStateOf(false)
    }

    DeleteEntityWithConfirmation(viewModel, deleteConfirm)

    OperationScreen(
        screenSettings = OperationScreenSettings(
            title = screenTitle(getEntityScreenInfo(viewModel.entityType, viewModel.entitySet), ScreenType.Details),
            actionItems = uiState.masterEntity?.let { listOf(
                ActionItem(
                    nameRes = R.string.menu_update,
                    iconRes = R.drawable.ic_sap_icon_edit,
                    overflowMode = OverflowMode.IF_NECESSARY,
                    doAction = viewModel::onEditAction
                ),
                ActionItem(
                    nameRes = R.string.menu_delete,
                    iconRes = R.drawable.ic_sap_icon_delete,
                    overflowMode = OverflowMode.IF_NECESSARY,
                    doAction = { deleteConfirm.value = true }
                ),
            )} ?: emptyList(),
            navigateUp = if (isExpandedScreen) null else navigateUp,
        ),
        modifier = Modifier,
        viewModel = viewModel
    ) {
        Column {
            val entity = uiState.masterEntity
            if (entity != null) {
                FioriObjectHeader(
                    modifier = Modifier.fillMaxWidth(),
                    primaryPage = defaultObjectHeaderData(
                        title = viewModel.getEntityTitle(entity),
                        imageUrl = EntityMediaResource.getMediaResourceUrl(
                            entity,
                            SAPServiceManager.serviceRoot
                        ),
                        imageChars = viewModel.getAvatarText(entity)
                    ),
                    statusLayout = FioriObjectHeaderStatusLayout.Inline
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 12.dp, end = 12.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = HojasInspeccionType.idInspeccion.name,
                                value = entity.getOptionalValue(HojasInspeccionType.idInspeccion)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = HojasInspeccionType.estadoFinal.name,
                                value = entity.getOptionalValue(HojasInspeccionType.estadoFinal)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = HojasInspeccionType.turno.name,
                                value = entity.getOptionalValue(HojasInspeccionType.turno)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = HojasInspeccionType.equipo.name,
                                value = entity.getOptionalValue(HojasInspeccionType.equipo)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = HojasInspeccionType.nCambio.name,
                                value = entity.getOptionalValue(HojasInspeccionType.nCambio)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = HojasInspeccionType.claroHorizontal.name,
                                value = entity.getOptionalValue(HojasInspeccionType.claroHorizontal)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = HojasInspeccionType.comentariosFinal.name,
                                value = entity.getOptionalValue(HojasInspeccionType.comentariosFinal)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = HojasInspeccionType.lastChangedBy.name,
                                value = entity.getOptionalValue(HojasInspeccionType.lastChangedBy)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = HojasInspeccionType.lastChangedOn.name,
                                value = entity.getOptionalValue(HojasInspeccionType.lastChangedOn)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = HojasInspeccionType.createdBy.name,
                                value = entity.getOptionalValue(HojasInspeccionType.createdBy)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = HojasInspeccionType.createdOn.name,
                                value = entity.getOptionalValue(HojasInspeccionType.createdOn)?.toString() ?: ""
                            )
                        )

                    TextButton(onClick = {
                        onNavigateProperty(entity, HojasInspeccionType.sapMessages, EntityOperationType.DETAIL)
                    }) {
                        Text("SAP__Messages", color = MaterialTheme.fioriHorizonAttributes.SapFioriColorT6)
                    }

                    TextButton(onClick = {
                        onNavigateProperty(entity, HojasInspeccionType.ancho, EntityOperationType.DETAIL)
                    }) {
                        Text("_Ancho", color = MaterialTheme.fioriHorizonAttributes.SapFioriColorT6)
                    }

                    TextButton(onClick = {
                        onNavigateProperty(entity, HojasInspeccionType.defecto, EntityOperationType.DETAIL)
                    }) {
                        Text("_Defecto", color = MaterialTheme.fioriHorizonAttributes.SapFioriColorT6)
                    }

                    TextButton(onClick = {
                        onNavigateProperty(entity, HojasInspeccionType.desviacion, EntityOperationType.DETAIL)
                    }) {
                        Text("_Desviacion", color = MaterialTheme.fioriHorizonAttributes.SapFioriColorT6)
                    }

                    TextButton(onClick = {
                        onNavigateProperty(entity, HojasInspeccionType.empaque, EntityOperationType.DETAIL)
                    }) {
                        Text("_Empaque", color = MaterialTheme.fioriHorizonAttributes.SapFioriColorT6)
                    }

                    TextButton(onClick = {
                        onNavigateProperty(entity, HojasInspeccionType.espesor, EntityOperationType.DETAIL)
                    }) {
                        Text("_Espesor", color = MaterialTheme.fioriHorizonAttributes.SapFioriColorT6)
                    }

                    TextButton(onClick = {
                        onNavigateProperty(entity, HojasInspeccionType.noConforme, EntityOperationType.DETAIL)
                    }) {
                        Text("_NoConforme", color = MaterialTheme.fioriHorizonAttributes.SapFioriColorT6)
                    }

                    TextButton(onClick = {
                        onNavigateProperty(entity, HojasInspeccionType.peso, EntityOperationType.DETAIL)
                    }) {
                        Text("_Peso", color = MaterialTheme.fioriHorizonAttributes.SapFioriColorT6)
                    }

                }
            }
        }
    }
}

