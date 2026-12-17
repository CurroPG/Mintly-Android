package com.example.mintly_kotlin.data.remote

import com.example.mintly_kotlin.data.local.CollectionItemEntity

data class CollectionItemDto(
    val id: Int,
    val quantity: Int,
    val condition: String,
    val addedAt: String,
    val card: CardDto
)

fun CollectionItemDto.toEntity(): CollectionItemEntity {
    return CollectionItemEntity(
        remoteId = this.id,
        quantity = this.quantity,
        condition = this.condition,
        addedAt = this.addedAt,
        cardId = this.card.id,
        cardName = this.card.name,
        cardImageUrl = this.card.imageUrl,
        cardRarity = this.card.rarity,
        cardMarketPrice = this.card.marketPrice
    )
}
