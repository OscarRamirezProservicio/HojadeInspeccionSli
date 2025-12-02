package com.company.hojadeinspeccionsli.repository

import com.company.hojadeinspeccionsli.service.SAPServiceManager
import com.sap.cloud.android.odata.container.ContainerMetadata
import com.sap.cloud.android.odata.container.ContainerMetadata.EntityTypes
import com.company.hojadeinspeccionsli.ui.odata.getKey
import com.sap.cloud.mobile.kotlin.odata.EntitySet
import com.sap.cloud.mobile.kotlin.odata.EntityType
import com.sap.cloud.mobile.kotlin.odata.Property

import java.util.WeakHashMap

/*
 * Repository factory to construct repository for an entity set
 */
object RepositoryFactory
/**
 * Construct a RepositoryFactory instance. There should only be one repository factory and used
 * throughout the life of the application to avoid caching entities multiple times.
 */
{
    private val repositories: WeakHashMap<String, Repository> = WeakHashMap()

    /**
     * Construct or return an existing repository for the specified entity set
     * @param entitySet - entity set for which the repository is to be returned
     * @param orderByProperty - if specified, collection will be sorted ascending with this property
     * @return a repository for the entity set
     */
    fun getRepository(entityType: EntityType, entitySet: EntitySet?, orderByProperty: Property?): Repository {
        val container = SAPServiceManager.container!!
        val key = getKey(entityType, entitySet)
        var repository: Repository? = repositories[key]
        if (repository == null) {
            repository = when (key) {
                getKey(EntityTypes.anchoType, ContainerMetadata.EntitySets.ancho) ->
                    Repository(container, EntityTypes.anchoType, ContainerMetadata.EntitySets.ancho, orderByProperty)
                getKey(EntityTypes.defectoType, ContainerMetadata.EntitySets.defecto) ->
                    Repository(container, EntityTypes.defectoType, ContainerMetadata.EntitySets.defecto, orderByProperty)
                getKey(EntityTypes.desviacionType, ContainerMetadata.EntitySets.desviacion) ->
                    Repository(container, EntityTypes.desviacionType, ContainerMetadata.EntitySets.desviacion, orderByProperty)
                getKey(EntityTypes.empaqueType, ContainerMetadata.EntitySets.empaque) ->
                    Repository(container, EntityTypes.empaqueType, ContainerMetadata.EntitySets.empaque, orderByProperty)
                getKey(EntityTypes.espesorType, ContainerMetadata.EntitySets.espesor) ->
                    Repository(container, EntityTypes.espesorType, ContainerMetadata.EntitySets.espesor, orderByProperty)
                getKey(EntityTypes.hojasInspeccionType, ContainerMetadata.EntitySets.hojasInspeccion) ->
                    Repository(container, EntityTypes.hojasInspeccionType, ContainerMetadata.EntitySets.hojasInspeccion, orderByProperty)
                getKey(EntityTypes.ordenProduccionType, ContainerMetadata.EntitySets.ordenProduccion) ->
                    Repository(container, EntityTypes.ordenProduccionType, ContainerMetadata.EntitySets.ordenProduccion, orderByProperty)
                getKey(EntityTypes.pesoType, ContainerMetadata.EntitySets.peso) ->
                    Repository(container, EntityTypes.pesoType, ContainerMetadata.EntitySets.peso, orderByProperty)
                getKey(EntityTypes.productNoConformeType, ContainerMetadata.EntitySets.productNoConforme) ->
                    Repository(container, EntityTypes.productNoConformeType, ContainerMetadata.EntitySets.productNoConforme, orderByProperty)
                else -> throw AssertionError("Fatal error, entity set[$key] missing in generated code")
            }
            repositories[key] = repository
        }
        return repository
    }

    /**
     * Get rid of all cached repositories
     */
    fun reset() {
        repositories.clear()
    }
}
