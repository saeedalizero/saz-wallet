package com.saz.data.datastore

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

typealias SazDataStore = DataStore<Preferences>

val Context.dataStore: SazDataStore by preferencesDataStore(
    name = "saz_wallet_datastore_v1"
)

@Composable
fun datastore(): SazDataStore {
    return LocalContext.current.dataStore
}
