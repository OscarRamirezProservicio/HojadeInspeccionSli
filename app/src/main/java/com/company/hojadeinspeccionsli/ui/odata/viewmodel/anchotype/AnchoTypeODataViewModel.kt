package com.company.hojadeinspeccionsli.ui.odata.viewmodel.anchotype

import android.app.Application
import com.company.hojadeinspeccionsli.ui.odata.viewmodel.EntityViewModel
import com.company.hojadeinspeccionsli.ui.odata.screens.FieldUIState
import com.sap.cloud.android.odata.container.ContainerMetadata
import com.sap.cloud.mobile.kotlin.odata.EntityValue
import com.sap.cloud.mobile.kotlin.odata.Property
import com.sap.cloud.mobile.kotlin.odata.StructureBase

import com.sap.cloud.android.odata.container.AnchoType

class AnchoTypeODataViewModel(
    application: Application,
    orderByProperty: Property?,
    parent: EntityValue? = null,
    navigationPropertyName: String? = null,
) : EntityViewModel(
    application,
    ContainerMetadata.EntityTypes.anchoType,
    ContainerMetadata.EntitySets.ancho,
    orderByProperty,
    parent,
    navigationPropertyName
) {
    override fun populateFiledStates(masterEntity: StructureBase, isEdit: Boolean): List<FieldUIState> {
        val list = mutableListOf<FieldUIState>()
        list.add(FieldUIState(
            property = AnchoType.numCinta,
            value = masterEntity.getOptionalValue(AnchoType.numCinta)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = AnchoType.valorAncho,
            value = masterEntity.getOptionalValue(AnchoType.valorAncho)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = AnchoType.anchoUm,
            value = masterEntity.getOptionalValue(AnchoType.anchoUm)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = AnchoType.createdBy,
            value = masterEntity.getOptionalValue(AnchoType.createdBy)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = AnchoType.createdOn,
            value = masterEntity.getOptionalValue(AnchoType.createdOn)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = AnchoType.changedBy,
            value = masterEntity.getOptionalValue(AnchoType.changedBy)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = AnchoType.changedOn,
            value = masterEntity.getOptionalValue(AnchoType.changedOn)?.toString() ?: "",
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
