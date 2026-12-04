package com.example.mintly_kotlin.data.remote

data class CardsPageDto(
    val data: List<CardDto>,
    val page: Int,
    val limit: Int,
    val total: Int
)