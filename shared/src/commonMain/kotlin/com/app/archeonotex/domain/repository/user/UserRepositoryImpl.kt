package com.app.archeonotex.domain.repository.user

import com.app.archeonotex.domain.model.User
import kotlinx.coroutines.flow.Flow

class UserRepositoryImpl : UserRepository {
    override fun getActiveUser(): Flow<User> {
        TODO("Not yet implemented")
    }
}