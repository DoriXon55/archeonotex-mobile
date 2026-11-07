package com.app.archeonotex.domain.model.dtos.site

data class NewSite(
    val projectId: String,
    val locality: String,
    val name: String? = null,
    val localityNumber: String? = null,
    val azpArea: String? = null,
    val azpNumber: String? = null,
    val description: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
)