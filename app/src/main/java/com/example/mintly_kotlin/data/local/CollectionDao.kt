package com.example.mintly_kotlin.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CollectionDao {

    @Query("SELECT * FROM collection_items WHERE deleted = 0 ORDER BY addedAt DESC, localId DESC")
    fun observeAll(): Flow<List<CollectionItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<CollectionItemEntity>)

    @Query("SELECT remoteId FROM collection_items WHERE pending = 1 AND remoteId IS NOT NULL")
    suspend fun pendingRemoteIds(): List<Int>

    @Query("DELETE FROM collection_items WHERE pending = 0 AND remoteId NOT IN (:keepRemoteIds)")
    suspend fun deleteSyncedExcept(keepRemoteIds: List<Int>)

    @Query("SELECT * FROM collection_items WHERE pending = 1 ORDER BY localId")
    suspend fun pendingItems(): List<CollectionItemEntity>

    @Query("DELETE FROM collection_items WHERE localId = :localId")
    suspend fun deleteByLocalId(localId: Int)

    @Query("UPDATE collection_items SET quantity = :quantity, condition = :condition, pending = 1 WHERE localId = :localId")
    suspend fun updateItem(localId: Int, quantity: Int, condition: String)

    @Query("UPDATE collection_items SET deleted = 1, pending = 1 WHERE localId = :localId")
    suspend fun markDeleted(localId: Int)

    @Query("SELECT * FROM collection_items WHERE localId = :localId")
    suspend fun findByLocalId(localId: Int): CollectionItemEntity?
}
