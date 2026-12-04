package com.taskflow.config

import com.taskflow.model.CustomUserDetail
import com.taskflow.repository.UserInfoRepository
import com.taskflow.security.AuthUtils
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import java.util.UUID

@Component
class JwtFilter(
    private val authUtils: AuthUtils,
    private val userInfoRepository: UserInfoRepository
) : OncePerRequestFilter() {

    private val log = LoggerFactory.getLogger(JwtFilter::class.java)

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val authorization = request.getHeader("Authorization")

        if (authorization.isNullOrBlank() || !authorization.startsWith("Bearer ")) {
            filterChain.doFilter(request, response)
            return
        }

        val token = authorization.substringAfter("Bearer ").trim()
        if (token.isEmpty()) {
            filterChain.doFilter(request, response)
            return
        }

        val userIdClaim = try {
            authUtils.getJwtClaim(token)
        } catch (ex: Exception) {
            log.debug("Rejected JWT: {}", ex.message)
            filterChain.doFilter(request, response)
            return
        }
        if (userIdClaim.isNullOrBlank()) {
            filterChain.doFilter(request, response)
            return
        }

        val userId = try {
            UUID.fromString(userIdClaim)
        } catch (_: IllegalArgumentException) {
            filterChain.doFilter(request, response)
            return
        }
        val user = userInfoRepository.findById(userId).orElse(null)
        if (user == null) {
            filterChain.doFilter(request, response)
            return
        }

        val authToken = UsernamePasswordAuthenticationToken(
            CustomUserDetail(user),
            null,
            CustomUserDetail(user).authorities
        )
        SecurityContextHolder.getContext().authentication = authToken

        filterChain.doFilter(request, response)
    }
}
