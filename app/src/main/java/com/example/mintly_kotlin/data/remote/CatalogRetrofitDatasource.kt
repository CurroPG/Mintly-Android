package com.example.mintly_kotlin.data.remote

import java.io.IOException
import javax.inject.Inject

class CatalogRetrofitDatasource @Inject constructor(
    private val api: MintlyApi
) : CatalogRemoteDatasource {

    override suspend fun readCardsPage(page: Int, limit: Int): CardsPageDto {
        val response = api.readCardsPage(page, limit)

        if (!response.isSuccessful) {
            throw IOException("El backend respondió ${response.code()} al pedir las cartas")
        }

        return response.body() ?: throw IOException("El backend devolvió una respuesta vacía")
    }
}