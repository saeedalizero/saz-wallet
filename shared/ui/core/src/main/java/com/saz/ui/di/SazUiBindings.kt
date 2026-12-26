package com.saz.ui.di

import com.saz.ui.time.DevicePreferences
import com.saz.ui.time.TimeFormatter
import com.saz.ui.time.impl.AndroidDateTimePicker
import com.saz.ui.time.impl.AndroidDevicePreferences
import com.saz.ui.time.impl.DateTimePicker
import com.saz.ui.time.impl.SazTimeFormatter
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface SazUiBindings {
    @Binds
    fun timeFormatter(impl: SazTimeFormatter): TimeFormatter

    @Binds
    fun deviceTimePreferences(impl: AndroidDevicePreferences): DevicePreferences

    @Binds
    fun dateTimePicker(impl: AndroidDateTimePicker): DateTimePicker
}