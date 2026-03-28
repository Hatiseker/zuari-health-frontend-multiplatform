package com.zuari.health.presentation.patients.intake

import com.zuari.health.domain.model.DomainResult
import com.zuari.health.domain.model.VitalDatum
import com.zuari.health.domain.model.VitalType
import com.zuari.health.domain.usecase.CreatePatientUseCase
import com.zuari.health.domain.usecase.SaveVitalsUseCase
import com.zuari.health.domain.usecase.UploadPatientPhotoUseCase
import com.zuari.health.presentation.mvi.BaseMVIScreenModel
import kotlinx.coroutines.launch
import cafe.adriel.voyager.core.model.screenModelScope

class PatientIntakeScreenModel(
    private val createPatientUseCase: CreatePatientUseCase,
    private val saveVitalsUseCase: SaveVitalsUseCase,
    private val uploadPhotoUseCase: UploadPatientPhotoUseCase
) : BaseMVIScreenModel<PatientIntakeState, PatientIntakeIntent, PatientIntakeEffect>(
    initialState = PatientIntakeState()
) {

    override fun handleIntent(intent: PatientIntakeIntent) {
        when (intent) {
            is PatientIntakeIntent.FirstNameChanged -> updateState { copy(firstName = intent.v) }
            is PatientIntakeIntent.LastNameChanged -> updateState { copy(lastName = intent.v) }
            is PatientIntakeIntent.DateOfBirthChanged -> updateState { copy(dateOfBirth = intent.v) }
            is PatientIntakeIntent.GenderChanged -> updateState { copy(gender = intent.v) }
            is PatientIntakeIntent.BloodGroupChanged -> updateState { copy(bloodGroup = intent.v) }
            is PatientIntakeIntent.EthnicityChanged -> updateState { copy(ethnicity = intent.v) }
            is PatientIntakeIntent.SmokingStatusChanged -> updateState { copy(smokingStatus = intent.v) }
            is PatientIntakeIntent.AlcoholUseChanged -> updateState { copy(alcoholUse = intent.v) }
            is PatientIntakeIntent.LmpDateChanged -> updateState { copy(lmpDate = intent.v) }
            is PatientIntakeIntent.OtherHistoryChanged -> updateState { copy(otherHistoryNotes = intent.v) }
            is PatientIntakeIntent.Address1Changed -> updateState { copy(address1 = intent.v) }
            is PatientIntakeIntent.Address2Changed -> updateState { copy(address2 = intent.v) }
            is PatientIntakeIntent.CityChanged -> updateState { copy(city = intent.v) }
            is PatientIntakeIntent.StateChanged -> updateState { copy(state = intent.v) }
            is PatientIntakeIntent.PostalCodeChanged -> updateState { copy(postalCode = intent.v) }
            is PatientIntakeIntent.CountryChanged -> updateState { copy(country = intent.v) }
            is PatientIntakeIntent.PhoneChanged -> updateState { copy(phone = intent.v) }
            is PatientIntakeIntent.EmailChanged -> updateState { copy(email = intent.v) }
            is PatientIntakeIntent.PhotoSelected -> updateState {
                copy(photoBytes = intent.bytes, photoFilename = intent.filename)
            }
            is PatientIntakeIntent.VitalChanged -> updateState {
                copy(vitals = vitals + (intent.type to intent.value))
            }
            is PatientIntakeIntent.Submit -> submit()
            is PatientIntakeIntent.NavigateBack -> sendEffect(PatientIntakeEffect.NavigateBack)
        }
    }

    private fun submit() {
        val s = state.value
        if (s.firstName.isBlank()) {
            sendEffect(PatientIntakeEffect.ShowError("First name is required"))
            return
        }
        if (s.lastName.isBlank()) {
            sendEffect(PatientIntakeEffect.ShowError("Last name is required"))
            return
        }

        updateState { copy(isSubmitting = true, error = null) }
        screenModelScope.launch {
            val result = createPatientUseCase(
                firstName = s.firstName, lastName = s.lastName,
                dateOfBirth = s.dateOfBirth.ifBlank { null },
                gender = s.gender.ifBlank { null },
                bloodGroup = s.bloodGroup.ifBlank { null },
                ethnicity = s.ethnicity.ifBlank { null },
                smokingStatus = s.smokingStatus.ifBlank { null },
                alcoholUse = s.alcoholUse.ifBlank { null },
                lmpDate = s.lmpDate.ifBlank { null },
                otherHistoryNotes = s.otherHistoryNotes.ifBlank { null },
                address1 = s.address1.ifBlank { null },
                address2 = s.address2.ifBlank { null },
                city = s.city.ifBlank { null },
                state = s.state.ifBlank { null },
                postalCode = s.postalCode.ifBlank { null },
                country = s.country.ifBlank { null },
                phone = s.phone.ifBlank { null },
                email = s.email.ifBlank { null }
            )

            when (result) {
                is DomainResult.Success -> {
                    val patientId = result.data.id
                    // Save vitals if any provided
                    val vitalsMap = s.vitals.entries
                        .filter { it.value.isNotBlank() }
                        .associate { (type, value) ->
                            val num = value.toDoubleOrNull()
                            type to VitalDatum(valueNumeric = num, valueText = if (num == null) value else null)
                        }
                    if (vitalsMap.isNotEmpty()) {
                        saveVitalsUseCase(patientId, vitalsMap)
                    }
                    // Upload photo if selected
                    val photoBytes = s.photoBytes
                    val photoFilename = s.photoFilename
                    if (photoBytes != null && photoFilename != null) {
                        uploadPhotoUseCase(patientId, photoBytes, photoFilename)
                    }
                    updateState { copy(isSubmitting = false) }
                    sendEffect(PatientIntakeEffect.NavigateToDetail(patientId))
                }
                is DomainResult.Error -> {
                    updateState { copy(isSubmitting = false) }
                    sendEffect(PatientIntakeEffect.ShowError(result.message))
                }
                else -> updateState { copy(isSubmitting = false) }
            }
        }
    }
}
