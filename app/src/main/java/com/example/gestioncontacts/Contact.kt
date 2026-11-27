package com.example.gestioncontacts

/**
 * Modèle métier représentant un contact (TP5-3 / Version 3).
 * Étendu avec les coordonnées GPS optionnelles latitude et longitude.
 */
data class Contact(
    val id: Long,
    val nom: String,
    val prenom: String,
    val telephone: String,
    val email: String,
    val photoUri: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)

fun demoContacts(): List<Contact> = listOf(
    Contact(
        id = 1L,
        nom = "Ben Ali",
        prenom = "Ahmed",
        telephone = "+216 22 123 456",
        email = "ahmed.benali@example.com",
        latitude = 36.8065,
        longitude = 10.1815
    ),
    Contact(
        id = 2L,
        nom = "Trabelsi",
        prenom = "Sarra",
        telephone = "+216 55 987 654",
        email = "sarra.trabelsi@example.com",
        latitude = 35.8256,
        longitude = 10.6369
    ),
    Contact(
        id = 3L,
        nom = "Gharbi",
        prenom = "Mohamed",
        telephone = "+216 98 456 321",
        email = "mohamed.gharbi@example.com",
        latitude = 34.7406,
        longitude = 10.7603
    ),
    Contact(
        id = 4L,
        nom = "Jaziri",
        prenom = "Ines",
        telephone = "+216 24 789 012",
        email = "ines.jaziri@example.com",
        latitude = 37.2744,
        longitude = 9.8739
    ),
    Contact(
        id = 5L,
        nom = "Mansouri",
        prenom = "Youssef",
        telephone = "+216 50 321 654",
        email = "youssef.mansouri@example.com",
        latitude = null,
        longitude = null
    ),
    Contact(
        id = 6L,
        nom = "Chaabane",
        prenom = "Amira",
        telephone = "+216 29 654 987",
        email = "amira.chaabane@example.com",
        latitude = null,
        longitude = null
    )
)
