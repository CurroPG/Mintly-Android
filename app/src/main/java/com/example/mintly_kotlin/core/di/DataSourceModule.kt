package com.example.mintly_kotlin.core.di

import com.example.mintly_kotlin.data.local.AuthDataStore
import com.example.mintly_kotlin.data.local.AuthLocalDatasource
import com.example.mintly_kotlin.data.local.CartLocalDatasource
import com.example.mintly_kotlin.data.local.CartRoomDatasource
import com.example.mintly_kotlin.data.local.CatalogLocalDatasource
import com.example.mintly_kotlin.data.local.CatalogRoomDatasource
import com.example.mintly_kotlin.data.local.CollectionLocalDatasource
import com.example.mintly_kotlin.data.local.CollectionRoomDatasource
import com.example.mintly_kotlin.data.local.SettingsDataStore
import com.example.mintly_kotlin.data.local.SettingsDatasource
import com.example.mintly_kotlin.data.remote.AuthRemoteDatasource
import com.example.mintly_kotlin.data.remote.AuthRetrofitDatasource
import com.example.mintly_kotlin.data.remote.CatalogRemoteDatasource
import com.example.mintly_kotlin.data.remote.CatalogRetrofitDatasource
import com.example.mintly_kotlin.data.remote.CollectionRemoteDatasource
import com.example.mintly_kotlin.data.remote.CollectionRetrofitDatasource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataSourceModule {

    @Binds
    @Singleton
    abstract fun bindCatalogRemoteDatasource(
        impl: CatalogRetrofitDatasource
    ): CatalogRemoteDatasource

    @Binds
    @Singleton
    abstract fun bindCatalogLocalDatasource(
        impl: CatalogRoomDatasource
    ): CatalogLocalDatasource

    @Binds
    @Singleton
    abstract fun bindCartLocalDatasource(
        impl: CartRoomDatasource
    ): CartLocalDatasource

    @Binds
    @Singleton
    abstract fun bindCollectionRemoteDatasource(
        impl: CollectionRetrofitDatasource
    ): CollectionRemoteDatasource

    @Binds
    @Singleton
    abstract fun bindCollectionLocalDatasource(
        impl: CollectionRoomDatasource
    ): CollectionLocalDatasource

    @Binds
    @Singleton
    abstract fun bindAuthRemoteDatasource(
        impl: AuthRetrofitDatasource
    ): AuthRemoteDatasource

    @Binds
    @Singleton
    abstract fun bindAuthLocalDatasource(
        impl: AuthDataStore
    ): AuthLocalDatasource

    @Binds
    @Singleton
    abstract fun bindSettingsDatasource(
        impl: SettingsDataStore
    ): SettingsDatasource

}