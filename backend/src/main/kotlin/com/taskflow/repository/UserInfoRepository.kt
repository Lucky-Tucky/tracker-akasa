package com.taskflow.repository

import com.taskflow.model.UserInfo
import org.hibernate.validator.constraints.UUID
import org.springframework.data.jpa.repository.JpaRepository

interface UserInfoRepository : JpaRepository<UserInfo, UUID> {
    fun findByEmail(email: String): UserInfo?
}