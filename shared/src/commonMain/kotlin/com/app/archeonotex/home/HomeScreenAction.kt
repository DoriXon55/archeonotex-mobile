package com.app.archeonotex.home

sealed interface HomeScreenAction {
    data class OnProfileClick(): HomeScreenAction
    data class OnSitesClick(): HomeScreenAction
    data class OnRemindersClick(): HomeScreenAction
}