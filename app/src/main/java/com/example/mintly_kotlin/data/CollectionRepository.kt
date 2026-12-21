package com.example.mintly_kotlin.data

import kotlinx.coroutines.flow.Flow

interface CollectionRepository {

    fun observeCollection(): Flow<List<CollectionItem>>

    suspend fun refresh(): Boolean

    suspend fun loadPage(page: Int): Boolean

    suspend fun addCard(card: Card, quantity: Int, condition: String)

    suspend fun updateItem(localId: Int, quantity: Int, condition: String)

    suspend fun removeItem(localId: Int)
}
