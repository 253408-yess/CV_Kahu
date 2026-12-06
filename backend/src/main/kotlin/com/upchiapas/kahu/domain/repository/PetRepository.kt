package com.upchiapas.kahu.domain.repository

import com.upchiapas.kahu.domain.entity.PetEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface PetRepository : JpaRepository<PetEntity, Long> {

    fun findByOwnerIdOrderByCreatedAtDesc(ownerId: Long): List<PetEntity>

    @Query(
        """
        SELECT p FROM PetEntity p
        JOIN FETCH p.owner o
        WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%'))
           OR LOWER(p.breed) LIKE LOWER(CONCAT('%', :query, '%'))
           OR LOWER(o.fullName) LIKE LOWER(CONCAT('%', :query, '%'))
        ORDER BY p.name ASC
        """
    )
    fun searchByPetOrOwner(@Param("query") query: String): List<PetEntity>
}
