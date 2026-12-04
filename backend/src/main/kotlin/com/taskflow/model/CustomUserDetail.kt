package com.taskflow.model

import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.userdetails.UserDetails

class CustomUserDetail(user: UserInfo) : UserDetails {

    private val userName: String = user.id.toString()
    private val password: String? = user.password

    override fun getAuthorities(): Collection<GrantedAuthority> = authorities

    override fun getPassword(): String? = password

    override fun getUsername(): String = userName
}