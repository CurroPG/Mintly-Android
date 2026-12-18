package com.example.mintly_kotlin.data

import com.example.mintly_kotlin.data.local.CollectionItemEntity
import com.example.mintly_kotlin.data.local.CollectionLocalDatasource
import com.example.mintly_kotlin.data.local.toModel
import com.example.mintly_kotlin.data.remote.AddCollectionItemRequest
import com.example.mintly_kotlin.data.remote.ApiException
import com.example.mintly_kotlin.data.remote.CollectionRemoteDatasource
import com.example.mintly_kotlin.data.remote.UpdateCollectionItemRequest
import com.example.mintly_kotlin.data.remote.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import java.io.IOException
import java.time.Instant

class CollectionRepositoryImpl @Inject constructor(
    private val remote: CollectionRemoteDatasource,
    private val local: CollectionLocalDatasource
) : CollectionRepository {

    private companion object {
        const val PAGE_SIZE = 20
    }

    private val syncMutex = Mutex()

    override fun observeCollection(): Flow<List<CollectionItem>> {
        return local.observeAll().map { entities ->
            entities.map { it.toModel() }
        }
    }

    override suspend fun refresh(): Boolean {
        syncMutex.withLock {
            uploadPending()
        }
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

    override suspend fun addCard(card: Card, quantity: Int, condition: String) {
        val entity = CollectionItemEntity(
            quantity = quantity,
            condition = condition,
            addedAt = Instant.now().toString(),
            cardId = card.id,
            cardName = card.name,
            cardImageUrl = card.imageUrl,
            cardRarity = card.rarity,
            cardMarketPrice = card.price,
            pending = true
        )
        local.insertAll(listOf(entity))
        trySync()
    }

    override suspend fun updateItem(localId: Int, quantity: Int, condition: String) {
        local.updateItem(localId, quantity, condition)
        trySync()
    }

    override suspend fun removeItem(localId: Int) {
        val item = local.findByLocalId(localId) ?: return

        if (item.remoteId == null) {
            local.deleteByLocalId(localId)
        } else {
            local.markDeleted(localId)
        }
        trySync()
    }

    private suspend fun trySync() {
        try {
            syncMutex.withLock {
                uploadPending()
            }
        } catch (e: IOException) {
        }
    }

    private suspend fun uploadPending() {
        for (item in local.pendingItems()) {
            try {
                uploadItem(item)
            } catch (e: ApiException) {
                if (e.code in 400..499 && e.code != 401) {
                    local.deleteByLocalId(item.localId)
                } else {
                    throw e
                }
            }
        }
    }

    private suspend fun uploadItem(item: CollectionItemEntity) {
        val remoteId = item.remoteId

        if (item.deleted) {
            if (remoteId != null) {
                remote.deleteItem(remoteId)
            }
            local.deleteByLocalId(item.localId)
            return
        }

        val saved = if (remoteId == null) {
            remote.addItem(AddCollectionItemRequest(item.cardId, item.quantity, item.condition))
        } else {
            remote.updateItem(remoteId, UpdateCollectionItemRequest(item.quantity, item.condition))
        }

        local.deleteByLocalId(item.localId)
        local.insertAll(listOf(saved.toEntity()))
    }
}
