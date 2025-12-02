package com.company.hojadeinspeccionsli.ui.odata

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.company.hojadeinspeccionsli.R
import com.sap.cloud.android.odata.container.ContainerMetadata.EntityTypes
import com.sap.cloud.android.odata.container.ContainerMetadata
import com.company.hojadeinspeccionsli.ui.odata.screens.anchotype.AnchoTypeEntitiesScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.anchotype.AnchoTypeEntityEditScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.anchotype.AnchoTypeEntityDetailScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.anchotype.AnchoTypeEntitiesExpandScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.defectotype.DefectoTypeEntitiesScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.defectotype.DefectoTypeEntityEditScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.defectotype.DefectoTypeEntityDetailScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.defectotype.DefectoTypeEntitiesExpandScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.desviaciontype.DesviacionTypeEntitiesScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.desviaciontype.DesviacionTypeEntityEditScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.desviaciontype.DesviacionTypeEntityDetailScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.desviaciontype.DesviacionTypeEntitiesExpandScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.empaquetype.EmpaqueTypeEntitiesScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.empaquetype.EmpaqueTypeEntityEditScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.empaquetype.EmpaqueTypeEntityDetailScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.empaquetype.EmpaqueTypeEntitiesExpandScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.espesortype.EspesorTypeEntitiesScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.espesortype.EspesorTypeEntityEditScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.espesortype.EspesorTypeEntityDetailScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.espesortype.EspesorTypeEntitiesExpandScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.hojasinspecciontype.HojasInspeccionTypeEntitiesScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.hojasinspecciontype.HojasInspeccionTypeEntityEditScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.hojasinspecciontype.HojasInspeccionTypeEntityDetailScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.hojasinspecciontype.HojasInspeccionTypeEntitiesExpandScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.ordenproducciontype.OrdenProduccionTypeEntitiesScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.ordenproducciontype.OrdenProduccionTypeEntityEditScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.ordenproducciontype.OrdenProduccionTypeEntityDetailScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.ordenproducciontype.OrdenProduccionTypeEntitiesExpandScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.pesotype.PesoTypeEntitiesScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.pesotype.PesoTypeEntityEditScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.pesotype.PesoTypeEntityDetailScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.pesotype.PesoTypeEntitiesExpandScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.productnoconformetype.ProductNoConformeTypeEntitiesScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.productnoconformetype.ProductNoConformeTypeEntityEditScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.productnoconformetype.ProductNoConformeTypeEntityDetailScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.productnoconformetype.ProductNoConformeTypeEntitiesExpandScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.complextype.sapmessage.SAPMessageComplexTypeListScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.complextype.sapmessage.SAPMessageComplexTypeEditScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.complextype.sapmessage.SAPMessageComplexTypeDetailScreen
import com.company.hojadeinspeccionsli.ui.odata.screens.complextype.sapmessage.SAPMessageComplexTypesExpandScreen
import com.company.hojadeinspeccionsli.ui.odata.viewmodel.IEntityOperationType
import com.company.hojadeinspeccionsli.ui.odata.viewmodel.ODataViewModel
import com.sap.cloud.mobile.kotlin.odata.ComplexType
import com.sap.cloud.mobile.kotlin.odata.ComplexValue
import com.sap.cloud.mobile.kotlin.odata.EntitySet
import com.sap.cloud.mobile.kotlin.odata.EntityType
import com.sap.cloud.mobile.kotlin.odata.EntityValue
import com.sap.cloud.mobile.kotlin.odata.Property
import com.sap.cloud.mobile.kotlin.odata.StructureBase

interface IScreenInfo<T : StructureBase> {
    val setTitleId: Int
    val itemTitleId: Int
    val entityExpandScreen: @Composable (
        navigateToHome: () -> Unit,
        navigateUp: () -> Unit,
        onNavigateProperty: (StructureBase, Property, IEntityOperationType) -> Unit,
        viewModel: ODataViewModel<T>,
    ) -> Unit
    val entityListScreen: @Composable (
        navigateToHome: () -> Unit,
        navigateUp: () -> Unit,
        viewModel: ODataViewModel<T>,
        isExpandedScreen: Boolean
    ) -> Unit
    val entityEditScreen: @Composable (
        onNavigateProperty: (StructureBase, Property, IEntityOperationType) -> Unit,
        navigateUp: () -> Unit, viewModel: ODataViewModel<T>, isExpandedScreen: Boolean
    ) -> Unit
    val entityDetailScreen: @Composable (
        onNavigateProperty: (StructureBase, Property, IEntityOperationType) -> Unit, navigateUp: () -> Unit, viewModel: ODataViewModel<T>, isExpandedScreen: Boolean
    ) -> Unit
}

