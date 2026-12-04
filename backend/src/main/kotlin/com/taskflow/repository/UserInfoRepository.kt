package com.taskflow.repository

import com.taskflow.model.UserInfo
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface UserInfoRepository : JpaRepository<UserInfo, UUID> {
    fun findByEmail(email: String): UserInfo?
}