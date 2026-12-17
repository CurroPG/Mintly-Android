package com.example.mintly_kotlin.data.remote

import java.io.IOException
import javax.inject.Inject

class CollectionRetrofitDatasource @Inject constructor(
    private val api: MintlyApi
) : CollectionRemoteDatasource {

    override suspend fun readCollectionPage(page: Int, limit: Int): CollectionPageDto {
        val response = api.readCollectionPage(page, limit)

        if (!response.isSuccessful) {
            throw ApiException(response.code(), "El backend respondió ${response.code()} al pedir la colección")
        }

        return response.body() ?: throw IOException("El backend devolvió una respuesta vacía")
    }

    override suspend fun addItem(request: AddCollectionItemRequest): CollectionItemDto {
        val response = api.addCollectionItem(request)

        if (!response.isSuccessful) {
            throw ApiException(response.code(), "El backend respondió ${response.code()} al añadir la carta")
        }

        return response.body() ?: throw IOException("El backend devolvió una respuesta vacía")
    }

    override suspend fun updateItem(remoteId: Int, request: UpdateCollectionItemRequest): CollectionItemDto {
        val response = api.updateCollectionItem(remoteId, request)

        if (!response.isSuccessful) {
            throw ApiException(response.code(), "El backend respondió ${response.code()} al cambiar la carta")
        }

        return response.body() ?: throw IOException("El backend devolvió una respuesta vacía")
    }

    override suspend fun deleteItem(remoteId: Int) {
        val response = api.deleteCollectionItem(remoteId)

        if (!response.isSuccessful && response.code() != 404) {
            throw ApiException(response.code(), "El backend respondió ${response.code()} al borrar la carta")
        }
    }
}
