package com.saz.releases

sealed interface ReleasesEvent {
    data object OnTryAgainClick : ReleasesEvent
}
