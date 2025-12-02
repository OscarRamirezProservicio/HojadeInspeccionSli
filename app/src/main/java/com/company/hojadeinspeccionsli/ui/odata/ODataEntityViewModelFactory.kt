package com.company.hojadeinspeccionsli.ui.odata

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.company.hojadeinspeccionsli.ui.odata.viewmodel.ODataViewModel
import com.company.hojadeinspeccionsli.ui.odata.viewmodel.anchotype.AnchoTypeODataViewModel
import com.company.hojadeinspeccionsli.ui.odata.viewmodel.defectotype.DefectoTypeODataViewModel
import com.company.hojadeinspeccionsli.ui.odata.viewmodel.desviaciontype.DesviacionTypeODataViewModel
import com.company.hojadeinspeccionsli.ui.odata.viewmodel.empaquetype.EmpaqueTypeODataViewModel
import com.company.hojadeinspeccionsli.ui.odata.viewmodel.espesortype.EspesorTypeODataViewModel
import com.company.hojadeinspeccionsli.ui.odata.viewmodel.hojasinspecciontype.HojasInspeccionTypeODataViewModel
import com.company.hojadeinspeccionsli.ui.odata.viewmodel.ordenproducciontype.OrdenProduccionTypeODataViewModel
import com.company.hojadeinspeccionsli.ui.odata.viewmodel.pesotype.PesoTypeODataViewModel
import com.company.hojadeinspeccionsli.ui.odata.viewmodel.productnoconformetype.ProductNoConformeTypeODataViewModel
import com.sap.cloud.mobile.kotlin.odata.EntitySet
import com.sap.cloud.mobile.kotlin.odata.EntityType
import com.sap.cloud.mobile.kotlin.odata.EntityValue
import com.sap.cloud.mobile.kotlin.odata.Property
import com.sap.cloud.android.odata.container.ContainerMetadata
import com.sap.cloud.android.odata.container.ContainerMetadata.EntityTypes

class ODataEntityViewModelFactory(
    private val application: Application,
    private val entityType: EntityType,
    private val entitySet: EntitySet?,
    private val orderByProperty: Property?,
    private val parent: EntityValue? = null,
    private val navigationPropertyName: String? = null,
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return when (getKey(entityType, entitySet)) {
            getKey(EntityTypes.anchoType, ContainerMetadata.EntitySets.ancho) -> AnchoTypeODataViewModel(
                application,
                orderByProperty,
                parent,
                navigationPropertyName
            ) as T
            getKey(EntityTypes.defectoType, ContainerMetadata.EntitySets.defecto) -> DefectoTypeODataViewModel(
                application,
                orderByProperty,
                parent,
                navigationPropertyName
            ) as T
            getKey(EntityTypes.desviacionType, ContainerMetadata.EntitySets.desviacion) -> DesviacionTypeODataViewModel(
                application,
                orderByProperty,
                parent,
                navigationPropertyName
            ) as T
            getKey(EntityTypes.empaqueType, ContainerMetadata.EntitySets.empaque) -> EmpaqueTypeODataViewModel(
                application,
                orderByProperty,
                parent,
                navigationPropertyName
            ) as T
            getKey(EntityTypes.espesorType, ContainerMetadata.EntitySets.espesor) -> EspesorTypeODataViewModel(
                application,
                orderByProperty,
                parent,
                navigationPropertyName
            ) as T
            getKey(EntityTypes.hojasInspeccionType, ContainerMetadata.EntitySets.hojasInspeccion) -> HojasInspeccionTypeODataViewModel(
                application,
                orderByProperty,
                parent,
                navigationPropertyName
            ) as T
            getKey(EntityTypes.ordenProduccionType, ContainerMetadata.EntitySets.ordenProduccion) -> OrdenProduccionTypeODataViewModel(
                application,
                orderByProperty,
                parent,
                navigationPropertyName
            ) as T
            getKey(EntityTypes.pesoType, ContainerMetadata.EntitySets.peso) -> PesoTypeODataViewModel(
                application,
                orderByProperty,
                parent,
                navigationPropertyName
            ) as T
            getKey(EntityTypes.productNoConformeType, ContainerMetadata.EntitySets.productNoConforme) -> ProductNoConformeTypeODataViewModel(
                application,
                orderByProperty,
                parent,
                navigationPropertyName
            ) as T
            else -> { throw UnsupportedOperationException() }
        }
    }
}
