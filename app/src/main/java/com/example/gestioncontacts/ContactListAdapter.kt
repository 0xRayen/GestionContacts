package com.example.gestioncontacts

import android.content.Context
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import com.example.gestioncontacts.databinding.ItemContactBinding

/**
 * Adaptateur personnalisé pour afficher chaque contact dans une ListView (TP5-2).
 * Réutilise les vues via ViewBinding stocké dans convertView.tag.
 */
class ContactListAdapter(
    context: Context,
    contacts: MutableList<Contact>
) : ArrayAdapter<Contact>(context, 0, contacts) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val binding = if (convertView == null) {
            ItemContactBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            ).also { it.root.tag = it }
        } else {
            convertView.tag as ItemContactBinding
        }

        val contact = requireNotNull(getItem(position))
        binding.tvNomComplet.text = "${contact.nom} ${contact.prenom}"
        binding.tvTelephone.text = contact.telephone
        afficherPhotoContact(binding.ivPhoto, contact.photoUri)

        return binding.root
    }

    companion object {
        /**
         * Charge la photo d'un contact depuis son URI ou réinitialise l'avatar par défaut
         * afin d'éviter les artefacts lors du recyclage des vues.
         */
        fun afficherPhotoContact(imageView: ImageView, uriString: String?) {
            imageView.setImageResource(R.drawable.ic_contact_avatar)
            if (uriString.isNullOrBlank()) return
            try {
                imageView.setImageURI(Uri.parse(uriString))
                if (imageView.drawable == null) {
                    imageView.setImageResource(R.drawable.ic_contact_avatar)
                }
            } catch (_: Exception) {
                imageView.setImageResource(R.drawable.ic_contact_avatar)
            }
        }
    }
}
