package com.taskflow.service

import com.taskflow.model.CustomUserDetail
import com.taskflow.repository.UserInfoRepository
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service

@Service
class UserDetailService(
    private val userInfoRepository : UserInfoRepository
) : UserDetailsService {

    override fun loadUserByUsername(username: String): UserDetails {
        val user = userInfoRepository.findByEmail(username)
            ?: throw UsernameNotFoundException("User Name Not Found")

        return CustomUserDetail(user)
    }


}