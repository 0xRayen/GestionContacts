package com.example.gestioncontacts

import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.gestioncontacts.data.Contact
import com.example.gestioncontacts.data.PhotoStorageHelper
import com.example.gestioncontacts.databinding.ItemContactBinding
import com.example.gestioncontacts.prefs.AppPreferences

/**
 * Adaptateur RecyclerView basé sur ListAdapter et DiffUtil (TP5-4).
 * Applique dynamiquement la taille de police, la couleur de texte et l'affichage
 * du bouton d'appel rapide selon les préférences utilisateur.
 */
class ContactRecyclerAdapter(
    private var preferences: AppPreferences,
    private val onContactClick: (Contact) -> Unit,
    private val onAppelerClick: (Contact) -> Unit
) : ListAdapter<Contact, ContactRecyclerAdapter.ContactViewHolder>(DIFF_CALLBACK) {

    class ContactViewHolder(
        val binding: ItemContactBinding
    ) : RecyclerView.ViewHolder(binding.root)

    fun mettreAJourPreferences(nouvellesPreferences: AppPreferences) {
        if (preferences != nouvellesPreferences) {
            preferences = nouvellesPreferences
            notifyDataSetChanged()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactViewHolder {
        val binding = ItemContactBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ContactViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {
        val contact = getItem(position)
        val b = holder.binding

        b.tvNomComplet.text = "${contact.nom} ${contact.prenom}"
        b.tvNomComplet.setTextSize(TypedValue.COMPLEX_UNIT_SP, preferences.taillePoliceSp)
        b.tvNomComplet.setTextColor(preferences.couleurTexte)

        b.tvTelephone.text = contact.telephone
        b.tvTelephone.setTextSize(TypedValue.COMPLEX_UNIT_SP, preferences.taillePoliceSp)

        PhotoStorageHelper.chargerPhotoContact(b.ivPhoto, contact.photoUri)

        b.btnAppelerLigne.visibility =
            if (preferences.appelDepuisListe) View.VISIBLE else View.GONE
        b.btnAppelerLigne.setOnClickListener {
            onAppelerClick(contact)
        }

        holder.itemView.setOnClickListener {
            onContactClick(contact)
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Contact>() {
            override fun areItemsTheSame(oldItem: Contact, newItem: Contact): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Contact, newItem: Contact): Boolean =
                oldItem == newItem
        }
    }
}
