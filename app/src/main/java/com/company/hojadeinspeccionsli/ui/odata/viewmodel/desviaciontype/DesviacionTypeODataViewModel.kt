package com.company.hojadeinspeccionsli.ui.odata.viewmodel.desviaciontype

import android.app.Application
import com.company.hojadeinspeccionsli.ui.odata.viewmodel.EntityViewModel
import com.company.hojadeinspeccionsli.ui.odata.screens.FieldUIState
import com.sap.cloud.android.odata.container.ContainerMetadata
import com.sap.cloud.mobile.kotlin.odata.EntityValue
import com.sap.cloud.mobile.kotlin.odata.Property
import com.sap.cloud.mobile.kotlin.odata.StructureBase

import com.sap.cloud.android.odata.container.DesviacionType

class DesviacionTypeODataViewModel(
    application: Application,
    orderByProperty: Property?,
    parent: EntityValue? = null,
    navigationPropertyName: String? = null,
) : EntityViewModel(
    application,
    ContainerMetadata.EntityTypes.desviacionType,
    ContainerMetadata.EntitySets.desviacion,
    orderByProperty,
    parent,
    navigationPropertyName
) {
    override fun populateFiledStates(masterEntity: StructureBase, isEdit: Boolean): List<FieldUIState> {
        val list = mutableListOf<FieldUIState>()
        list.add(FieldUIState(
            property = DesviacionType.aceptada,
            value = masterEntity.getOptionalValue(DesviacionType.aceptada)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = DesviacionType.aceptadaPor,
            value = masterEntity.getOptionalValue(DesviacionType.aceptadaPor)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = DesviacionType.createdBy,
            value = masterEntity.getOptionalValue(DesviacionType.createdBy)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = DesviacionType.createdOn,
            value = masterEntity.getOptionalValue(DesviacionType.createdOn)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = DesviacionType.changedBy,
            value = masterEntity.getOptionalValue(DesviacionType.changedBy)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = DesviacionType.changedOn,
            value = masterEntity.getOptionalValue(DesviacionType.changedOn)?.toString() ?: "",
        ))

        if (!isEdit) {
        // add the non-computed key properties to the list
        }

        return list.map { validateFieldState(it, it.value) }
    }

//    override fun getAvatarText(entity: EntityValue?): String {
//        val customer = entity as Customer?
//        return customer?.let { "${it.lastName?.first() ?: '?'}${it.firstName?.first() ?: '?'}" }
//            ?: "??"
//    }
}
