package com.saz.search

sealed interface SearchEvent {
    data class Search(val query: String) : SearchEvent
}
