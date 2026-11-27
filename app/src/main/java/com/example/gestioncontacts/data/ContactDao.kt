package com.example.gestioncontacts.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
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
 * DAO regroupant toutes les requêtes SQLite sur la table contacts.
 * Toutes les requêtes paramétrées utilisent ? afin d'éviter toute injection SQL
 * et de supporter les apostrophes dans les saisies utilisateur.
 */
class ContactDao(private val helper: ContactDbHelper) {

    constructor(context: Context) : this(ContactDbHelper.getInstance(context))

    private val db: SQLiteDatabase
        get() = helper.writableDatabase

    fun insert(contact: Contact): Long =
        db.insert(TABLE_NAME, null, contact.toContentValues())

    fun update(contact: Contact): Int =
        db.update(
            TABLE_NAME,
            contact.toContentValues(),
            "$COL_ID = ?",
            arrayOf(contact.id.toString())
        )

    fun delete(id: Long): Int =
        db.delete(TABLE_NAME, "$COL_ID = ?", arrayOf(id.toString()))

    fun getAll(): List<Contact> =
        db.query(TABLE_NAME, null, null, null, null, null, ORDER_BY).use { it.toContacts() }

    fun getById(id: Long): Contact? =
        db.query(
            TABLE_NAME,
            null,
            "$COL_ID = ?",
            arrayOf(id.toString()),
            null,
            null,
            null
        ).use { it.toContacts().firstOrNull() }

    fun search(texte: String): List<Contact> {
        val motif = "%$texte%"
        return db.query(
            TABLE_NAME,
            null,
            "$COL_NOM LIKE ? OR $COL_PRENOM LIKE ? OR $COL_TELEPHONE LIKE ?",
            arrayOf(motif, motif, motif),
            null,
            null,
            ORDER_BY
        ).use { it.toContacts() }
    }

    private fun Contact.toContentValues(): ContentValues = ContentValues().apply {
        put(COL_NOM, nom)
        put(COL_PRENOM, prenom)
        put(COL_TELEPHONE, telephone)

        val emailClean = email?.trim()?.takeIf { it.isNotEmpty() }
        if (emailClean != null) put(COL_EMAIL, emailClean) else putNull(COL_EMAIL)

        val photoClean = photoUri?.trim()?.takeIf { it.isNotEmpty() }
        if (photoClean != null) put(COL_PHOTO_URI, photoClean) else putNull(COL_PHOTO_URI)

        if (latitude != null) put(COL_LATITUDE, latitude) else putNull(COL_LATITUDE)
        if (longitude != null) put(COL_LONGITUDE, longitude) else putNull(COL_LONGITUDE)
    }

    private fun Cursor.toContacts(): List<Contact> {
        val iId = getColumnIndexOrThrow(COL_ID)
        val iNom = getColumnIndexOrThrow(COL_NOM)
        val iPrenom = getColumnIndexOrThrow(COL_PRENOM)
        val iTelephone = getColumnIndexOrThrow(COL_TELEPHONE)
        val iEmail = getColumnIndexOrThrow(COL_EMAIL)
        val iPhotoUri = getColumnIndexOrThrow(COL_PHOTO_URI)
        val iLatitude = getColumnIndexOrThrow(COL_LATITUDE)
        val iLongitude = getColumnIndexOrThrow(COL_LONGITUDE)

        val result = ArrayList<Contact>(count)
        while (moveToNext()) {
            result += Contact(
                id = getLong(iId),
                nom = getString(iNom),
                prenom = getString(iPrenom),
                telephone = getString(iTelephone),
                email = if (isNull(iEmail)) null else getString(iEmail),
                photoUri = if (isNull(iPhotoUri)) null else getString(iPhotoUri),
                latitude = if (isNull(iLatitude)) null else getDouble(iLatitude),
                longitude = if (isNull(iLongitude)) null else getDouble(iLongitude)
            )
        }
        return result
    }

    private companion object {
        const val ORDER_BY = "$COL_NOM COLLATE NOCASE ASC, $COL_PRENOM COLLATE NOCASE ASC"
    }
}
