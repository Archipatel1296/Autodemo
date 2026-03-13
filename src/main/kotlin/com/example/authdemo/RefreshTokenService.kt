package com.example.authdemo

import org.springframework.stereotype.Service
import java.time.Instant
import java.util.UUID

@Service
class RefreshTokenService(
    private val refreshTokenRepository: RefreshTokenRepository
) {

    private val refreshTokenValidityDays = 30L

    fun issue(user: UserEntity): RefreshTokenEntity {
        val token = RefreshTokenEntity(
            token = UUID.randomUUID().toString(),
            user = user,
            expiresAt = Instant.now().plusSeconds(60 * 60 * 24 * refreshTokenValidityDays),
            revoked = false
        )
        return refreshTokenRepository.save(token)
    }

    fun validate(token: String): RefreshTokenEntity {
        val rt = refreshTokenRepository.findByToken(token)
            .orElseThrow { IllegalArgumentException("Refresh token not found") }

        if (rt.revoked) throw IllegalStateException("Refresh token has been revoked")
        if (rt.expiresAt.isBefore(Instant.now())) throw IllegalStateException("Refresh token has expired")

        return rt
    }

    fun revoke(token: String) {
        val rt = refreshTokenRepository.findByToken(token)
            .orElseThrow { IllegalArgumentException("Refresh token not found") }

        val revoked = RefreshTokenEntity(
            id = rt.id,
            token = rt.token,
            user = rt.user,
            expiresAt = rt.expiresAt,
            revoked = true
        )
        refreshTokenRepository.save(revoked)
    }
}