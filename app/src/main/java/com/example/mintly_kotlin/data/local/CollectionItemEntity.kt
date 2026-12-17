package com.example.mintly_kotlin.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.mintly_kotlin.data.Card
import com.example.mintly_kotlin.data.CollectionItem

@Entity(
    tableName = "collection_items",
    indices = [Index(value = ["remoteId"], unique = true)]
)
data class CollectionItemEntity(
    @PrimaryKey(autoGenerate = true)
    val localId: Int = 0,
    val remoteId: Int? = null,
    val quantity: Int,
    val condition: String,
    val addedAt: String,
    val cardId: Int,
    val cardName: String,
    val cardImageUrl: String? = null,
    val cardRarity: String? = null,
    val cardMarketPrice: Double? = null,
    val pending: Boolean = false,
    val deleted: Boolean = false
)

fun CollectionItemEntity.toModel(): CollectionItem {
    return CollectionItem(
        localId = this.localId,
        remoteId = this.remoteId,
        card = Card(
            id = this.cardId,
            name = this.cardName,
            price = this.cardMarketPrice,
            imageUrl = this.cardImageUrl,
            rarity = this.cardRarity ?: ""
        ),
        quantity = this.quantity,
        condition = this.condition,
        pending = this.pending
    )
}
