package com.example.gestioncontacts

import com.example.gestioncontacts.data.Contact

/**
 * Règles de validation et de filtrage des contacts (testables en JUnit pur).
 */
object ContactValidator {

    enum class CoordError {
        PARTIAL,
        NON_NUMERIC,
        LAT_OUT_OF_RANGE,
        LNG_OUT_OF_RANGE
    }

    sealed class CoordValidationResult {
        data object Empty : CoordValidationResult()
        data class Valid(val latitude: Double, val longitude: Double) : CoordValidationResult()
        data class Invalid(val error: CoordError) : CoordValidationResult()
    }

    fun validateRequiredFields(nom: String, prenom: String, telephone: String): Boolean =
        nom.trim().isNotEmpty() && prenom.trim().isNotEmpty() && telephone.trim().isNotEmpty()

    fun validateCoordinates(latStr: String, lngStr: String): CoordValidationResult {
        val latTrim = latStr.trim().replace(',', '.')
        val lngTrim = lngStr.trim().replace(',', '.')

        if (latTrim.isEmpty() && lngTrim.isEmpty()) {
            return CoordValidationResult.Empty
        }
        if (latTrim.isEmpty() || lngTrim.isEmpty()) {
            return CoordValidationResult.Invalid(CoordError.PARTIAL)
        }

        val lat = latTrim.toDoubleOrNull()
        val lng = lngTrim.toDoubleOrNull()
        if (lat == null || lng == null || lat.isNaN() || lng.isNaN()) {
            return CoordValidationResult.Invalid(CoordError.NON_NUMERIC)
        }
        if (lat !in -90.0..90.0) {
            return CoordValidationResult.Invalid(CoordError.LAT_OUT_OF_RANGE)
        }
        if (lng !in -180.0..180.0) {
            return CoordValidationResult.Invalid(CoordError.LNG_OUT_OF_RANGE)
        }

        return CoordValidationResult.Valid(lat, lng)
    }

    fun matchesFilter(contact: Contact, query: String): Boolean {
        val q = query.trim()
        if (q.isEmpty()) return true
        return contact.nom.contains(q, ignoreCase = true) ||
            contact.prenom.contains(q, ignoreCase = true) ||
            contact.telephone.contains(q, ignoreCase = true)
    }
}
