package com.example.gestioncontacts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * ViewModel partagé entre les Fragments via activityViewModels() (TP5-3).
 * Conserve la collection de contacts en mémoire et le filtre courant lors des rotations.
 */
class ContactViewModel : ViewModel() {

    private val _contacts = MutableStateFlow(demoContacts())
    private val _requete = MutableStateFlow("")
    val requete: StateFlow<String> = _requete.asStateFlow()

    val contactsFiltres: StateFlow<List<Contact>> = combine(_contacts, _requete) { liste, q ->
        liste.filter { ContactValidator.matchesFilter(it, q) }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = _contacts.value
    )

    fun setRequete(texte: String) {
        _requete.value = texte
    }

    fun getContactById(id: Long): Contact? =
        _contacts.value.firstOrNull { it.id == id }

    fun mettreAJourContact(contactMisAJour: Contact) {
        _contacts.value = _contacts.value.map { contact ->
            if (contact.id == contactMisAJour.id) contactMisAJour else contact
        }
    }
}
