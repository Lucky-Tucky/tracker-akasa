package com.taskflow.service

import com.taskflow.dto.request.LoginRequest
import com.taskflow.dto.request.RegisterRequest
import com.taskflow.dto.response.AuthResponse
import com.taskflow.dto.response.UserSummary
import com.taskflow.exception.EmailAlreadyExistsException
import com.taskflow.model.CustomUserDetail
import com.taskflow.model.UserInfo
import com.taskflow.repository.UserInfoRepository
import com.taskflow.security.AuthUtils
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class AuthService(
    private val userInfoRepository: UserInfoRepository,
    private val passwordEncoder: PasswordEncoder,
    private val authUtils: AuthUtils
) {

    companion object {
        private const val TOKEN_EXPIRY_MINUTES: Long = 60
    }

    @Transactional
    fun register(request: RegisterRequest): AuthResponse {
        userInfoRepository.findByEmail(request.email)?.let {
            throw EmailAlreadyExistsException(request.email)
        }

        val saved = userInfoRepository.save(
            UserInfo(
                name = request.name.trim(),
                email = request.email.trim().lowercase(),
                password = passwordEncoder.encode(request.password)
            )
        )

        return buildResponse(saved)
    }

    @Transactional(readOnly = true)
    fun login(request: LoginRequest): AuthResponse {
        val user = userInfoRepository.findByEmail(request.email.trim().lowercase())
            ?: throw BadCredentialsException("Invalid email or password")

        if (!passwordEncoder.matches(request.password, user.password)) {
            throw BadCredentialsException("Invalid email or password")
        }

        return buildResponse(user)
    }

    private fun buildResponse(user: UserInfo): AuthResponse {
        val token = authUtils.generateJwtToken(
            user = CustomUserDetail(user),
            expiryTime = TOKEN_EXPIRY_MINUTES
        )
        return AuthResponse(
            token = token,
            user = UserSummary(
                id = user.id!!,
                name = user.name,
                email = user.email
            )
        )
    }
}
