package com.example.mintly_kotlin.data.remote

data class CollectionPageDto(
    val data: List<CollectionItemDto>,
    val page: Int,
    val limit: Int,
    val total: Int
)
