package com.example.multibankgroupinterviewproject.di

import com.example.multibankgroupinterviewproject.data.StockRepository
import com.example.multibankgroupinterviewproject.data.StockRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .build()
    }

    @Provides
    @Singleton
    fun provideStockRepository(
        okHttpClient: OkHttpClient
    ): StockRepository {
        return StockRepositoryImpl(okHttpClient)
    }
}

