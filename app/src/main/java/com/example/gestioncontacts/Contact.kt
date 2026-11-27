package com.example.gestioncontacts

/**
 * Modèle métier représentant un contact (TP5-2 / Version 2).
 */
data class Contact(
    val id: Long,
    val nom: String,
    val prenom: String,
    val telephone: String,
    val email: String,
    val photoUri: String? = null
)

fun demoContacts(): MutableList<Contact> = mutableListOf(
    Contact(
        id = 1L,
        nom = "Ben Ali",
        prenom = "Ahmed",
        telephone = "+216 22 123 456",
        email = "ahmed.benali@example.com"
    ),
    Contact(
        id = 2L,
        nom = "Trabelsi",
        prenom = "Sarra",
        telephone = "+216 55 987 654",
        email = "sarra.trabelsi@example.com"
    ),
    Contact(
        id = 3L,
        nom = "Gharbi",
        prenom = "Mohamed",
        telephone = "+216 98 456 321",
        email = "mohamed.gharbi@example.com"
    ),
    Contact(
        id = 4L,
        nom = "Jaziri",
        prenom = "Ines",
        telephone = "+216 24 789 012",
        email = "ines.jaziri@example.com"
    ),
    Contact(
        id = 5L,
        nom = "Mansouri",
        prenom = "Youssef",
        telephone = "+216 50 321 654",
        email = "youssef.mansouri@example.com"
    ),
    Contact(
        id = 6L,
        nom = "Chaabane",
        prenom = "Amira",
        telephone = "+216 29 654 987",
        email = "amira.chaabane@example.com"
    )
)
