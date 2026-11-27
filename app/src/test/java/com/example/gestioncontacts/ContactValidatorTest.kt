package com.example.gestioncontacts

import com.example.gestioncontacts.ContactValidator.CoordError
import com.example.gestioncontacts.ContactValidator.CoordValidationResult
import com.example.gestioncontacts.data.Contact
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ContactValidatorTest {

    @Test
    fun coordonneesVidesRetourneEmpty() {
        assertEquals(CoordValidationResult.Empty, ContactValidator.validateCoordinates("", "   "))
    }

    @Test
    fun coordonneesValidesAvecLimitesExactesEtVirgule() {
        val tunis = ContactValidator.validateCoordinates("36,8065", "10.1815")
        assertEquals(CoordValidationResult.Valid(36.8065, 10.1815), tunis)

        val limitesMin = ContactValidator.validateCoordinates("-90", "-180")
        assertEquals(CoordValidationResult.Valid(-90.0, -180.0), limitesMin)

        val limitesMax = ContactValidator.validateCoordinates("90", "180")
        assertEquals(CoordValidationResult.Valid(90.0, 180.0), limitesMax)
    }

    @Test
    fun coordonneesHorsLimitesOuInvalides() {
        assertEquals(
            CoordValidationResult.Invalid(CoordError.PARTIAL),
            ContactValidator.validateCoordinates("36.8", "")
        )
        assertEquals(
            CoordValidationResult.Invalid(CoordError.NON_NUMERIC),
            ContactValidator.validateCoordinates("abc", "10.0")
        )
        assertEquals(
            CoordValidationResult.Invalid(CoordError.LAT_OUT_OF_RANGE),
            ContactValidator.validateCoordinates("90.1", "10.0")
        )
        assertEquals(
            CoordValidationResult.Invalid(CoordError.LAT_OUT_OF_RANGE),
            ContactValidator.validateCoordinates("-90.1", "10.0")
        )
        assertEquals(
            CoordValidationResult.Invalid(CoordError.LNG_OUT_OF_RANGE),
            ContactValidator.validateCoordinates("36.8", "180.5")
        )
    }

    @Test
    fun filtrageInsensibleALaCasseNomPrenomTelephone() {
        val contact = Contact(
            id = 1L,
            nom = "Ben Ali",
            prenom = "Ahmed",
            telephone = "+216 22 123 456",
            email = "ahmed@example.com"
        )
        assertTrue(ContactValidator.matchesFilter(contact, ""))
        assertTrue(ContactValidator.matchesFilter(contact, "ben"))
        assertTrue(ContactValidator.matchesFilter(contact, "AHMED"))
        assertTrue(ContactValidator.matchesFilter(contact, "22 123"))
        assertFalse(ContactValidator.matchesFilter(contact, "Sfax"))
    }
}
