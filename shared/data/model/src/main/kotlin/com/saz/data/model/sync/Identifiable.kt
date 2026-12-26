package com.saz.data.model.sync

interface Identifiable<ID : UniqueId> {
    val id: ID
}
