package com.example.mintly_kotlin.data.local

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class CollectionRoomDatasource @Inject constructor(
    private val collectionDao: CollectionDao
) : CollectionLocalDatasource {

    override fun observeAll(): Flow<List<CollectionItemEntity>> {
        return collectionDao.observeAll()
    }

    override suspend fun insertAll(items: List<CollectionItemEntity>) {
        collectionDao.insertAll(items)
    }

    override suspend fun pendingRemoteIds(): List<Int> {
        return collectionDao.pendingRemoteIds()
    }

    override suspend fun deleteSyncedExcept(keepRemoteIds: List<Int>) {
        collectionDao.deleteSyncedExcept(keepRemoteIds)
    }

    override suspend fun pendingItems(): List<CollectionItemEntity> {
        return collectionDao.pendingItems()
    }

    override suspend fun deleteByLocalId(localId: Int) {
        collectionDao.deleteByLocalId(localId)
    }

    override suspend fun updateItem(localId: Int, quantity: Int, condition: String) {
        collectionDao.updateItem(localId, quantity, condition)
    }

    override suspend fun markDeleted(localId: Int) {
        collectionDao.markDeleted(localId)
    }

    override suspend fun findByLocalId(localId: Int): CollectionItemEntity? {
        return collectionDao.findByLocalId(localId)
    }
}
