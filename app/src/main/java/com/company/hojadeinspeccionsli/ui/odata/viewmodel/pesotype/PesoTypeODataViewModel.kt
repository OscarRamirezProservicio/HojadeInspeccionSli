package com.company.hojadeinspeccionsli.ui.odata.viewmodel.pesotype

import android.app.Application
import com.company.hojadeinspeccionsli.ui.odata.viewmodel.EntityViewModel
import com.company.hojadeinspeccionsli.ui.odata.screens.FieldUIState
import com.sap.cloud.android.odata.container.ContainerMetadata
import com.sap.cloud.mobile.kotlin.odata.EntityValue
import com.sap.cloud.mobile.kotlin.odata.Property
import com.sap.cloud.mobile.kotlin.odata.StructureBase

import com.sap.cloud.android.odata.container.PesoType

class PesoTypeODataViewModel(
    application: Application,
    orderByProperty: Property?,
    parent: EntityValue? = null,
    navigationPropertyName: String? = null,
) : EntityViewModel(
    application,
    ContainerMetadata.EntityTypes.pesoType,
    ContainerMetadata.EntitySets.peso,
    orderByProperty,
    parent,
    navigationPropertyName
) {
    override fun populateFiledStates(masterEntity: StructureBase, isEdit: Boolean): List<FieldUIState> {
        val list = mutableListOf<FieldUIState>()
        list.add(FieldUIState(
            property = PesoType.numCinta,
            value = masterEntity.getOptionalValue(PesoType.numCinta)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = PesoType.peso,
            value = masterEntity.getOptionalValue(PesoType.peso)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = PesoType.createdBy,
            value = masterEntity.getOptionalValue(PesoType.createdBy)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = PesoType.createdOn,
            value = masterEntity.getOptionalValue(PesoType.createdOn)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = PesoType.changedBy,
            value = masterEntity.getOptionalValue(PesoType.changedBy)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = PesoType.changedOn,
            value = masterEntity.getOptionalValue(PesoType.changedOn)?.toString() ?: "",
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
