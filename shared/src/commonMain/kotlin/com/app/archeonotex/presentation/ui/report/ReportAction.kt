package com.app.archeonotex.presentation.ui.report

sealed interface ReportAction {
    data object OnOpenClick : ReportAction
    data object OnShareClick : ReportAction

    data object OnDeleteConfirm : ReportAction
}