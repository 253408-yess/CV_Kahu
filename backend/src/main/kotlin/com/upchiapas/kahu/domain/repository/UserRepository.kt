package com.upchiapas.kahu.domain.repository

import com.upchiapas.kahu.domain.entity.UserEntity
import com.upchiapas.kahu.domain.entity.UserRole
import org.springframework.data.jpa.repository.JpaRepository

interface UserRepository : JpaRepository<UserEntity, Long> {
    fun findByEmailIgnoreCase(email: String): UserEntity?
    fun existsByEmailIgnoreCase(email: String): Boolean
    fun findByRole(role: UserRole): List<UserEntity>
}
