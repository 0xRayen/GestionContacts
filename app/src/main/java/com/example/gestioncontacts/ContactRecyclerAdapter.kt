package com.example.gestioncontacts

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.gestioncontacts.databinding.ItemContactBinding

/**
 * Adaptateur RecyclerView basé sur ListAdapter et DiffUtil (TP5-3).
 * Identifie chaque contact par son id stable plutôt que par sa position.
 */
class ContactRecyclerAdapter(
    private val onContactClick: (Contact) -> Unit
) : ListAdapter<Contact, ContactRecyclerAdapter.ContactViewHolder>(DIFF_CALLBACK) {

    class ContactViewHolder(
        val binding: ItemContactBinding
    ) : RecyclerView.ViewHolder(binding.root)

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
        holder.binding.tvNomComplet.text = "${contact.nom} ${contact.prenom}"
        holder.binding.tvTelephone.text = contact.telephone
        afficherPhotoContact(holder.binding.ivPhoto, contact.photoUri)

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
