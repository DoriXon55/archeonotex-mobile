package com.app.archeonotex.presentation.ui.site.details

sealed interface SiteDetailsAction {
    data object OnDeleteConfirm : SiteDetailsAction
}