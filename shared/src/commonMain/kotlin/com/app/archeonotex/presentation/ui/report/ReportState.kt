package com.app.archeonotex.presentation.ui.report

import com.app.archeonotex.domain.model.Report

data class ReportState(
    val isLoading: Boolean = true,
    val report: Report? = null,
    val isDeleting: Boolean = false,
    val siteCount: Int? = null,
    val noteCount: Int? = null,
    val artifactCount: Int? = null,
)