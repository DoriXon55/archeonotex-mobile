package com.app.archeonotex.domain.repository.user

import com.app.archeonotex.domain.model.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    fun getActiveUser(): Flow<User>
}