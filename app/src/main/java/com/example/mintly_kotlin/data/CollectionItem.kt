package com.example.mintly_kotlin.data

data class CollectionItem(
    val localId: Int,
    val remoteId: Int?,
    val card: Card,
    val quantity: Int,
    val condition: String,
    val pending: Boolean
)
