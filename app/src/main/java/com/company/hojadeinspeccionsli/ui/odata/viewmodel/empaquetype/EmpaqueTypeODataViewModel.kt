package com.company.hojadeinspeccionsli.ui.odata.viewmodel.empaquetype

import android.app.Application
import com.company.hojadeinspeccionsli.ui.odata.viewmodel.EntityViewModel
import com.company.hojadeinspeccionsli.ui.odata.screens.FieldUIState
import com.sap.cloud.android.odata.container.ContainerMetadata
import com.sap.cloud.mobile.kotlin.odata.EntityValue
import com.sap.cloud.mobile.kotlin.odata.Property
import com.sap.cloud.mobile.kotlin.odata.StructureBase

import com.sap.cloud.android.odata.container.EmpaqueType

class EmpaqueTypeODataViewModel(
    application: Application,
    orderByProperty: Property?,
    parent: EntityValue? = null,
    navigationPropertyName: String? = null,
) : EntityViewModel(
    application,
    ContainerMetadata.EntityTypes.empaqueType,
    ContainerMetadata.EntitySets.empaque,
    orderByProperty,
    parent,
    navigationPropertyName
) {
    override fun populateFiledStates(masterEntity: StructureBase, isEdit: Boolean): List<FieldUIState> {
        val list = mutableListOf<FieldUIState>()
        list.add(FieldUIState(
            property = EmpaqueType.vci,
            value = masterEntity.getOptionalValue(EmpaqueType.vci)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = EmpaqueType.pesoPaquete,
            value = masterEntity.getOptionalValue(EmpaqueType.pesoPaquete)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = EmpaqueType.cantidadTarima,
            value = masterEntity.getOptionalValue(EmpaqueType.cantidadTarima)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = EmpaqueType.tarima,
            value = masterEntity.getOptionalValue(EmpaqueType.tarima)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = EmpaqueType.ojoHorizontal,
            value = masterEntity.getOptionalValue(EmpaqueType.ojoHorizontal)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = EmpaqueType.ojoCielo,
            value = masterEntity.getOptionalValue(EmpaqueType.ojoCielo)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = EmpaqueType.createdBy,
            value = masterEntity.getOptionalValue(EmpaqueType.createdBy)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = EmpaqueType.createdOn,
            value = masterEntity.getOptionalValue(EmpaqueType.createdOn)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = EmpaqueType.changedBy,
            value = masterEntity.getOptionalValue(EmpaqueType.changedBy)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = EmpaqueType.changedOn,
            value = masterEntity.getOptionalValue(EmpaqueType.changedOn)?.toString() ?: "",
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
