package com.example.authdemo

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class MeController {
    @GetMapping("/me")
    fun me() = mapOf("message" to "You are authenticated ✅")
}