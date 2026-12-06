package com.upchiapas.kahu.domain.repository

import com.upchiapas.kahu.domain.entity.ClinicInfoEntity
import org.springframework.data.jpa.repository.JpaRepository

interface ClinicInfoRepository : JpaRepository<ClinicInfoEntity, Long>
