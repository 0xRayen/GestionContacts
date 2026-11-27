package com.example.gestioncontacts.data

/**
 * Modèle métier représentant un contact stocké dans SQLite (TP5-4 / Version 4).
 * id vaut 0 tant que le contact n'est pas encore enregistré en base.
 */
data class Contact(
    val id: Long = 0L,
    val nom: String,
    val prenom: String,
    val telephone: String,
    val email: String? = null,
    val photoUri: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)
