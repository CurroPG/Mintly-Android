package com.example.mintly_kotlin.data.remote

interface CatalogRemoteDatasource {

    suspend fun readCardsPage(page: Int, limit: Int): CardsPageDto
}