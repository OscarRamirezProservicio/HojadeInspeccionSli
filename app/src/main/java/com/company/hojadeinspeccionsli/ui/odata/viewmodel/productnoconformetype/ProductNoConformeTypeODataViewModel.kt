package com.company.hojadeinspeccionsli.ui.odata.viewmodel.productnoconformetype

import android.app.Application
import com.company.hojadeinspeccionsli.ui.odata.viewmodel.EntityViewModel
import com.company.hojadeinspeccionsli.ui.odata.screens.FieldUIState
import com.sap.cloud.android.odata.container.ContainerMetadata
import com.sap.cloud.mobile.kotlin.odata.EntityValue
import com.sap.cloud.mobile.kotlin.odata.Property
import com.sap.cloud.mobile.kotlin.odata.StructureBase

import com.sap.cloud.android.odata.container.ProductNoConformeType

class ProductNoConformeTypeODataViewModel(
    application: Application,
    orderByProperty: Property?,
    parent: EntityValue? = null,
    navigationPropertyName: String? = null,
) : EntityViewModel(
    application,
    ContainerMetadata.EntityTypes.productNoConformeType,
    ContainerMetadata.EntitySets.productNoConforme,
    orderByProperty,
    parent,
    navigationPropertyName
) {
    override fun populateFiledStates(masterEntity: StructureBase, isEdit: Boolean): List<FieldUIState> {
        val list = mutableListOf<FieldUIState>()
        list.add(FieldUIState(
            property = ProductNoConformeType.agrupacion,
            value = masterEntity.getOptionalValue(ProductNoConformeType.agrupacion)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = ProductNoConformeType.codigoProducto,
            value = masterEntity.getOptionalValue(ProductNoConformeType.codigoProducto)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = ProductNoConformeType.cantidadNoConforme,
            value = masterEntity.getOptionalValue(ProductNoConformeType.cantidadNoConforme)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = ProductNoConformeType.kilosNoConforme,
            value = masterEntity.getOptionalValue(ProductNoConformeType.kilosNoConforme)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = ProductNoConformeType.createdBy,
            value = masterEntity.getOptionalValue(ProductNoConformeType.createdBy)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = ProductNoConformeType.createdOn,
            value = masterEntity.getOptionalValue(ProductNoConformeType.createdOn)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = ProductNoConformeType.changedBy,
            value = masterEntity.getOptionalValue(ProductNoConformeType.changedBy)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = ProductNoConformeType.changedOn,
            value = masterEntity.getOptionalValue(ProductNoConformeType.changedOn)?.toString() ?: "",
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
