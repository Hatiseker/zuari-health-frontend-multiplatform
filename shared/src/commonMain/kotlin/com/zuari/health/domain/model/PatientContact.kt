package com.zuari.health.domain.model

data class PatientContact(
    val id: String,
    val address1: String? = null,
    val address2: String? = null,
    val city: String? = null,
    val state: String? = null,
    val postalCode: String? = null,
    val country: String? = null,
    val phone: String? = null,
    val email: String? = null,
    val isPrimary: Boolean = false
)
