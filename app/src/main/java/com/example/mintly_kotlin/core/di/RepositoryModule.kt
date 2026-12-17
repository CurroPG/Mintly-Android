package com.example.mintly_kotlin.core.di

import com.example.mintly_kotlin.data.AuthRepository
import com.example.mintly_kotlin.data.AuthRepositoryImpl
import com.example.mintly_kotlin.data.CartLocalRepository
import com.example.mintly_kotlin.data.CartRepository
import com.example.mintly_kotlin.data.CatalogRepository
import com.example.mintly_kotlin.data.CatalogRepositoryImpl
import com.example.mintly_kotlin.data.CollectionRepository
import com.example.mintly_kotlin.data.CollectionRepositoryImpl
import com.example.mintly_kotlin.data.SettingsRepository
import com.example.mintly_kotlin.data.SettingsRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCartRepository(
        impl: CartLocalRepository
    ): CartRepository

    @Binds
    @Singleton
    abstract fun bindCatalogRepository(
        impl: CatalogRepositoryImpl
    ): CatalogRepository

    @Binds
    @Singleton
    abstract fun bindCollectionRepository(
        impl: CollectionRepositoryImpl
    ): CollectionRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(
        impl: SettingsRepositoryImpl
    ): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: AuthRepositoryImpl
    ): AuthRepository

}
