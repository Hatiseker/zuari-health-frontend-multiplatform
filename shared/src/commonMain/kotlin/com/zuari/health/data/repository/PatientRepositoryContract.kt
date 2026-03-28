package com.zuari.health.data.repository

import com.zuari.health.domain.model.DomainResult
import com.zuari.health.domain.model.Patient
import com.zuari.health.domain.model.PatientContact
import kotlinx.coroutines.flow.Flow

interface PatientRepositoryContract {
    fun observePatients(): Flow<List<Patient>>
    suspend fun refreshPatients(): DomainResult<List<Patient>>
    suspend fun getPatient(id: String): DomainResult<Patient>
    suspend fun createPatient(
        firstName: String, lastName: String,
        dateOfBirth: String? = null, gender: String? = null,
        bloodGroup: String? = null, ethnicity: String? = null,
        smokingStatus: String? = null, alcoholUse: String? = null,
        lmpDate: String? = null, otherHistoryNotes: String? = null,
        address1: String? = null, address2: String? = null,
        city: String? = null, state: String? = null,
        postalCode: String? = null, country: String? = null,
        phone: String? = null, email: String? = null
    ): DomainResult<Patient>
    suspend fun updatePatient(
        id: String,
        firstName: String, lastName: String,
        dateOfBirth: String? = null, gender: String? = null,
        bloodGroup: String? = null, ethnicity: String? = null,
        smokingStatus: String? = null, alcoholUse: String? = null,
        lmpDate: String? = null, otherHistoryNotes: String? = null
    ): DomainResult<Patient>
    suspend fun deletePatient(id: String): DomainResult<Unit>
    suspend fun uploadPhoto(patientId: String, bytes: ByteArray, filename: String): DomainResult<Unit>
    suspend fun getPrimaryContact(patientId: String): DomainResult<PatientContact>
    suspend fun updateContact(
        contactId: String,
        address1: String? = null, address2: String? = null,
        city: String? = null, state: String? = null,
        postalCode: String? = null, country: String? = null,
        phone: String? = null, email: String? = null
    ): DomainResult<PatientContact>
}
