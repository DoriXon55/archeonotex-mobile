package com.app.archeonotex.presentation.ui.dashboard.model

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@ExperimentalUuidApi
data class ReminderUiItem (
    val id: Uuid,
    val title: String,
    val type: String
)