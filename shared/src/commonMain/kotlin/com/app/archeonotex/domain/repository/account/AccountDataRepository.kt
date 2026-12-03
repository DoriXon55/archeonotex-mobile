package com.app.archeonotex.domain.repository.account

import com.app.archeonotex.domain.error.AccountError
import com.app.archeonotex.domain.error.EmptyResult


interface AccountDataRepository {
    suspend fun deleteServerAccount(): EmptyResult<AccountError>
    suspend fun deleteLocalData(): EmptyResult<AccountError>
}