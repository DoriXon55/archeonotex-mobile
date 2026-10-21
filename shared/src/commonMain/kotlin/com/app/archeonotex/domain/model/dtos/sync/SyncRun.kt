package com.app.archeonotex.domain.model.dtos.sync

import com.app.archeonotex.data.sync.SyncReport
import kotlin.time.Instant

data class SyncRun(
    val isRunning: Boolean = false,
    val lastReport: SyncReport? = null,
    val finishedAt: Instant? = null
)