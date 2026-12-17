package com.example.mintly_kotlin.data

import com.example.mintly_kotlin.data.local.CollectionLocalDatasource
import com.example.mintly_kotlin.data.local.toModel
import com.example.mintly_kotlin.data.remote.CollectionRemoteDatasource
import com.example.mintly_kotlin.data.remote.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CollectionRepositoryImpl @Inject constructor(
    private val remote: CollectionRemoteDatasource,
    private val local: CollectionLocalDatasource
) : CollectionRepository {

    private companion object {
        const val PAGE_SIZE = 20
    }

    override fun observeCollection(): Flow<List<CollectionItem>> {
        return local.observeAll().map { entities ->
            entities.map { it.toModel() }
        }
    }

    override suspend fun refresh(): Boolean {
        return loadPage(1)
    }

    override suspend fun loadPage(page: Int): Boolean {
        val result = remote.readCollectionPage(page, PAGE_SIZE)

        val pending = local.pendingRemoteIds()
        val entities = result.data
            .filter { it.id !in pending }
            .map { it.toEntity() }
        local.insertAll(entities)

        if (page == 1) {
            local.deleteSyncedExcept(result.data.map { it.id })
        }

        return result.page * result.limit < result.total
    }
}
