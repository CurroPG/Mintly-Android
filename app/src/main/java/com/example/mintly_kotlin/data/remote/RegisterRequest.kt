package com.example.mintly_kotlin.data.remote

data class RegisterRequest(
    val email: String,
    val username: String,
    val password: String
)