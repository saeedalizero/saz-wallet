package com.saz.wallet.di

import com.saz.domain.AppStarter
import com.saz.wallet.SazAppStarter
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class AppBindingsModule {
    @Binds
    abstract fun appStarter(appStarter: SazAppStarter): AppStarter
}
