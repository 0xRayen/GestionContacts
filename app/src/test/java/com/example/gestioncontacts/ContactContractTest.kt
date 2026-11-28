package com.example.gestioncontacts

import com.example.gestioncontacts.data.Contact
import com.example.gestioncontacts.data.ContactContract
import org.junit.Assert.assertEquals
import org.junit.Test

class ContactContractTest {

    @Test
    fun colonnesContratConformesAuSchemaTp54() {
        assertEquals("contacts", ContactContract.TABLE_NAME)
        assertEquals("_id", ContactContract.COL_ID)
        assertEquals("nom", ContactContract.COL_NOM)
        assertEquals("prenom", ContactContract.COL_PRENOM)
        assertEquals("telephone", ContactContract.COL_TELEPHONE)
        assertEquals("email", ContactContract.COL_EMAIL)
        assertEquals("photo_uri", ContactContract.COL_PHOTO_URI)
        assertEquals("latitude", ContactContract.COL_LATITUDE)
        assertEquals("longitude", ContactContract.COL_LONGITUDE)
    }

    @Test
    fun contactParDefautIdVautZero() {
        val contact = Contact(nom = "O'Neil", prenom = "Sam", telephone = "+216 22 000 111")
        assertEquals(0L, contact.id)
    }
}
