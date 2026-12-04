package com.upchiapas.kahu.features.contact.di

import com.upchiapas.kahu.features.contact.data.repository.InMemoryContactRepository
import com.upchiapas.kahu.features.contact.domain.repository.ContactRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ContactModule {

    @Binds
    @Singleton
    abstract fun bindContactRepository(
        impl: InMemoryContactRepository
    ): ContactRepository
}
