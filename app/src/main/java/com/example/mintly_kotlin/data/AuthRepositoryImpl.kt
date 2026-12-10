package com.example.mintly_kotlin.data

import com.example.mintly_kotlin.data.local.AuthLocalDatasource
import com.example.mintly_kotlin.data.remote.AuthRemoteDatasource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val remote: AuthRemoteDatasource,
    private val local: AuthLocalDatasource
) : AuthRepository {

    override val token: Flow<String?> = local.token

    override suspend fun login(email: String, password: String) {
        val token = remote.login(email, password)
        local.saveToken(token)
    }

    override suspend fun logout() {
        local.clearToken()
    }

    override suspend fun register(email: String, username: String, password: String) {
        val token = remote.register(email, username, password)
        local.saveToken(token)
    }
}