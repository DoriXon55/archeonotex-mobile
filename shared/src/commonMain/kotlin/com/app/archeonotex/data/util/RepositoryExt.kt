package com.app.archeonotex.data.util

import com.app.archeonotex.data.AppPreferences
import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.error.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withContext

inline fun <T> AppPreferences.withUser(
    action: (userId: String) -> Result<T, DataError.Local>
) : Result<T, DataError.Local> {
    val userId = this.activeUserId ?: return Result.Error(DataError.Local.NOT_FOUND)
    return action(userId)
}

inline fun <T> AppPreferences.withUserFlowList(
    action: (userId: String) -> Flow<List<T>>
): Flow<List<T>> {
    val userId = this.activeUserId ?: return flowOf(emptyList())
    return action(userId)
}

inline fun <T> AppPreferences.withUserFlow(
    action: (userId: String) -> Flow<T?>
): Flow<T?> {
    val userId = this.activeUserId ?: return flowOf(null)
    return action(userId)
}

suspend inline fun AppPreferences.writeAsUser(
    dispatcher: CoroutineDispatcher,
    crossinline block: (userId: String) -> Unit
): EmptyResult<DataError.Local> = withContext(dispatcher) {
    withUser { userId ->
        try {
            block(userId)
            Result.Success(Unit)
        } catch (_: Exception) {
            Result.Error(DataError.Local.UNKNOWN)
        }
    }
}
