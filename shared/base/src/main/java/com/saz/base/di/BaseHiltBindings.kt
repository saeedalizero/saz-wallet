package com.saz.base.di

import com.saz.base.resource.AndroidResourceProvider
import com.saz.base.resource.ResourceProvider
import com.saz.base.threading.DispatchersProvider
import com.saz.base.threading.SazDispatchersProvider
import com.saz.base.time.TimeConverter
import com.saz.base.time.TimeProvider
import com.saz.base.time.impl.DeviceTimeProvider
import com.saz.base.time.impl.StandardTimeConverter
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface BaseHiltBindings {
    @Binds
    fun dispatchersProvider(impl: SazDispatchersProvider): DispatchersProvider

    @Binds
    fun bindTimezoneProvider(impl: DeviceTimeProvider): TimeProvider

    @Binds
    fun bindTimeConverter(impl: StandardTimeConverter): TimeConverter

    @Binds
    fun resourceProvider(impl: AndroidResourceProvider): ResourceProvider
}