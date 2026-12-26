package com.saz.wallet.migrations

interface Migration {
    val key: String

    suspend fun migrate()
}
