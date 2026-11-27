package com.example.gestioncontacts

import com.example.gestioncontacts.prefs.PreferencesManager
import org.junit.Assert.assertEquals
import org.junit.Test

class PreferencesLogicTest {

    @Test
    fun parseTaillePoliceValideEtSecours() {
        assertEquals(14f, PreferencesManager.parseTaillePolice("14"))
        assertEquals(16f, PreferencesManager.parseTaillePolice("16"))
        assertEquals(20f, PreferencesManager.parseTaillePolice("20"))
        assertEquals(16f, PreferencesManager.parseTaillePolice(null))
        assertEquals(16f, PreferencesManager.parseTaillePolice("invalide"))
        assertEquals(16f, PreferencesManager.parseTaillePolice("99"))
    }

    @Test
    fun parseCouleurHexClairSombreEtSecours() {
        assertEquals(0xFF000000.toInt(), PreferencesManager.parseCouleurHex("#000000", false))
        assertEquals(0xFF1565C0.toInt(), PreferencesManager.parseCouleurHex("#1565C0", false))
        assertEquals(0xFFF1F5F9.toInt(), PreferencesManager.parseCouleurHex("#000000", true))
        assertEquals(0xFF000000.toInt(), PreferencesManager.parseCouleurHex("invalide", false))
        assertEquals(0xFFFFFFFF.toInt(), PreferencesManager.parseCouleurHex("invalide", true))
    }
}
