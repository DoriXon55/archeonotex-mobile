package com.app.archeonotex.domain.repository.user

import com.app.archeonotex.domain.error.AccountError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.model.GoogleIdentity
import com.app.archeonotex.domain.model.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    fun getActiveUser(): Flow<User>

    suspend fun signInWithGoogle(identity: GoogleIdentity) : EmptyResult<AccountError>

    suspend fun signOutGoogle(): EmptyResult<AccountError>


}