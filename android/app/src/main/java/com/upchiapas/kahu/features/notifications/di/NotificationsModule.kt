package com.upchiapas.kahu.features.notifications.di

import com.upchiapas.kahu.features.notifications.data.repository.ApiDeviceRepository
import com.upchiapas.kahu.features.notifications.data.repository.NoopFcmTokenProvider
import com.upchiapas.kahu.features.notifications.domain.repository.DeviceRepository
import com.upchiapas.kahu.features.notifications.domain.repository.FcmTokenProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NotificationsModule {

    @Binds
    @Singleton
    abstract fun bindDeviceRepository(impl: ApiDeviceRepository): DeviceRepository

    // Cambiar por FirebaseFcmTokenProvider cuando exista google-services.json (docs/FCM.md).
    @Binds
    @Singleton
    abstract fun bindFcmTokenProvider(impl: NoopFcmTokenProvider): FcmTokenProvider
}
