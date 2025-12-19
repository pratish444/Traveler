package com.example.traveler.core.di

import com.example.traveler.customer.data.repository.CustomerRepositoryImpl
import com.example.traveler.customer.domain.repository.CustomerRepository
import com.example.traveler.owner.data.repository.OwnerRepositoryImpl
import com.example.traveler.owner.domain.repository.OwnerRepository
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
    abstract fun bindCustomerRepository(
        customerRepositoryImpl: CustomerRepositoryImpl
    ): CustomerRepository

    @Binds
    @Singleton
    abstract fun bindOwnerRepository(
        ownerRepositoryImpl: OwnerRepositoryImpl
    ): OwnerRepository
}