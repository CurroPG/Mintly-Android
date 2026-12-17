package com.example.mintly_kotlin.data.local

import kotlinx.coroutines.flow.Flow

interface CollectionLocalDatasource {

    fun observeAll(): Flow<List<CollectionItemEntity>>

    suspend fun insertAll(items: List<CollectionItemEntity>)

    suspend fun pendingRemoteIds(): List<Int>

    suspend fun deleteSyncedExcept(keepRemoteIds: List<Int>)

    suspend fun pendingItems(): List<CollectionItemEntity>

    suspend fun deleteByLocalId(localId: Int)
}