enum class ComplexScreenInfo(
    val complexType: ComplexType,
    override val setTitleId: Int,
    override val itemTitleId: Int,
    override val entityExpandScreen: @Composable (() -> Unit, () -> Unit, (ComplexValue, Property, IEntityOperationType) -> Unit, ODataViewModel<ComplexValue>) -> Unit,
    override val entityListScreen: @Composable (() -> Unit, () -> Unit, ODataViewModel<ComplexValue>, Boolean) -> Unit,
    override val entityEditScreen: @Composable (onNavigateProperty: (ComplexValue, Property, IEntityOperationType) -> Unit, () -> Unit, ODataViewModel<ComplexValue>, Boolean) -> Unit,
    override val entityDetailScreen: @Composable ((ComplexValue, Property, IEntityOperationType) -> Unit, () -> Unit, ODataViewModel<ComplexValue>, Boolean) -> Unit
) : IScreenInfo<ComplexValue> {
    SAPMessage(
        ContainerMetadata.ComplexTypes.sapMessage,
        R.string.complex_type_sapmessage,
        R.string.complex_type_sapmessage_single,
        SAPMessageComplexTypesExpandScreen,
        SAPMessageComplexTypeListScreen,
        SAPMessageComplexTypeEditScreen,
        SAPMessageComplexTypeDetailScreen
    ),
}

