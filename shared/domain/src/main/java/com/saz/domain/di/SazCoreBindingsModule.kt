package com.saz.domain.di

import com.saz.domain.features.Features
import com.saz.domain.features.SazFeatures
import dagger.Binds
import dagger.Module
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface SazCoreBindingsModule {
    @Binds
    fun bindFeatures(features: SazFeatures): Features
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface FeaturesEntryPoint {
    fun getFeatures(): Features
}
