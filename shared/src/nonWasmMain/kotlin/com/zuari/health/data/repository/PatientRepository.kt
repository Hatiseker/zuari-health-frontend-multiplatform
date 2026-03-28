package com.zuari.health.data.repository

import com.zuari.health.core.network.ApiResult
import com.zuari.health.data.datasource.PatientLocalDataSource
import com.zuari.health.data.datasource.PatientRemoteDataSource
import com.zuari.health.data.model.CreatePatientRequestDto
import com.zuari.health.data.model.PatientContactDto
import com.zuari.health.data.model.PatientDto
import com.zuari.health.data.model.UpdateContactRequestDto
import com.zuari.health.domain.model.DomainResult
import com.zuari.health.domain.model.Patient
import com.zuari.health.domain.model.PatientContact
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

class PatientRepository(
    private val remote: PatientRemoteDataSource,
    private val local: PatientLocalDataSource
) : PatientRepositoryContract {

    private val _patients = MutableStateFlow<List<Patient>>(emptyList())

    override fun observePatients(): Flow<List<Patient>> = _patients.asStateFlow()

    override suspend fun refreshPatients(): DomainResult<List<Patient>> {
        return when (val result = remote.getPatients()) {
            is ApiResult.Success -> {
                val patients = result.data.map { it.toDomain() }
                // Update local DB
                patients.forEach { p ->
                    local.insertOrReplace(
                        id = p.id,
                        firstName = p.firstName,
                        lastName = p.lastName,
                        dateOfBirth = p.dateOfBirth?.toString(),
                        gender = p.gender,
                        bloodGroup = p.bloodGroup,
                        ethnicity = p.ethnicity,
                        smokingStatus = p.smokingStatus,
                        alcoholUse = p.alcoholUse,
                        otherHistoryNotes = p.otherHistoryNotes
                    )
                }
                _patients.value = patients
                DomainResult.Success(patients)
            }
            is ApiResult.Error -> {
                // Fall back to local DB
                val localPatients = local.selectAll().map { row ->
                    Patient(
                        id = row.id,
                        firstName = row.firstName,
                        lastName = row.lastName,
                        dateOfBirth = row.dateOfBirth?.toLocalDateOrNull(),
                        gender = row.gender,
                        bloodGroup = row.bloodGroup,
                        ethnicity = row.ethnicity,
                        smokingStatus = row.smokingStatus,
                        alcoholUse = row.alcoholUse,
                        otherHistoryNotes = row.otherHistoryNotes,
                        createdAt = Instant.fromEpochMilliseconds(row.createdAt)
                    )
                }
                if (localPatients.isNotEmpty()) {
                    _patients.value = localPatients
                    DomainResult.Success(localPatients)
                } else {
                    DomainResult.Error(result.exception.message ?: "Failed to load patients")
                }
            }
        }
    }

    override suspend fun getPatient(id: String): DomainResult<Patient> =
        when (val result = remote.getPatient(id)) {
            is ApiResult.Success -> DomainResult.Success(result.data.toDomain())
            is ApiResult.Error -> DomainResult.Error(result.exception.message ?: "Failed to get patient")
        }

    override suspend fun createPatient(
        firstName: String, lastName: String,
        dateOfBirth: String?, gender: String?,
        bloodGroup: String?, ethnicity: String?,
        smokingStatus: String?, alcoholUse: String?,
        lmpDate: String?, otherHistoryNotes: String?,
        address1: String?, address2: String?,
        city: String?, state: String?,
        postalCode: String?, country: String?,
        phone: String?, email: String?
    ): DomainResult<Patient> {
        val request = CreatePatientRequestDto(
            firstName = firstName, lastName = lastName,
            dateOfBirth = dateOfBirth, gender = gender,
            bloodGroup = bloodGroup, ethnicity = ethnicity,
            smokingStatus = smokingStatus, alcoholUse = alcoholUse,
            lmpDate = lmpDate, otherHistoryNotes = otherHistoryNotes,
            address1 = address1, address2 = address2,
            city = city, state = state, postalCode = postalCode,
            country = country, phone = phone, email = email
        )
        return when (val result = remote.createPatient(request)) {
            is ApiResult.Success -> DomainResult.Success(result.data.toDomain())
            is ApiResult.Error -> DomainResult.Error(result.exception.message ?: "Failed to create patient")
        }
    }

    override suspend fun updatePatient(
        id: String,
        firstName: String, lastName: String,
        dateOfBirth: String?, gender: String?,
        bloodGroup: String?, ethnicity: String?,
        smokingStatus: String?, alcoholUse: String?,
        lmpDate: String?, otherHistoryNotes: String?
    ): DomainResult<Patient> {
        val request = CreatePatientRequestDto(
            firstName = firstName, lastName = lastName,
            dateOfBirth = dateOfBirth, gender = gender,
            bloodGroup = bloodGroup, ethnicity = ethnicity,
            smokingStatus = smokingStatus, alcoholUse = alcoholUse,
            lmpDate = lmpDate, otherHistoryNotes = otherHistoryNotes
        )
        return when (val result = remote.updatePatient(id, request)) {
            is ApiResult.Success -> DomainResult.Success(result.data.toDomain())
            is ApiResult.Error -> DomainResult.Error(result.exception.message ?: "Failed to update patient")
        }
    }

    override suspend fun deletePatient(id: String): DomainResult<Unit> {
        return when (val result = remote.deletePatient(id)) {
            is ApiResult.Success -> {
                local.deleteById(id)
                _patients.value = _patients.value.filter { it.id != id }
                DomainResult.Success(Unit)
            }
            is ApiResult.Error -> DomainResult.Error(result.exception.message ?: "Failed to delete patient")
        }
    }

    override suspend fun uploadPhoto(patientId: String, bytes: ByteArray, filename: String): DomainResult<Unit> =
        when (val result = remote.uploadPhoto(patientId, bytes, filename)) {
            is ApiResult.Success -> DomainResult.Success(Unit)
            is ApiResult.Error -> DomainResult.Error(result.exception.message ?: "Failed to upload photo")
        }

    override suspend fun getPrimaryContact(patientId: String): DomainResult<PatientContact> =
        when (val result = remote.getPrimaryContact(patientId)) {
            is ApiResult.Success -> DomainResult.Success(result.data.toDomain())
            is ApiResult.Error -> DomainResult.Error(result.exception.message ?: "Failed to get contact")
        }

    override suspend fun updateContact(
        contactId: String,
        address1: String?, address2: String?,
        city: String?, state: String?,
        postalCode: String?, country: String?,
        phone: String?, email: String?
    ): DomainResult<PatientContact> {
        val request = UpdateContactRequestDto(
            address1 = address1, address2 = address2,
            city = city, state = state, postalCode = postalCode,
            country = country, phone = phone, email = email
        )
        return when (val result = remote.updateContact(contactId, request)) {
            is ApiResult.Success -> DomainResult.Success(result.data.toDomain())
            is ApiResult.Error -> DomainResult.Error(result.exception.message ?: "Failed to update contact")
        }
    }
}

// ─── Mapping helpers ─────────────────────────────────────────────────────────

private fun PatientDto.toDomain(): Patient = Patient(
    id = id,
    firstName = firstName,
    lastName = lastName,
    dateOfBirth = dateOfBirth?.toLocalDateOrNull(),
    gender = gender,
    bloodGroup = bloodGroup,
    ethnicity = ethnicity,
    smokingStatus = smokingStatus,
    alcoholUse = alcoholUse,
    lmpDate = lmpDate?.toLocalDateOrNull(),
    otherHistoryNotes = otherHistoryNotes,
    createdAt = try {
        createdAt?.let { Instant.parse(it) } ?: Clock.System.now()
    } catch (e: Exception) { Clock.System.now() }
)

private fun PatientContactDto.toDomain(): PatientContact = PatientContact(
    id = id,
    address1 = address1,
    address2 = address2,
    city = city,
    state = state,
    postalCode = postalCode,
    country = country,
    phone = phone,
    email = email,
    isPrimary = isPrimary
)

private fun String.toLocalDateOrNull(): LocalDate? = try {
    val datePart = this.substringBefore('T')
    LocalDate.parse(datePart)
} catch (e: Exception) { null }
