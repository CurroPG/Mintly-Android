package com.example.mintly_kotlin.data.local

import kotlinx.coroutines.flow.Flow

interface CollectionLocalDatasource {

    fun observeAll(): Flow<List<CollectionItemEntity>>

    suspend fun insertAll(items: List<CollectionItemEntity>)

    suspend fun pendingRemoteIds(): List<Int>

    suspend fun deleteSyncedExcept(keepRemoteIds: List<Int>)

    suspend fun pendingItems(): List<CollectionItemEntity>

    suspend fun deleteByLocalId(localId: Int)

    suspend fun updateItem(localId: Int, quantity: Int, condition: String)

    suspend fun markDeleted(localId: Int)

    suspend fun findByLocalId(localId: Int): CollectionItemEntity?
}