package com.example.gestioncontacts.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.gestioncontacts.data.ContactContract.COL_EMAIL
import com.example.gestioncontacts.data.ContactContract.COL_ID
import com.example.gestioncontacts.data.ContactContract.COL_LATITUDE
import com.example.gestioncontacts.data.ContactContract.COL_LONGITUDE
import com.example.gestioncontacts.data.ContactContract.COL_NOM
import com.example.gestioncontacts.data.ContactContract.COL_PHOTO_URI
import com.example.gestioncontacts.data.ContactContract.COL_PRENOM
import com.example.gestioncontacts.data.ContactContract.COL_TELEPHONE
import com.example.gestioncontacts.data.ContactContract.TABLE_NAME

/**
 * Gestionnaire de la base SQLite contacts.db (singleton thread-safe).
 * Crée la table contacts et insère les données de démonstration au premier lancement.
 */
class ContactDbHelper private constructor(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(SQL_CREATE_TABLE)
        insererContactsDemo(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Les futures migrations de schéma utiliseront des ALTER TABLE incrémentaux
        // (if (oldVersion < 2) { ... }) afin de préserver les contacts existants.
    }

    private fun insererContactsDemo(db: SQLiteDatabase) {
        val contactsDemo = listOf(
            Contact(
                nom = "Ben Ali",
                prenom = "Ahmed",
                telephone = "+216 22 123 456",
                email = "ahmed.benali@example.com",
                latitude = 36.8065,
                longitude = 10.1815
            ),
            Contact(
                nom = "Trabelsi",
                prenom = "Sarra",
                telephone = "+216 55 987 654",
                email = "sarra.trabelsi@example.com",
                latitude = 35.8256,
                longitude = 10.6369
            ),
            Contact(
                nom = "Gharbi",
                prenom = "Mohamed",
                telephone = "+216 98 456 321",
                email = "mohamed.gharbi@example.com",
                latitude = 34.7406,
                longitude = 10.7603
            ),
            Contact(
                nom = "Jaziri",
                prenom = "Ines",
                telephone = "+216 24 789 012",
                email = "ines.jaziri@example.com",
                latitude = 37.2744,
                longitude = 9.8739
            ),
            Contact(
                nom = "Mansouri",
                prenom = "Youssef",
                telephone = "+216 50 321 654",
                email = "youssef.mansouri@example.com",
                latitude = null,
                longitude = null
            ),
            Contact(
                nom = "Chaabane",
                prenom = "Amira",
                telephone = "+216 29 654 987",
                email = "amira.chaabane@example.com",
                latitude = null,
                longitude = null
            )
        )

        contactsDemo.forEach { c ->
            val values = ContentValues().apply {
                put(COL_NOM, c.nom)
                put(COL_PRENOM, c.prenom)
                put(COL_TELEPHONE, c.telephone)
                if (c.email != null) put(COL_EMAIL, c.email) else putNull(COL_EMAIL)
                putNull(COL_PHOTO_URI)
                if (c.latitude != null) put(COL_LATITUDE, c.latitude) else putNull(COL_LATITUDE)
                if (c.longitude != null) put(COL_LONGITUDE, c.longitude) else putNull(COL_LONGITUDE)
            }
            db.insert(TABLE_NAME, null, values)
        }
    }

    companion object {
        const val DATABASE_NAME = "contacts.db"
        const val DATABASE_VERSION = 1

        private val SQL_CREATE_TABLE = """
            CREATE TABLE $TABLE_NAME (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NOM TEXT NOT NULL,
                $COL_PRENOM TEXT NOT NULL,
                $COL_TELEPHONE TEXT NOT NULL,
                $COL_EMAIL TEXT,
                $COL_PHOTO_URI TEXT,
                $COL_LATITUDE REAL,
                $COL_LONGITUDE REAL
            )
        """.trimIndent()

        @Volatile
        private var instance: ContactDbHelper? = null

        fun getInstance(context: Context): ContactDbHelper =
            instance ?: synchronized(this) {
                instance ?: ContactDbHelper(context.applicationContext).also { instance = it }
            }
    }
}
