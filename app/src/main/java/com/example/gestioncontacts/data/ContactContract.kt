package com.example.gestioncontacts.data

import android.provider.BaseColumns

/**
 * Contrat SQLite centralisant le nom de la table et les noms de colonnes (TP5-4).
 */
object ContactContract {
    const val TABLE_NAME = "contacts"
    const val COL_ID = BaseColumns._ID
    const val COL_NOM = "nom"
    const val COL_PRENOM = "prenom"
    const val COL_TELEPHONE = "telephone"
    const val COL_EMAIL = "email"
    const val COL_PHOTO_URI = "photo_uri"
    const val COL_LATITUDE = "latitude"
    const val COL_LONGITUDE = "longitude"
}
