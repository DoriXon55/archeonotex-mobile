package com.app.archeonotex.data.sync

import com.app.archeonotex.data.sync.SyncOperation.CREATE
import com.app.archeonotex.data.sync.SyncOperation.DELETE
import com.app.archeonotex.data.sync.SyncOperation.UPDATE
import kotlin.test.Test
import kotlin.test.assertEquals


class SyncOperationMergeTest {

    @Test
    fun everyPendingAndRequestedPairGivesTheExpectedOperation() {
        val expected = mapOf(
            (CREATE to CREATE) to CREATE,
            (CREATE to UPDATE) to CREATE,
            (CREATE to DELETE) to DELETE,
            (UPDATE to CREATE) to UPDATE,
            (UPDATE to UPDATE) to UPDATE,
            (UPDATE to DELETE) to DELETE,
            (DELETE to CREATE) to DELETE,
            (DELETE to UPDATE) to DELETE,
            (DELETE to DELETE) to DELETE,
        )

        for ((pair, result) in expected) {
            val (pending, requested) = pair
            assertEquals(result, SyncOperation.merge(pending, requested), "merge($pending, $requested)")
        }
    }
}