package com.app.archeonotex.presentation.ui.site.create

sealed interface CreateSiteAction {
    data class OnLocalityChange(val value: String) : CreateSiteAction
    data class OnNameChange(val value: String) : CreateSiteAction
    data class OnLocalityNumberChange(val value: String) : CreateSiteAction
    data class OnAzpAreaChange(val value: String) : CreateSiteAction
    data class OnAzpNumberChange(val value: String) : CreateSiteAction
    data class OnDescriptionChange(val value: String) : CreateSiteAction
    data object OnAddLocationClick : CreateSiteAction
    data object OnRemoveLocationClick : CreateSiteAction
    data object OnSaveClick : CreateSiteAction
}