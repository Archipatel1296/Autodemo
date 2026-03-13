package com.example.authdemo

import org.springframework.http.ResponseEntity
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/auth")
class AuthController(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtService: JwtService,
    private val refreshTokenService: RefreshTokenService
) {

    @PostMapping("/register")
    fun register(@RequestBody req: RegisterRequest): ResponseEntity<Any> {
        if (userRepository.findByEmail(req.email).isPresent) {
            return ResponseEntity.badRequest().body(mapOf("error" to "Email already used"))
        }

        val user = userRepository.save(
            UserEntity(
                email = req.email,
                passwordHash = passwordEncoder.encode(req.password)!!
            )
        )

        val access = jwtService.createAccessToken(user.id, user.email)
        val refresh = refreshTokenService.issue(user).token
        return ResponseEntity.ok(AuthResponse(accessToken = access, refreshToken = refresh))
    }

    @PostMapping("/login")
    fun login(@RequestBody req: LoginRequest): ResponseEntity<Any> {
        val user = userRepository.findByEmail(req.email).orElse(null)
            ?: return ResponseEntity.status(401).body(mapOf("error" to "Invalid credentials"))

        if (!passwordEncoder.matches(req.password, user.passwordHash)) {
            return ResponseEntity.status(401).body(mapOf("error" to "Invalid credentials"))
        }

        val access = jwtService.createAccessToken(user.id, user.email)
        val refresh = refreshTokenService.issue(user).token
        return ResponseEntity.ok(AuthResponse(accessToken = access, refreshToken = refresh))
    }

    @PostMapping("/refresh")
    fun refresh(@RequestBody req: RefreshRequest): ResponseEntity<Any> {
        val rt = refreshTokenService.validate(req.refreshToken)
        val user = rt.user
        val newAccess = jwtService.createAccessToken(user.id, user.email)
        return ResponseEntity.ok(mapOf("accessToken" to newAccess))
    }

    @PostMapping("/logout")
    fun logout(@RequestBody req: LogoutRequest): ResponseEntity<Any> {
        refreshTokenService.revoke(req.refreshToken)
        return ResponseEntity.ok(mapOf("status" to "logged out"))
    }

    @GetMapping("/ping")
    fun ping() = "auth ok"
}