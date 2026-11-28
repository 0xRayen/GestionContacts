package com.example.gestioncontacts

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContactModelTest {

    @Test
    fun contactsDemoValidesEtUniques() {
        val liste = demoContacts()
        assertTrue(liste.size >= 5)
        assertEquals(liste.size, liste.map { it.id }.distinct().size)
        for (contact in liste) {
            assertTrue(contact.nom.isNotBlank())
            assertTrue(contact.prenom.isNotBlank())
            assertTrue(contact.telephone.isNotBlank())
        }
    }
}
