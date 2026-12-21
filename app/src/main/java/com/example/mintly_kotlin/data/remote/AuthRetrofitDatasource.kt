package com.example.mintly_kotlin.data.remote

import java.io.IOException
import javax.inject.Inject

class AuthRetrofitDatasource @Inject constructor(
    private val api: MintlyApi
) : AuthRemoteDatasource {

    override suspend fun login(email: String, password: String): String {
        val response = api.login(LoginRequest(email, password))

        if (response.code() == 401) {
            throw InvalidCredentialsException()
        }
        if (!response.isSuccessful) {
            throw IOException("El backend respondió ${response.code()} al iniciar sesión")
        }

        val body = response.body() ?: throw IOException("El backend no devolvió el token")
        return body.token
    }

    override suspend fun register(email: String, username: String, password: String): String {
        val response = api.register(RegisterRequest(email, username, password))

        if (response.code() == 409) {
            throw EmailAlreadyRegisteredException()
        }
        if (response.code() == 400) {
            throw InvalidRegisterDataException()
        }
        if (!response.isSuccessful) {
            throw IOException("El backend respondió ${response.code()} al registrarse")
        }

        val body = response.body() ?: throw IOException("El backend no devolvió el token")
        return body.token
    }
}