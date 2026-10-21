package com.app.archeonotex.domain.model.dtos.sync

import kotlin.time.Instant

data class SyncOverview(
    val canSync: Boolean = false,
    val pendingCount: Int = 0,
    val rejectedCount: Int = 0,
    val conflictCount: Int = 0,
    val lastSyncAt: Instant? = null
)