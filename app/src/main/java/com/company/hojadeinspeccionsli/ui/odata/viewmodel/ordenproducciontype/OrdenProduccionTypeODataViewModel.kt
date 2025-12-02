package com.company.hojadeinspeccionsli.ui.odata.viewmodel.ordenproducciontype

import android.app.Application
import com.company.hojadeinspeccionsli.ui.odata.viewmodel.EntityViewModel
import com.company.hojadeinspeccionsli.ui.odata.screens.FieldUIState
import com.sap.cloud.android.odata.container.ContainerMetadata
import com.sap.cloud.mobile.kotlin.odata.EntityValue
import com.sap.cloud.mobile.kotlin.odata.Property
import com.sap.cloud.mobile.kotlin.odata.StructureBase

import com.sap.cloud.android.odata.container.OrdenProduccionType

class OrdenProduccionTypeODataViewModel(
    application: Application,
    orderByProperty: Property?,
    parent: EntityValue? = null,
    navigationPropertyName: String? = null,
) : EntityViewModel(
    application,
    ContainerMetadata.EntityTypes.ordenProduccionType,
    ContainerMetadata.EntitySets.ordenProduccion,
    orderByProperty,
    parent,
    navigationPropertyName
) {
    override fun populateFiledStates(masterEntity: StructureBase, isEdit: Boolean): List<FieldUIState> {
        val list = mutableListOf<FieldUIState>()
        list.add(FieldUIState(
            property = OrdenProduccionType.productionOrder,
            value = masterEntity.getOptionalValue(OrdenProduccionType.productionOrder)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.orderDescription,
            value = masterEntity.getOptionalValue(OrdenProduccionType.orderDescription)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.orderHasLongText,
            value = masterEntity.getOptionalValue(OrdenProduccionType.orderHasLongText)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.longTextLanguageCode,
            value = masterEntity.getOptionalValue(OrdenProduccionType.longTextLanguageCode)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.isMarkedForDeletion,
            value = masterEntity.getOptionalValue(OrdenProduccionType.isMarkedForDeletion)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.isCompletelyDelivered,
            value = masterEntity.getOptionalValue(OrdenProduccionType.isCompletelyDelivered)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.creationDate,
            value = masterEntity.getOptionalValue(OrdenProduccionType.creationDate)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.creationTime,
            value = masterEntity.getOptionalValue(OrdenProduccionType.creationTime)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.createdByUser,
            value = masterEntity.getOptionalValue(OrdenProduccionType.createdByUser)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.lastChangeDate,
            value = masterEntity.getOptionalValue(OrdenProduccionType.lastChangeDate)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.lastChangeTime,
            value = masterEntity.getOptionalValue(OrdenProduccionType.lastChangeTime)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.lastChangedByUser,
            value = masterEntity.getOptionalValue(OrdenProduccionType.lastChangedByUser)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.product,
            value = masterEntity.getOptionalValue(OrdenProduccionType.product)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.storageLocation,
            value = masterEntity.getOptionalValue(OrdenProduccionType.storageLocation)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.batch,
            value = masterEntity.getOptionalValue(OrdenProduccionType.batch)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.orderType,
            value = masterEntity.getOptionalValue(OrdenProduccionType.orderType)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.orderInternalID,
            value = masterEntity.getOptionalValue(OrdenProduccionType.orderInternalID)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.referenceOrder,
            value = masterEntity.getOptionalValue(OrdenProduccionType.referenceOrder)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.leadingOrder,
            value = masterEntity.getOptionalValue(OrdenProduccionType.leadingOrder)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.superiorOrder,
            value = masterEntity.getOptionalValue(OrdenProduccionType.superiorOrder)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.currency,
            value = masterEntity.getOptionalValue(OrdenProduccionType.currency)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.productionPlant,
            value = masterEntity.getOptionalValue(OrdenProduccionType.productionPlant)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.planningPlant,
            value = masterEntity.getOptionalValue(OrdenProduccionType.planningPlant)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.mrpController,
            value = masterEntity.getOptionalValue(OrdenProduccionType.mrpController)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.productionSupervisor,
            value = masterEntity.getOptionalValue(OrdenProduccionType.productionSupervisor)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.productionSchedulingProfile,
            value = masterEntity.getOptionalValue(OrdenProduccionType.productionSchedulingProfile)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.responsiblePlannerGroup,
            value = masterEntity.getOptionalValue(OrdenProduccionType.responsiblePlannerGroup)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.productionVersion,
            value = masterEntity.getOptionalValue(OrdenProduccionType.productionVersion)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.salesOrder,
            value = masterEntity.getOptionalValue(OrdenProduccionType.salesOrder)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.salesOrderItem,
            value = masterEntity.getOptionalValue(OrdenProduccionType.salesOrderItem)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.wbsElementInternalID,
            value = masterEntity.getOptionalValue(OrdenProduccionType.wbsElementInternalID)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.reservation,
            value = masterEntity.getOptionalValue(OrdenProduccionType.reservation)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.settlementReservation,
            value = masterEntity.getOptionalValue(OrdenProduccionType.settlementReservation)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.plannedOrder,
            value = masterEntity.getOptionalValue(OrdenProduccionType.plannedOrder)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.capacityRequirement,
            value = masterEntity.getOptionalValue(OrdenProduccionType.capacityRequirement)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.inspectionLot,
            value = masterEntity.getOptionalValue(OrdenProduccionType.inspectionLot)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.changeNumber,
            value = masterEntity.getOptionalValue(OrdenProduccionType.changeNumber)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.billOfOperationsMaterial,
            value = masterEntity.getOptionalValue(OrdenProduccionType.billOfOperationsMaterial)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.billOfOperationsType,
            value = masterEntity.getOptionalValue(OrdenProduccionType.billOfOperationsType)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.billOfOperationsGroup,
            value = masterEntity.getOptionalValue(OrdenProduccionType.billOfOperationsGroup)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.billOfOperationsVariant,
            value = masterEntity.getOptionalValue(OrdenProduccionType.billOfOperationsVariant)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.booInternalVersionCounter,
            value = masterEntity.getOptionalValue(OrdenProduccionType.booInternalVersionCounter)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.billOfOperationsApplication,
            value = masterEntity.getOptionalValue(OrdenProduccionType.billOfOperationsApplication)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.billOfOperationsUsage,
            value = masterEntity.getOptionalValue(OrdenProduccionType.billOfOperationsUsage)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.billOfOperationsVersion,
            value = masterEntity.getOptionalValue(OrdenProduccionType.billOfOperationsVersion)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.booExplosionDate,
            value = masterEntity.getOptionalValue(OrdenProduccionType.booExplosionDate)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.billOfMaterialCategory,
            value = masterEntity.getOptionalValue(OrdenProduccionType.billOfMaterialCategory)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.billOfMaterialInternalID,
            value = masterEntity.getOptionalValue(OrdenProduccionType.billOfMaterialInternalID)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.billOfMaterialVariant,
            value = masterEntity.getOptionalValue(OrdenProduccionType.billOfMaterialVariant)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.billOfMaterialVariantUsage,
            value = masterEntity.getOptionalValue(OrdenProduccionType.billOfMaterialVariantUsage)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.billOfMaterialVersion,
            value = masterEntity.getOptionalValue(OrdenProduccionType.billOfMaterialVersion)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.bomExplosionDate,
            value = masterEntity.getOptionalValue(OrdenProduccionType.bomExplosionDate)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.businessArea,
            value = masterEntity.getOptionalValue(OrdenProduccionType.businessArea)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.companyCode,
            value = masterEntity.getOptionalValue(OrdenProduccionType.companyCode)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.controllingArea,
            value = masterEntity.getOptionalValue(OrdenProduccionType.controllingArea)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.profitCenter,
            value = masterEntity.getOptionalValue(OrdenProduccionType.profitCenter)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.costCenter,
            value = masterEntity.getOptionalValue(OrdenProduccionType.costCenter)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.costElement,
            value = masterEntity.getOptionalValue(OrdenProduccionType.costElement)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.costingSheet,
            value = masterEntity.getOptionalValue(OrdenProduccionType.costingSheet)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.glAccount,
            value = masterEntity.getOptionalValue(OrdenProduccionType.glAccount)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.productCostCollector,
            value = masterEntity.getOptionalValue(OrdenProduccionType.productCostCollector)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.actualCostsCostingVariant,
            value = masterEntity.getOptionalValue(OrdenProduccionType.actualCostsCostingVariant)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.plannedCostsCostingVariant,
            value = masterEntity.getOptionalValue(OrdenProduccionType.plannedCostsCostingVariant)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.controllingObjectClass,
            value = masterEntity.getOptionalValue(OrdenProduccionType.controllingObjectClass)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.functionalArea,
            value = masterEntity.getOptionalValue(OrdenProduccionType.functionalArea)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.eventBasedPostingMethod,
            value = masterEntity.getOptionalValue(OrdenProduccionType.eventBasedPostingMethod)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.plannedStartDate,
            value = masterEntity.getOptionalValue(OrdenProduccionType.plannedStartDate)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.plannedStartTime,
            value = masterEntity.getOptionalValue(OrdenProduccionType.plannedStartTime)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.plannedEndDate,
            value = masterEntity.getOptionalValue(OrdenProduccionType.plannedEndDate)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.plannedEndTime,
            value = masterEntity.getOptionalValue(OrdenProduccionType.plannedEndTime)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.plannedReleaseDate,
            value = masterEntity.getOptionalValue(OrdenProduccionType.plannedReleaseDate)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.scheduledBasicStartDate,
            value = masterEntity.getOptionalValue(OrdenProduccionType.scheduledBasicStartDate)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.scheduledBasicStartTime,
            value = masterEntity.getOptionalValue(OrdenProduccionType.scheduledBasicStartTime)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.scheduledBasicEndDate,
            value = masterEntity.getOptionalValue(OrdenProduccionType.scheduledBasicEndDate)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.scheduledBasicEndTime,
            value = masterEntity.getOptionalValue(OrdenProduccionType.scheduledBasicEndTime)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.scheduledReleaseDate,
            value = masterEntity.getOptionalValue(OrdenProduccionType.scheduledReleaseDate)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.actualStartDate,
            value = masterEntity.getOptionalValue(OrdenProduccionType.actualStartDate)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.actualStartTime,
            value = masterEntity.getOptionalValue(OrdenProduccionType.actualStartTime)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.actualEndDate,
            value = masterEntity.getOptionalValue(OrdenProduccionType.actualEndDate)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.actualReleasedDate,
            value = masterEntity.getOptionalValue(OrdenProduccionType.actualReleasedDate)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.confirmedEndDate,
            value = masterEntity.getOptionalValue(OrdenProduccionType.confirmedEndDate)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.confirmedEndTime,
            value = masterEntity.getOptionalValue(OrdenProduccionType.confirmedEndTime)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.technicalCompletionDate,
            value = masterEntity.getOptionalValue(OrdenProduccionType.technicalCompletionDate)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.actualDeliveryDate,
            value = masterEntity.getOptionalValue(OrdenProduccionType.actualDeliveryDate)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.productionUnit,
            value = masterEntity.getOptionalValue(OrdenProduccionType.productionUnit)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.orderPlannedTotalQty,
            value = masterEntity.getOptionalValue(OrdenProduccionType.orderPlannedTotalQty)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.orderPlannedScrapQty,
            value = masterEntity.getOptionalValue(OrdenProduccionType.orderPlannedScrapQty)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.orderConfirmedYieldQty,
            value = masterEntity.getOptionalValue(OrdenProduccionType.orderConfirmedYieldQty)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.orderConfirmedScrapQty,
            value = masterEntity.getOptionalValue(OrdenProduccionType.orderConfirmedScrapQty)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.orderConfirmedReworkQty,
            value = masterEntity.getOptionalValue(OrdenProduccionType.orderConfirmedReworkQty)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.expectedDeviationQuantity,
            value = masterEntity.getOptionalValue(OrdenProduccionType.expectedDeviationQuantity)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.actualDeliveredQuantity,
            value = masterEntity.getOptionalValue(OrdenProduccionType.actualDeliveredQuantity)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = OrdenProduccionType.orderCategory,
            value = masterEntity.getOptionalValue(OrdenProduccionType.orderCategory)?.toString() ?: "",
        ))

        if (!isEdit) {
        // add the non-computed key properties to the list
            list.add( FieldUIState(
                property = OrdenProduccionType.manufacturingOrder,
                value = masterEntity.getOptionalValue(OrdenProduccionType.manufacturingOrder)?.toString() ?: "",
            ))
        }

        return list.map { validateFieldState(it, it.value) }
    }

//    override fun getAvatarText(entity: EntityValue?): String {
//        val customer = entity as Customer?
//        return customer?.let { "${it.lastName?.first() ?: '?'}${it.firstName?.first() ?: '?'}" }
//            ?: "??"
//    }
}
