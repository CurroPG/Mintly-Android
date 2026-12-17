package com.example.mintly_kotlin.data.remote

interface CollectionRemoteDatasource {

    suspend fun readCollectionPage(page: Int, limit: Int): CollectionPageDto

    suspend fun addItem(request: AddCollectionItemRequest): CollectionItemDto

    suspend fun updateItem(remoteId: Int, request: UpdateCollectionItemRequest): CollectionItemDto

    suspend fun deleteItem(remoteId: Int)
}
