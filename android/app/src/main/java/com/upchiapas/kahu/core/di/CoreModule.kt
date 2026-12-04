package com.upchiapas.kahu.core.di

import com.upchiapas.kahu.core.datastore.SessionPreferences
import com.upchiapas.kahu.core.datastore.SharedPrefsSessionPreferences
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CoreModule {

    @Binds
    @Singleton
    abstract fun bindSessionPreferences(
        impl: SharedPrefsSessionPreferences
    ): SessionPreferences
}
