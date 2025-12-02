package com.company.hojadeinspeccionsli.ui.odata.viewmodel.hojasinspecciontype

import android.app.Application
import com.company.hojadeinspeccionsli.ui.odata.viewmodel.EntityViewModel
import com.company.hojadeinspeccionsli.ui.odata.screens.FieldUIState
import com.sap.cloud.android.odata.container.ContainerMetadata
import com.sap.cloud.mobile.kotlin.odata.EntityValue
import com.sap.cloud.mobile.kotlin.odata.Property
import com.sap.cloud.mobile.kotlin.odata.StructureBase

import com.sap.cloud.android.odata.container.HojasInspeccionType

class HojasInspeccionTypeODataViewModel(
    application: Application,
    orderByProperty: Property?,
    parent: EntityValue? = null,
    navigationPropertyName: String? = null,
) : EntityViewModel(
    application,
    ContainerMetadata.EntityTypes.hojasInspeccionType,
    ContainerMetadata.EntitySets.hojasInspeccion,
    orderByProperty,
    parent,
    navigationPropertyName
) {
    override fun populateFiledStates(masterEntity: StructureBase, isEdit: Boolean): List<FieldUIState> {
        val list = mutableListOf<FieldUIState>()
        list.add(FieldUIState(
            property = HojasInspeccionType.estadoFinal,
            value = masterEntity.getOptionalValue(HojasInspeccionType.estadoFinal)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = HojasInspeccionType.turno,
            value = masterEntity.getOptionalValue(HojasInspeccionType.turno)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = HojasInspeccionType.equipo,
            value = masterEntity.getOptionalValue(HojasInspeccionType.equipo)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = HojasInspeccionType.nCambio,
            value = masterEntity.getOptionalValue(HojasInspeccionType.nCambio)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = HojasInspeccionType.claroHorizontal,
            value = masterEntity.getOptionalValue(HojasInspeccionType.claroHorizontal)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = HojasInspeccionType.comentariosFinal,
            value = masterEntity.getOptionalValue(HojasInspeccionType.comentariosFinal)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = HojasInspeccionType.lastChangedBy,
            value = masterEntity.getOptionalValue(HojasInspeccionType.lastChangedBy)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = HojasInspeccionType.lastChangedOn,
            value = masterEntity.getOptionalValue(HojasInspeccionType.lastChangedOn)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = HojasInspeccionType.createdBy,
            value = masterEntity.getOptionalValue(HojasInspeccionType.createdBy)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = HojasInspeccionType.createdOn,
            value = masterEntity.getOptionalValue(HojasInspeccionType.createdOn)?.toString() ?: "",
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