enum class EntityScreenInfo(
    val entityType: EntityType,
    val entitySet: EntitySet?,
    override val setTitleId: Int,
    override val itemTitleId: Int,
    val iconId: Int,
        override val entityExpandScreen: @Composable (() -> Unit, () -> Unit, (EntityValue, Property, IEntityOperationType) -> Unit, ODataViewModel<EntityValue>) -> Unit,
        override val entityListScreen: @Composable (() -> Unit, () -> Unit, ODataViewModel<EntityValue>, Boolean) -> Unit,
        override val entityEditScreen: @Composable ((EntityValue, Property, IEntityOperationType) -> Unit, () -> Unit, ODataViewModel<EntityValue>, Boolean) -> Unit,
        override val entityDetailScreen: @Composable ((EntityValue, Property, IEntityOperationType) -> Unit, () -> Unit, ODataViewModel<EntityValue>, Boolean) -> Unit,
) : IScreenInfo<EntityValue> {
    Ancho(
        EntityTypes.anchoType,
        ContainerMetadata.EntitySets.ancho,
        R.string.eset_ancho,
        R.string.eset_ancho_single,
        R.drawable.ic_sap_icon_product_filled_round,
        AnchoTypeEntitiesExpandScreen,
        AnchoTypeEntitiesScreen,
        AnchoTypeEntityEditScreen,
        AnchoTypeEntityDetailScreen
    ),
    Defecto(
        EntityTypes.defectoType,
        ContainerMetadata.EntitySets.defecto,
        R.string.eset_defecto,
        R.string.eset_defecto_single,
        R.drawable.ic_sap_icon_product_outlined,
        DefectoTypeEntitiesExpandScreen,
        DefectoTypeEntitiesScreen,
        DefectoTypeEntityEditScreen,
        DefectoTypeEntityDetailScreen
    ),
    Desviacion(
        EntityTypes.desviacionType,
        ContainerMetadata.EntitySets.desviacion,
        R.string.eset_desviacion,
        R.string.eset_desviacion_single,
        R.drawable.ic_sap_icon_product_filled_round,
        DesviacionTypeEntitiesExpandScreen,
        DesviacionTypeEntitiesScreen,
        DesviacionTypeEntityEditScreen,
        DesviacionTypeEntityDetailScreen
    ),
    Empaque(
        EntityTypes.empaqueType,
        ContainerMetadata.EntitySets.empaque,
        R.string.eset_empaque,
        R.string.eset_empaque_single,
        R.drawable.ic_sap_icon_product_outlined,
        EmpaqueTypeEntitiesExpandScreen,
        EmpaqueTypeEntitiesScreen,
        EmpaqueTypeEntityEditScreen,
        EmpaqueTypeEntityDetailScreen
    ),
    Espesor(
        EntityTypes.espesorType,
        ContainerMetadata.EntitySets.espesor,
        R.string.eset_espesor,
        R.string.eset_espesor_single,
        R.drawable.ic_sap_icon_product_filled_round,
        EspesorTypeEntitiesExpandScreen,
        EspesorTypeEntitiesScreen,
        EspesorTypeEntityEditScreen,
        EspesorTypeEntityDetailScreen
    ),
    HojasInspeccion(
        EntityTypes.hojasInspeccionType,
        ContainerMetadata.EntitySets.hojasInspeccion,
        R.string.eset_hojasinspeccion,
        R.string.eset_hojasinspeccion_single,
        R.drawable.ic_sap_icon_product_outlined,
        HojasInspeccionTypeEntitiesExpandScreen,
        HojasInspeccionTypeEntitiesScreen,
        HojasInspeccionTypeEntityEditScreen,
        HojasInspeccionTypeEntityDetailScreen
    ),
    OrdenProduccion(
        EntityTypes.ordenProduccionType,
        ContainerMetadata.EntitySets.ordenProduccion,
        R.string.eset_ordenproduccion,
        R.string.eset_ordenproduccion_single,
        R.drawable.ic_sap_icon_product_filled_round,
        OrdenProduccionTypeEntitiesExpandScreen,
        OrdenProduccionTypeEntitiesScreen,
        OrdenProduccionTypeEntityEditScreen,
        OrdenProduccionTypeEntityDetailScreen
    ),
    Peso(
        EntityTypes.pesoType,
        ContainerMetadata.EntitySets.peso,
        R.string.eset_peso,
        R.string.eset_peso_single,
        R.drawable.ic_sap_icon_product_outlined,
        PesoTypeEntitiesExpandScreen,
        PesoTypeEntitiesScreen,
        PesoTypeEntityEditScreen,
        PesoTypeEntityDetailScreen
    ),
    ProductNoConforme(
        EntityTypes.productNoConformeType,
        ContainerMetadata.EntitySets.productNoConforme,
        R.string.eset_productnoconforme,
        R.string.eset_productnoconforme_single,
        R.drawable.ic_sap_icon_product_filled_round,
        ProductNoConformeTypeEntitiesExpandScreen,
        ProductNoConformeTypeEntitiesScreen,
        ProductNoConformeTypeEntityEditScreen,
        ProductNoConformeTypeEntityDetailScreen
    ),
}

fun getEntitySetScreenInfoList(): List<EntityScreenInfo> {
    val metadataMap = EntityMetaData.entries.associateBy { it.entityType }
    return EntityScreenInfo.entries.filter { metadataMap[it.entityType]?.entitySet != null }
}

// return screen info according to specified entity type and entity set
fun getEntityScreenInfo(entityType: EntityType, entitySet: EntitySet?): EntityScreenInfo =
    EntityScreenInfo.entries.first { getKey(entityType, entitySet) == getKey(it.entityType, it.entitySet) }

fun getEntityScreenInfo(complexType: ComplexType): ComplexScreenInfo {
    return ComplexScreenInfo.entries.first { it.complexType == complexType }
}

enum class ScreenType {
    List, Details, Update, Create, NavigatedList
}

@Composable
fun <T : StructureBase> screenTitle(screenInfo: IScreenInfo<T>, screenType: ScreenType): String {
    return when (screenType) {
        //TODO: navigated list title?
        ScreenType.List, ScreenType.NavigatedList -> stringResource(id = screenInfo.setTitleId)
        ScreenType.Details -> stringResource(id = screenInfo.itemTitleId)
        ScreenType.Update -> stringResource(id = R.string.title_update_fragment) + " ${
            stringResource(
                id = screenInfo.itemTitleId
            )
        }"
        ScreenType.Create -> stringResource(
            id = R.string.title_create_fragment,
            stringResource(id = screenInfo.itemTitleId)
        )
    }
}
