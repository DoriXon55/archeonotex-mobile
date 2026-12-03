package com.app.archeonotex.presentation.ui.site.create

import com.app.archeonotex.domain.model.GeoPoint
import org.jetbrains.compose.resources.StringResource

data class CreateSiteState(
    val locality: String = "",
    val name: String = "",
    val localityNumber: String = "",
    val azpArea: String = "",
    val azpNumber: String = "",
    val description: String = "",
    val location: GeoPoint? = null,
    val isLocating: Boolean = false,
    val localityError: StringResource? = null,
    val isSaving: Boolean = false,
    val isEditMode: Boolean = false,
    val isLoading: Boolean = false,
)