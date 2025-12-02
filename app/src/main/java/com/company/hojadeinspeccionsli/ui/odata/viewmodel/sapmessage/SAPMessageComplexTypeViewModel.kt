package com.company.hojadeinspeccionsli.ui.odata.viewmodel.complextype.sapmessage

import android.app.Application
import com.company.hojadeinspeccionsli.ui.odata.screens.FieldUIState
import com.company.hojadeinspeccionsli.ui.odata.viewmodel.ComplexTypeViewModel
import com.company.hojadeinspeccionsli.ui.odata.viewmodel.IEntityOperationType
import com.sap.cloud.android.odata.container.ContainerMetadata
import com.sap.cloud.mobile.kotlin.odata.EntityValue
import com.sap.cloud.mobile.kotlin.odata.Property
import com.sap.cloud.mobile.kotlin.odata.StructureBase

import com.sap.cloud.android.odata.container.SAPMessage

class SAPMessageComplexTypeViewModel(
    application: Application,
    orderByProperty: Property?,
    parent: EntityValue,
    navigationPropertyName: String,
    operationType: IEntityOperationType,
) : ComplexTypeViewModel(
    application,
    ContainerMetadata.ComplexTypes.sapMessage,
    orderByProperty,
    parent,
    navigationPropertyName,
    operationType,
) {
    override fun populateFiledStates(masterEntity: StructureBase, isEdit: Boolean): List<FieldUIState> {
        val list = mutableListOf<FieldUIState>()
        list.add(FieldUIState(
            property = SAPMessage.code,
            value = masterEntity.getOptionalValue(SAPMessage.code)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = SAPMessage.message,
            value = masterEntity.getOptionalValue(SAPMessage.message)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = SAPMessage.target,
            value = masterEntity.getOptionalValue(SAPMessage.target)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = SAPMessage.transition,
            value = masterEntity.getOptionalValue(SAPMessage.transition)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = SAPMessage.numericSeverity,
            value = masterEntity.getOptionalValue(SAPMessage.numericSeverity)?.toString() ?: "",
        ))
        list.add(FieldUIState(
            property = SAPMessage.longtextUrl,
            value = masterEntity.getOptionalValue(SAPMessage.longtextUrl)?.toString() ?: "",
        ))

        if (!isEdit) {
        // add the non-computed key properties to the list
        }

        return list.map { validateFieldState(it, it.value) }
    }

}
