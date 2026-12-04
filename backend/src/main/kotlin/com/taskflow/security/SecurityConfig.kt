package com.taskflow.security

import com.taskflow.config.JwtFilter
import com.taskflow.service.UserDetailService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.AuthenticationProvider
import org.springframework.security.authentication.dao.DaoAuthenticationProvider
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
import org.springframework.web.cors.CorsConfigurationSource

@EnableWebSecurity
@Configuration
class SecurityConfig(
    private val userDetailService: UserDetailService,
    private val corsConfigurationSource: CorsConfigurationSource,
    private val jwtFilter: JwtFilter,
    private val bcryptPasswordEncoder: BCryptPasswordEncoder
) {
    @Bean
    fun authenticationProvider(): AuthenticationProvider {
        return DaoAuthenticationProvider(userDetailService).apply {
            setPasswordEncoder(bcryptPasswordEncoder)
        }
    }

    @Bean
    fun filterChain(httpSecurity: HttpSecurity) : SecurityFilterChain{
        return httpSecurity
            .csrf { csrfConfigurer -> csrfConfigurer.disable() }
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .authorizeHttpRequests { requests ->
                requests
                    .requestMatchers("/auth/**").permitAll()
                    .anyRequest().authenticated()
            }
            .formLogin { it.disable() }
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter::class.java)
            .build()
    }

    @Bean
    fun authenticationManager(config: AuthenticationConfiguration): AuthenticationManager {
        return config.authenticationManager
    }

}