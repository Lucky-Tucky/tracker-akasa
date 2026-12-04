package com.taskflow.config

import com.taskflow.model.CustomUserDetail
import com.taskflow.repository.UserInfoRepository
import com.taskflow.security.AuthUtils
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtFilter(
    private val authUtils: AuthUtils,
    private val userInfoRepository: UserInfoRepository
) : OncePerRequestFilter() {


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

        val id = authUtils.getJwtClaim(token)
        if (id.isNullOrBlank()) {
            filterChain.doFilter(request, response)
            return
        }

        val user = userInfoRepository.findById(id as org.hibernate.validator.constraints.UUID).orElse(null)
        if (user == null) {
            filterChain.doFilter(request, response)
            return
        }

        val customUserDetail = CustomUserDetail(user)
        val authToken = UsernamePasswordAuthenticationToken(
            customUserDetail,
            null,
        )
        SecurityContextHolder.getContext().authentication = authToken

        filterChain.doFilter(request, response)
    }
}