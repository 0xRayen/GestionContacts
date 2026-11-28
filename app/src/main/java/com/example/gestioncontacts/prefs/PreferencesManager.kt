package com.example.gestioncontacts.prefs

import android.content.Context
import android.content.res.Configuration
import androidx.preference.PreferenceManager

data class AppPreferences(
    val taillePoliceSp: Float,
    val couleurTexte: Int,
    val appelDepuisListe: Boolean
)

class PreferencesManager(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = PreferenceManager.getDefaultSharedPreferences(appContext)

    fun lirePreferences(): AppPreferences {
        val tailleRaw = prefs.getString(KEY_TAILLE_POLICE, DEFAULT_TAILLE_STR)
        val couleurRaw = prefs.getString(KEY_COULEUR_PREFEREE, DEFAULT_COULEUR_HEX)
        val appelActif = prefs.getBoolean(KEY_APPEL_DEPUIS_LISTE, false)

        val estModeSombre = (appContext.resources.configuration.uiMode and
            Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

        return AppPreferences(
            taillePoliceSp = parseTaillePolice(tailleRaw),
            couleurTexte = parseCouleurHex(couleurRaw, estModeSombre),
            appelDepuisListe = appelActif
        )
    }

    companion object {
        const val KEY_TAILLE_POLICE = "taille_police"
        const val KEY_COULEUR_PREFEREE = "couleur_preferee"
        const val KEY_APPEL_DEPUIS_LISTE = "appel_depuis_liste"

        private const val DEFAULT_TAILLE_STR = "16"
        private const val DEFAULT_COULEUR_HEX = "#000000"

        fun parseTaillePolice(raw: String?): Float {
            val parsed = raw?.toFloatOrNull() ?: 16f
            return if (parsed in 12f..28f) parsed else 16f
        }

        fun parseCouleurHex(raw: String?, isDarkTheme: Boolean = false): Int {
            val codeNormalise = raw?.trim()?.uppercase() ?: DEFAULT_COULEUR_HEX
            val codeAdapte = if (isDarkTheme) {
                when (codeNormalise) {
                    "#000000" -> "#F1F5F9"
                    "#1565C0" -> "#60A5FA"
                    "#2E7D32" -> "#4ADE80"
                    "#C62828" -> "#F87171"
                    "#6A1B9A" -> "#C084FC"
                    else -> codeNormalise
                }
            } else {
                codeNormalise
            }

            val hex = codeAdapte.removePrefix("#")
            if (hex.length == 6) {
                val rgb = hex.toIntOrNull(16)
                if (rgb != null) return (0xFF shl 24) or rgb
            }
            return if (isDarkTheme) 0xFFFFFFFF.toInt() else 0xFF000000.toInt()
        }
    }
}
