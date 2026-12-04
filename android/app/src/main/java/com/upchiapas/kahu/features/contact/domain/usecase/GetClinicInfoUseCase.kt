package com.upchiapas.kahu.features.contact.domain.usecase

import com.upchiapas.kahu.features.contact.domain.model.ClinicInfo
import com.upchiapas.kahu.features.contact.domain.repository.ContactRepository
import javax.inject.Inject

class GetClinicInfoUseCase @Inject constructor(
    private val repository: ContactRepository
) {
    operator fun invoke(): ClinicInfo = repository.getClinicInfo()
}
