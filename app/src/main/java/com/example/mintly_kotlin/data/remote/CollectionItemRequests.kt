package com.example.mintly_kotlin.data.remote

data class AddCollectionItemRequest(
    val cardId: Int,
    val quantity: Int,
    val condition: String
)

data class UpdateCollectionItemRequest(
    val quantity: Int? = null,
    val condition: String? = null
)
