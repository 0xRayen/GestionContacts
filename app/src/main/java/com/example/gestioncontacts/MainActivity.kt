package com.example.gestioncontacts

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.gestioncontacts.databinding.ActivityMainBinding

/**
 * Activité principale (Version 2 / TP5-2) : affiche la liste des contacts
 * dans une ListView personnalisée et ouvre DetailActivity au clic sur un contact.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val contacts: MutableList<Contact> = demoContacts()
    private lateinit var adapter: ContactListAdapter

    private val detailLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data ?: return@registerForActivityResult
            val id = data.getLongExtra(DetailActivity.EXTRA_ID, -1L)
            val index = contacts.indexOfFirst { it.id == id }
            if (index != -1) {
                contacts[index] = Contact(
                    id = id,
                    nom = data.getStringExtra(DetailActivity.EXTRA_NOM).orEmpty(),
                    prenom = data.getStringExtra(DetailActivity.EXTRA_PRENOM).orEmpty(),
                    telephone = data.getStringExtra(DetailActivity.EXTRA_TELEPHONE).orEmpty(),
                    email = data.getStringExtra(DetailActivity.EXTRA_EMAIL).orEmpty(),
                    photoUri = data.getStringExtra(DetailActivity.EXTRA_PHOTO_URI)
                )
                adapter.notifyDataSetChanged()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = ContactListAdapter(this, contacts)
        binding.lvContacts.emptyView = binding.tvVide
        binding.lvContacts.adapter = adapter

        binding.lvContacts.setOnItemClickListener { _, _, position, _ ->
            val contact = contacts[position]
            val intent = Intent(this, DetailActivity::class.java).apply {
                putExtra(DetailActivity.EXTRA_ID, contact.id)
                putExtra(DetailActivity.EXTRA_NOM, contact.nom)
                putExtra(DetailActivity.EXTRA_PRENOM, contact.prenom)
                putExtra(DetailActivity.EXTRA_TELEPHONE, contact.telephone)
                putExtra(DetailActivity.EXTRA_EMAIL, contact.email)
                putExtra(DetailActivity.EXTRA_PHOTO_URI, contact.photoUri)
            }
            detailLauncher.launch(intent)
        }
    }
}
