package com.app.archeonotex.data.util

import com.app.archeonotex.data.AppPreferences
import com.app.archeonotex.db.ArcheoNoteX
import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.error.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException
import kotlin.uuid.Uuid

internal class EntityNotFoundException : RuntimeException()
internal fun notFound() : Nothing = throw EntityNotFoundException()
internal class DuplicateException : RuntimeException()
internal fun duplicate(): Nothing = throw DuplicateException()


internal fun newEntityId(): String = Uuid.random().toString()



internal suspend fun ArcheoNoteX.writeAsUser(
    preferences: AppPreferences,
    dispatcher: CoroutineDispatcher,
    block: (userId: String) -> Unit
) : EmptyResult<DataError.Local> = withContext(dispatcher)
{
    val userId = preferences.activeUserId ?: return@withContext Result.Error(DataError.Local.NOT_FOUND)
    try {
        transaction { block(userId) }
        Result.Success(Unit)
    } catch (e: CancellationException){
        throw e
    } catch (_: EntityNotFoundException){
        Result.Error(DataError.Local.NOT_FOUND)
    } catch (_: DuplicateException){
        Result.Error(DataError.Local.DUPLICATE)
    } catch (_: Exception){
        Result.Error(DataError.Local.UNKNOWN)
    }
}

internal suspend fun <T> readAsUser(
    preferences: AppPreferences,
    dispatcher: CoroutineDispatcher,
    block: (userId: String) -> T,
): Result<T, DataError.Local> = withContext(dispatcher) {
    val userId = preferences.activeUserId
        ?: return@withContext Result.Error(DataError.Local.NOT_FOUND)
    try {
        Result.Success(block(userId))
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        Result.Error(DataError.Local.UNKNOWN)
    }
}
