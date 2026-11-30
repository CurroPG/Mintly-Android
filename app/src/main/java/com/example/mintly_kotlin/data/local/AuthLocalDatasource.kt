package com.example.mintly_kotlin.data.local

import kotlinx.coroutines.flow.Flow

interface AuthLocalDatasource {
    val token: Flow<String?>
    suspend fun saveToken(token: String)
    suspend fun clearToken()
}