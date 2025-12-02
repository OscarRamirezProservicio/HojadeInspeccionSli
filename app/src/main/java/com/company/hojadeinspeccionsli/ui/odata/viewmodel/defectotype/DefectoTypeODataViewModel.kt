package com.company.hojadeinspeccionsli.ui.odata.viewmodel.defectotype

import android.app.Application
import com.company.hojadeinspeccionsli.ui.odata.viewmodel.EntityViewModel
import com.company.hojadeinspeccionsli.ui.odata.screens.FieldUIState
import com.sap.cloud.android.odata.container.ContainerMetadata
import com.sap.cloud.mobile.kotlin.odata.EntityValue
import com.sap.cloud.mobile.kotlin.odata.Property
import com.sap.cloud.mobile.kotlin.odata.StructureBase

import com.sap.cloud.android.odata.container.DefectoType

class DefectoTypeODataViewModel(
    application: Application,
    orderByProperty: Property?,
    parent: EntityValue? = null,
    navigationPropertyName: String? = null,
) : EntityViewModel(
    application,
    ContainerMetadata.EntityTypes.defectoType,
    ContainerMetadata.EntitySets.defecto,
    orderByProperty,
    parent,
    navigationPropertyName
) {
    override fun populateFiledStates(masterEntity: StructureBase, isEdit: Boolean): List<FieldUIState> {
        val list = mutableListOf<FieldUIState>()
        list.add(FieldUIState(
            property = DefectoType.tipoDefecto,
            value = masterEntity.getOptionalValue(DefectoType.tipoDefecto)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = DefectoType.cantidad,
            value = masterEntity.getOptionalValue(DefectoType.cantidad)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = DefectoType.observaciones,
            value = masterEntity.getOptionalValue(DefectoType.observaciones)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = DefectoType.createdBy,
            value = masterEntity.getOptionalValue(DefectoType.createdBy)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = DefectoType.createdOn,
            value = masterEntity.getOptionalValue(DefectoType.createdOn)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = DefectoType.changedBy,
            value = masterEntity.getOptionalValue(DefectoType.changedBy)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = DefectoType.changedOn,
            value = masterEntity.getOptionalValue(DefectoType.changedOn)?.toString() ?: "",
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
