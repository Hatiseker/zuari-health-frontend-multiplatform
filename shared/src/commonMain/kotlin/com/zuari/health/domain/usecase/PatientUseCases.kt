package com.zuari.health.domain.usecase

import com.zuari.health.data.repository.PatientRepositoryContract
import com.zuari.health.domain.model.DomainResult
import com.zuari.health.domain.model.Patient
import com.zuari.health.domain.model.PatientContact
import kotlinx.coroutines.flow.Flow

class GetPatientsUseCase(private val repo: PatientRepositoryContract) {
    fun observe(): Flow<List<Patient>> = repo.observePatients()
    suspend fun refresh(): DomainResult<List<Patient>> = repo.refreshPatients()
}

class GetPatientUseCase(private val repo: PatientRepositoryContract) {
    suspend operator fun invoke(id: String): DomainResult<Patient> = repo.getPatient(id)
}

class CreatePatientUseCase(private val repo: PatientRepositoryContract) {
    suspend operator fun invoke(
        firstName: String, lastName: String,
        dateOfBirth: String? = null, gender: String? = null,
        bloodGroup: String? = null, ethnicity: String? = null,
        smokingStatus: String? = null, alcoholUse: String? = null,
        lmpDate: String? = null, otherHistoryNotes: String? = null,
        address1: String? = null, address2: String? = null,
        city: String? = null, state: String? = null,
        postalCode: String? = null, country: String? = null,
        phone: String? = null, email: String? = null
    ): DomainResult<Patient> {
        if (firstName.isBlank()) return DomainResult.Error("First name is required")
        if (lastName.isBlank()) return DomainResult.Error("Last name is required")
        return repo.createPatient(
            firstName = firstName.trim(), lastName = lastName.trim(),
            dateOfBirth = dateOfBirth, gender = gender,
            bloodGroup = bloodGroup, ethnicity = ethnicity,
            smokingStatus = smokingStatus, alcoholUse = alcoholUse,
            lmpDate = lmpDate, otherHistoryNotes = otherHistoryNotes,
            address1 = address1, address2 = address2,
            city = city, state = state, postalCode = postalCode,
            country = country, phone = phone, email = email
        )
    }
}

class UpdatePatientUseCase(private val repo: PatientRepositoryContract) {
    suspend operator fun invoke(
        id: String,
        firstName: String, lastName: String,
        dateOfBirth: String? = null, gender: String? = null,
        bloodGroup: String? = null, ethnicity: String? = null,
        smokingStatus: String? = null, alcoholUse: String? = null,
        lmpDate: String? = null, otherHistoryNotes: String? = null
    ): DomainResult<Patient> {
        if (firstName.isBlank()) return DomainResult.Error("First name is required")
        return repo.updatePatient(
            id = id, firstName = firstName.trim(), lastName = lastName.trim(),
            dateOfBirth = dateOfBirth, gender = gender, bloodGroup = bloodGroup,
            ethnicity = ethnicity, smokingStatus = smokingStatus, alcoholUse = alcoholUse,
            lmpDate = lmpDate, otherHistoryNotes = otherHistoryNotes
        )
    }
}

class DeletePatientUseCase(private val repo: PatientRepositoryContract) {
    suspend operator fun invoke(id: String): DomainResult<Unit> = repo.deletePatient(id)
}

class UploadPatientPhotoUseCase(private val repo: PatientRepositoryContract) {
    suspend operator fun invoke(patientId: String, bytes: ByteArray, filename: String): DomainResult<Unit> =
        repo.uploadPhoto(patientId, bytes, filename)
}

class GetPrimaryContactUseCase(private val repo: PatientRepositoryContract) {
    suspend operator fun invoke(patientId: String): DomainResult<PatientContact> =
        repo.getPrimaryContact(patientId)
}

class UpdateContactUseCase(private val repo: PatientRepositoryContract) {
    suspend operator fun invoke(
        contactId: String,
        address1: String? = null, address2: String? = null,
        city: String? = null, state: String? = null,
        postalCode: String? = null, country: String? = null,
        phone: String? = null, email: String? = null
    ): DomainResult<PatientContact> = repo.updateContact(
        contactId = contactId, address1 = address1, address2 = address2,
        city = city, state = state, postalCode = postalCode,
        country = country, phone = phone, email = email
    )
}
