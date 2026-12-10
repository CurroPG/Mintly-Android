package com.example.mintly_kotlin.data

import kotlinx.coroutines.flow.Flow

interface AuthRepository {

    val token: Flow<String?>

    suspend fun login(email: String, password: String)

    suspend fun register(email: String, username: String, password: String)

    suspend fun logout()
}