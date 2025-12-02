package com.company.hojadeinspeccionsli.ui.odata.screens.ordenproducciontype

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
import com.sap.cloud.android.odata.container.OrdenProduccionType

val OrdenProduccionTypeEntityDetailScreen: @Composable (
    onNavigateProperty: (EntityValue, Property, IEntityOperationType) -> Unit,
    navigateUp: (() -> Unit)?,
    viewModel: ODataViewModel<EntityValue>,
    isExpandedScreen: Boolean
) -> Unit = { _, navigateUp, odataViewModel, isExpandedScreen ->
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
                                key = OrdenProduccionType.manufacturingOrder.name,
                                value = entity.getOptionalValue(OrdenProduccionType.manufacturingOrder)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.productionOrder.name,
                                value = entity.getOptionalValue(OrdenProduccionType.productionOrder)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.orderDescription.name,
                                value = entity.getOptionalValue(OrdenProduccionType.orderDescription)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.orderHasLongText.name,
                                value = entity.getOptionalValue(OrdenProduccionType.orderHasLongText)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.longTextLanguageCode.name,
                                value = entity.getOptionalValue(OrdenProduccionType.longTextLanguageCode)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.isMarkedForDeletion.name,
                                value = entity.getOptionalValue(OrdenProduccionType.isMarkedForDeletion)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.isCompletelyDelivered.name,
                                value = entity.getOptionalValue(OrdenProduccionType.isCompletelyDelivered)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.creationDate.name,
                                value = entity.getOptionalValue(OrdenProduccionType.creationDate)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.creationTime.name,
                                value = entity.getOptionalValue(OrdenProduccionType.creationTime)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.createdByUser.name,
                                value = entity.getOptionalValue(OrdenProduccionType.createdByUser)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.lastChangeDate.name,
                                value = entity.getOptionalValue(OrdenProduccionType.lastChangeDate)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.lastChangeTime.name,
                                value = entity.getOptionalValue(OrdenProduccionType.lastChangeTime)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.lastChangedByUser.name,
                                value = entity.getOptionalValue(OrdenProduccionType.lastChangedByUser)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.product.name,
                                value = entity.getOptionalValue(OrdenProduccionType.product)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.storageLocation.name,
                                value = entity.getOptionalValue(OrdenProduccionType.storageLocation)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.batch.name,
                                value = entity.getOptionalValue(OrdenProduccionType.batch)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.orderType.name,
                                value = entity.getOptionalValue(OrdenProduccionType.orderType)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.orderInternalID.name,
                                value = entity.getOptionalValue(OrdenProduccionType.orderInternalID)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.referenceOrder.name,
                                value = entity.getOptionalValue(OrdenProduccionType.referenceOrder)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.leadingOrder.name,
                                value = entity.getOptionalValue(OrdenProduccionType.leadingOrder)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.superiorOrder.name,
                                value = entity.getOptionalValue(OrdenProduccionType.superiorOrder)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.currency.name,
                                value = entity.getOptionalValue(OrdenProduccionType.currency)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.productionPlant.name,
                                value = entity.getOptionalValue(OrdenProduccionType.productionPlant)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.planningPlant.name,
                                value = entity.getOptionalValue(OrdenProduccionType.planningPlant)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.mrpController.name,
                                value = entity.getOptionalValue(OrdenProduccionType.mrpController)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.productionSupervisor.name,
                                value = entity.getOptionalValue(OrdenProduccionType.productionSupervisor)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.productionSchedulingProfile.name,
                                value = entity.getOptionalValue(OrdenProduccionType.productionSchedulingProfile)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.responsiblePlannerGroup.name,
                                value = entity.getOptionalValue(OrdenProduccionType.responsiblePlannerGroup)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.productionVersion.name,
                                value = entity.getOptionalValue(OrdenProduccionType.productionVersion)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.salesOrder.name,
                                value = entity.getOptionalValue(OrdenProduccionType.salesOrder)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.salesOrderItem.name,
                                value = entity.getOptionalValue(OrdenProduccionType.salesOrderItem)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.wbsElementInternalID.name,
                                value = entity.getOptionalValue(OrdenProduccionType.wbsElementInternalID)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.reservation.name,
                                value = entity.getOptionalValue(OrdenProduccionType.reservation)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.settlementReservation.name,
                                value = entity.getOptionalValue(OrdenProduccionType.settlementReservation)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.plannedOrder.name,
                                value = entity.getOptionalValue(OrdenProduccionType.plannedOrder)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.capacityRequirement.name,
                                value = entity.getOptionalValue(OrdenProduccionType.capacityRequirement)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.inspectionLot.name,
                                value = entity.getOptionalValue(OrdenProduccionType.inspectionLot)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.changeNumber.name,
                                value = entity.getOptionalValue(OrdenProduccionType.changeNumber)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.billOfOperationsMaterial.name,
                                value = entity.getOptionalValue(OrdenProduccionType.billOfOperationsMaterial)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.billOfOperationsType.name,
                                value = entity.getOptionalValue(OrdenProduccionType.billOfOperationsType)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.billOfOperationsGroup.name,
                                value = entity.getOptionalValue(OrdenProduccionType.billOfOperationsGroup)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.billOfOperationsVariant.name,
                                value = entity.getOptionalValue(OrdenProduccionType.billOfOperationsVariant)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.booInternalVersionCounter.name,
                                value = entity.getOptionalValue(OrdenProduccionType.booInternalVersionCounter)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.billOfOperationsApplication.name,
                                value = entity.getOptionalValue(OrdenProduccionType.billOfOperationsApplication)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.billOfOperationsUsage.name,
                                value = entity.getOptionalValue(OrdenProduccionType.billOfOperationsUsage)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.billOfOperationsVersion.name,
                                value = entity.getOptionalValue(OrdenProduccionType.billOfOperationsVersion)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.booExplosionDate.name,
                                value = entity.getOptionalValue(OrdenProduccionType.booExplosionDate)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.billOfMaterialCategory.name,
                                value = entity.getOptionalValue(OrdenProduccionType.billOfMaterialCategory)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.billOfMaterialInternalID.name,
                                value = entity.getOptionalValue(OrdenProduccionType.billOfMaterialInternalID)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.billOfMaterialVariant.name,
                                value = entity.getOptionalValue(OrdenProduccionType.billOfMaterialVariant)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.billOfMaterialVariantUsage.name,
                                value = entity.getOptionalValue(OrdenProduccionType.billOfMaterialVariantUsage)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.billOfMaterialVersion.name,
                                value = entity.getOptionalValue(OrdenProduccionType.billOfMaterialVersion)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.bomExplosionDate.name,
                                value = entity.getOptionalValue(OrdenProduccionType.bomExplosionDate)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.businessArea.name,
                                value = entity.getOptionalValue(OrdenProduccionType.businessArea)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.companyCode.name,
                                value = entity.getOptionalValue(OrdenProduccionType.companyCode)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.controllingArea.name,
                                value = entity.getOptionalValue(OrdenProduccionType.controllingArea)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.profitCenter.name,
                                value = entity.getOptionalValue(OrdenProduccionType.profitCenter)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.costCenter.name,
                                value = entity.getOptionalValue(OrdenProduccionType.costCenter)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.costElement.name,
                                value = entity.getOptionalValue(OrdenProduccionType.costElement)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.costingSheet.name,
                                value = entity.getOptionalValue(OrdenProduccionType.costingSheet)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.glAccount.name,
                                value = entity.getOptionalValue(OrdenProduccionType.glAccount)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.productCostCollector.name,
                                value = entity.getOptionalValue(OrdenProduccionType.productCostCollector)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.actualCostsCostingVariant.name,
                                value = entity.getOptionalValue(OrdenProduccionType.actualCostsCostingVariant)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.plannedCostsCostingVariant.name,
                                value = entity.getOptionalValue(OrdenProduccionType.plannedCostsCostingVariant)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.controllingObjectClass.name,
                                value = entity.getOptionalValue(OrdenProduccionType.controllingObjectClass)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.functionalArea.name,
                                value = entity.getOptionalValue(OrdenProduccionType.functionalArea)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.eventBasedPostingMethod.name,
                                value = entity.getOptionalValue(OrdenProduccionType.eventBasedPostingMethod)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.plannedStartDate.name,
                                value = entity.getOptionalValue(OrdenProduccionType.plannedStartDate)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.plannedStartTime.name,
                                value = entity.getOptionalValue(OrdenProduccionType.plannedStartTime)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.plannedEndDate.name,
                                value = entity.getOptionalValue(OrdenProduccionType.plannedEndDate)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.plannedEndTime.name,
                                value = entity.getOptionalValue(OrdenProduccionType.plannedEndTime)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.plannedReleaseDate.name,
                                value = entity.getOptionalValue(OrdenProduccionType.plannedReleaseDate)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.scheduledBasicStartDate.name,
                                value = entity.getOptionalValue(OrdenProduccionType.scheduledBasicStartDate)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.scheduledBasicStartTime.name,
                                value = entity.getOptionalValue(OrdenProduccionType.scheduledBasicStartTime)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.scheduledBasicEndDate.name,
                                value = entity.getOptionalValue(OrdenProduccionType.scheduledBasicEndDate)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.scheduledBasicEndTime.name,
                                value = entity.getOptionalValue(OrdenProduccionType.scheduledBasicEndTime)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.scheduledReleaseDate.name,
                                value = entity.getOptionalValue(OrdenProduccionType.scheduledReleaseDate)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.actualStartDate.name,
                                value = entity.getOptionalValue(OrdenProduccionType.actualStartDate)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.actualStartTime.name,
                                value = entity.getOptionalValue(OrdenProduccionType.actualStartTime)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.actualEndDate.name,
                                value = entity.getOptionalValue(OrdenProduccionType.actualEndDate)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.actualReleasedDate.name,
                                value = entity.getOptionalValue(OrdenProduccionType.actualReleasedDate)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.confirmedEndDate.name,
                                value = entity.getOptionalValue(OrdenProduccionType.confirmedEndDate)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.confirmedEndTime.name,
                                value = entity.getOptionalValue(OrdenProduccionType.confirmedEndTime)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.technicalCompletionDate.name,
                                value = entity.getOptionalValue(OrdenProduccionType.technicalCompletionDate)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.actualDeliveryDate.name,
                                value = entity.getOptionalValue(OrdenProduccionType.actualDeliveryDate)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.productionUnit.name,
                                value = entity.getOptionalValue(OrdenProduccionType.productionUnit)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.orderPlannedTotalQty.name,
                                value = entity.getOptionalValue(OrdenProduccionType.orderPlannedTotalQty)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.orderPlannedScrapQty.name,
                                value = entity.getOptionalValue(OrdenProduccionType.orderPlannedScrapQty)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.orderConfirmedYieldQty.name,
                                value = entity.getOptionalValue(OrdenProduccionType.orderConfirmedYieldQty)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.orderConfirmedScrapQty.name,
                                value = entity.getOptionalValue(OrdenProduccionType.orderConfirmedScrapQty)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.orderConfirmedReworkQty.name,
                                value = entity.getOptionalValue(OrdenProduccionType.orderConfirmedReworkQty)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.expectedDeviationQuantity.name,
                                value = entity.getOptionalValue(OrdenProduccionType.expectedDeviationQuantity)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.actualDeliveredQuantity.name,
                                value = entity.getOptionalValue(OrdenProduccionType.actualDeliveredQuantity)?.toString() ?: ""
                            )
                        )

                    FioriKeyValueCell(
                        content = FioriKeyValueCellContent(
                                key = OrdenProduccionType.orderCategory.name,
                                value = entity.getOptionalValue(OrdenProduccionType.orderCategory)?.toString() ?: ""
                            )
                        )

                }
            }
        }
    }
}

