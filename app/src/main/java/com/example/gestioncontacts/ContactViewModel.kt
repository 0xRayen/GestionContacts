package com.example.gestioncontacts

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.gestioncontacts.data.Contact
import com.example.gestioncontacts.data.ContactDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * ViewModel partagé entre les Fragments (TP5-4).
 * Délègue toutes les opérations SQLite au ContactDao sur Dispatchers.IO.
 */
class ContactViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = ContactDao(application)

    private val _contacts = MutableStateFlow<List<Contact>>(emptyList())
    val contacts: StateFlow<List<Contact>> = _contacts.asStateFlow()

    private val _requete = MutableStateFlow("")
    val requete: StateFlow<String> = _requete.asStateFlow()

    private var chargementJob: Job? = null

    init {
        chargerContacts()
    }

    fun chargerContacts() {
        chargementJob?.cancel()
        chargementJob = viewModelScope.launch {
            val filtre = _requete.value.trim()
            val resultat = withContext(Dispatchers.IO) {
                if (filtre.isEmpty()) dao.getAll() else dao.search(filtre)
            }
            _contacts.value = resultat
        }
    }

    fun setRequete(texte: String) {
        _requete.value = texte
        chargerContacts()
    }

    fun chargerContactParId(id: Long, onResult: (Contact?) -> Unit) {
        viewModelScope.launch {
            val contact = withContext(Dispatchers.IO) {
                dao.getById(id)
            }
            onResult(contact)
        }
    }

    fun enregistrerContact(contact: Contact, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val succes = withContext(Dispatchers.IO) {
                if (contact.id == 0L) {
                    dao.insert(contact) != -1L
                } else {
                    dao.update(contact) > 0
                }
            }
            if (succes) {
                chargerContacts()
            }
            onResult(succes)
        }
    }

    fun supprimerContact(id: Long, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val succes = withContext(Dispatchers.IO) {
                dao.delete(id) > 0
            }
            if (succes) {
                chargerContacts()
            }
            onResult(succes)
        }
    }
}
