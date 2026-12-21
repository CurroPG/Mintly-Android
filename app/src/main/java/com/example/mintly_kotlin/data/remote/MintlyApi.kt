package com.example.mintly_kotlin.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface MintlyApi {

    @GET("api/cards")
    suspend fun readCardsPage(
        @Query("page") page: Int,
        @Query("limit") limit: Int,
        @Query("q") query: String? = null
    ): Response<CardsPageDto>

    @GET("api/cards/{id}")
    suspend fun readCardById(
        @Path("id") id: Int
    ): Response<CardDto>

    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    @POST("api/auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<LoginResponse>

    @GET("api/collection")
    suspend fun readCollectionPage(
        @Query("page") page: Int,
        @Query("limit") limit: Int
    ): Response<CollectionPageDto>

    @POST("api/collection")
    suspend fun addCollectionItem(
        @Body request: AddCollectionItemRequest
    ): Response<CollectionItemDto>

    @PATCH("api/collection/{id}")
    suspend fun updateCollectionItem(
        @Path("id") id: Int,
        @Body request: UpdateCollectionItemRequest
    ): Response<CollectionItemDto>

    @DELETE("api/collection/{id}")
    suspend fun deleteCollectionItem(
        @Path("id") id: Int
    ): Response<Unit>
}
