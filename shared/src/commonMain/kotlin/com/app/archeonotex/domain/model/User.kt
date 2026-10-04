package com.app.archeonotex.domain.model

import com.app.archeonotex.db.UserEntity
import kotlin.time.Instant
import kotlin.uuid.Uuid

data class User (
    val id: Uuid,
    val email: String?,
    val fullName: String?,
    val provider: String,
    val providerId: String?,
    val subscription: String,
    val createdAt: Instant,
    val updatedAt: Instant
)

fun UserEntity.toDomain(): User {
    return User(
        id = Uuid.parse(this.id),
        email = this.email,
        fullName = this.full_name,
        provider = this.provider,
        providerId = this.provider_id,
        subscription = this.subscription,
        createdAt = this.created_at,
        updatedAt = this.updated_at
    )
}