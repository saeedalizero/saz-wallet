package com.saz.legacy.domain.action.settings

import com.saz.data.db.dao.write.WriteSettingsDao
import com.saz.frp.action.FPAction
import com.saz.legacy.datamodel.Settings
import javax.inject.Inject

class UpdateSettingsAct @Inject constructor(
    private val writeSettingsDao: WriteSettingsDao
) : FPAction<Settings, Settings>() {
    override suspend fun Settings.compose(): suspend () -> Settings = suspend {
        writeSettingsDao.save(this.toEntity())
        this
    }
}
