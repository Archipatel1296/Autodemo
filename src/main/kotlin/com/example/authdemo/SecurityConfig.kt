package com.example.authdemo

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.web.SecurityFilterChain

@Configuration
class SecurityConfig {

    @Bean
    fun filterChain(http: HttpSecurity): SecurityFilterChain {
        println(">>> CUSTOM SecurityConfig ACTIVE <<<")

        http.csrf { it.disable() }
        http.formLogin { it.disable() }   // IMPORTANT
        http.httpBasic { it.disable() }   // IMPORTANT

        http.authorizeHttpRequests { auth ->
            auth.anyRequest().permitAll()
        }

        return http.build()
    }
}