package com.example.gestioncontacts

import android.os.Bundle
import androidx.preference.PreferenceFragmentCompat

/**
 * Fragment des préférences utilisateur construit à partir de res/xml/preferences.xml (TP5-4).
 */
class ParametresFragment : PreferenceFragmentCompat() {
    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.preferences, rootKey)
    }
}
