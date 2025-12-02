package com.company.hojadeinspeccionsli.ui.odata

import com.sap.cloud.android.odata.container.ContainerMetadata
import com.sap.cloud.mobile.kotlin.odata.ComplexType
import com.sap.cloud.mobile.kotlin.odata.EntitySet
import com.sap.cloud.mobile.kotlin.odata.EntityType
import com.sap.cloud.mobile.kotlin.odata.Property
import com.sap.cloud.android.odata.container.ContainerMetadata.EntityTypes

enum class EntityMetaData(
    val entityType: EntityType,
    val orderByProperty: Property?,
    val entitySet: EntitySet? = null,
) {
    Ancho(
        EntityTypes.anchoType,
        com.sap.cloud.android.odata.container.AnchoType.idInspeccion,
        ContainerMetadata.EntitySets.ancho,
        ),
    Defecto(
        EntityTypes.defectoType,
        com.sap.cloud.android.odata.container.DefectoType.idInspeccion,
        ContainerMetadata.EntitySets.defecto,
        ),
    Desviacion(
        EntityTypes.desviacionType,
        com.sap.cloud.android.odata.container.DesviacionType.idInspeccion,
        ContainerMetadata.EntitySets.desviacion,
        ),
    Empaque(
        EntityTypes.empaqueType,
        com.sap.cloud.android.odata.container.EmpaqueType.idInspeccion,
        ContainerMetadata.EntitySets.empaque,
        ),
    Espesor(
        EntityTypes.espesorType,
        com.sap.cloud.android.odata.container.EspesorType.idInspeccion,
        ContainerMetadata.EntitySets.espesor,
        ),
    HojasInspeccion(
        EntityTypes.hojasInspeccionType,
        com.sap.cloud.android.odata.container.HojasInspeccionType.estadoFinal,
        ContainerMetadata.EntitySets.hojasInspeccion,
        ),
    OrdenProduccion(
        EntityTypes.ordenProduccionType,
        com.sap.cloud.android.odata.container.OrdenProduccionType.productionOrder,
        ContainerMetadata.EntitySets.ordenProduccion,
        ),
    Peso(
        EntityTypes.pesoType,
        com.sap.cloud.android.odata.container.PesoType.idInspeccion,
        ContainerMetadata.EntitySets.peso,
        ),
    ProductNoConforme(
        EntityTypes.productNoConformeType,
        com.sap.cloud.android.odata.container.ProductNoConformeType.idInspeccion,
        ContainerMetadata.EntitySets.productNoConforme,
        ),
}

enum class ComplexTypeMetaData(
    val complexType: ComplexType,
    val orderByProperty: Property?,
) {
    SAPMessage(
        ContainerMetadata.ComplexTypes.sapMessage,
        com.sap.cloud.android.odata.container.SAPMessage.code,
        ),
}

fun getOrderByProperty(entityType: EntityType): Property? {
    return EntityMetaData.entries.first { it.entityType == entityType }.orderByProperty
}

fun getOrderByProperty(complexType: ComplexType): Property? {
    return ComplexTypeMetaData.entries.first { it.complexType == complexType }.orderByProperty
}

fun getKey(entityType: EntityType, entitySet: EntitySet? = null): String {
    return "${entitySet?.localName}_${entityType.localName}"
}

fun getKey(complexType: ComplexType): String {
    return "complex_${complexType.localName}"
}
