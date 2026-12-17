package com.example.mintly_kotlin.data

import kotlinx.coroutines.flow.Flow

interface CollectionRepository {

    fun observeCollection(): Flow<List<CollectionItem>>

    suspend fun refresh(): Boolean

    suspend fun loadPage(page: Int): Boolean
}
