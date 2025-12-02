package com.company.hojadeinspeccionsli.ui.odata.viewmodel.espesortype

import android.app.Application
import com.company.hojadeinspeccionsli.ui.odata.viewmodel.EntityViewModel
import com.company.hojadeinspeccionsli.ui.odata.screens.FieldUIState
import com.sap.cloud.android.odata.container.ContainerMetadata
import com.sap.cloud.mobile.kotlin.odata.EntityValue
import com.sap.cloud.mobile.kotlin.odata.Property
import com.sap.cloud.mobile.kotlin.odata.StructureBase

import com.sap.cloud.android.odata.container.EspesorType

class EspesorTypeODataViewModel(
    application: Application,
    orderByProperty: Property?,
    parent: EntityValue? = null,
    navigationPropertyName: String? = null,
) : EntityViewModel(
    application,
    ContainerMetadata.EntityTypes.espesorType,
    ContainerMetadata.EntitySets.espesor,
    orderByProperty,
    parent,
    navigationPropertyName
) {
    override fun populateFiledStates(masterEntity: StructureBase, isEdit: Boolean): List<FieldUIState> {
        val list = mutableListOf<FieldUIState>()
        list.add(FieldUIState(
            property = EspesorType.puntoMedicion,
            value = masterEntity.getOptionalValue(EspesorType.puntoMedicion)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = EspesorType.intento,
            value = masterEntity.getOptionalValue(EspesorType.intento)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = EspesorType.valorMedido,
            value = masterEntity.getOptionalValue(EspesorType.valorMedido)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = EspesorType.createdBy,
            value = masterEntity.getOptionalValue(EspesorType.createdBy)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = EspesorType.createdOn,
            value = masterEntity.getOptionalValue(EspesorType.createdOn)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = EspesorType.changedBy,
            value = masterEntity.getOptionalValue(EspesorType.changedBy)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = EspesorType.changedOn,
            value = masterEntity.getOptionalValue(EspesorType.changedOn)?.toString() ?: "",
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
