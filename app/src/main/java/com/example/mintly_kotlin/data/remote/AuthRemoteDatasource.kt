package com.example.mintly_kotlin.data.remote

interface AuthRemoteDatasource {
    suspend fun login(email: String, password: String): String
}