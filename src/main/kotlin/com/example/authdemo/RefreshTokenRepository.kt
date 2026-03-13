package com.example.authdemo

import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional

interface RefreshTokenRepository : JpaRepository<RefreshTokenEntity, String> {
    fun findByToken(token: String): Optional<RefreshTokenEntity>
    fun deleteByUser(user: UserEntity)
}