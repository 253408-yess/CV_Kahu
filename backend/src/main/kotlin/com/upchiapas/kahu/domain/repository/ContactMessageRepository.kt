package com.upchiapas.kahu.domain.repository

import com.upchiapas.kahu.domain.entity.ContactMessageEntity
import org.springframework.data.jpa.repository.JpaRepository

interface ContactMessageRepository : JpaRepository<ContactMessageEntity, Long> {
    fun findByIsReadFalseOrderByCreatedAtDesc(): List<ContactMessageEntity>
}
