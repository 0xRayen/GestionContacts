package com.example.gestioncontacts

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.commit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.gestioncontacts.data.Contact
import com.example.gestioncontacts.databinding.FragmentListeContactsBinding
import com.example.gestioncontacts.prefs.PreferencesManager
import kotlinx.coroutines.launch

/**
 * Fragment principal affichant les contacts persistés en SQLite, le filtre de recherche,
 * le bouton d'ajout « + » et l'appel rapide optionnel depuis la liste (TP5-4).
 */
class ListeContactsFragment : Fragment() {

    private var _binding: FragmentListeContactsBinding? = null
    private val binding get() = requireNotNull(_binding)

    private val viewModel: ContactViewModel by activityViewModels()
    private lateinit var adapter: ContactRecyclerAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentListeContactsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val preferencesInitiales = PreferencesManager(requireContext()).lirePreferences()
        adapter = ContactRecyclerAdapter(
            preferences = preferencesInitiales,
            onContactClick = { contact -> ouvrirDetailContact(contact.id) },
            onAppelerClick = { contact -> appelerDepuisListe(contact) }
        )

        binding.rvContacts.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@ListeContactsFragment.adapter
            addItemDecoration(
                DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL)
            )
        }

        if (binding.etRecherche.text?.toString() != viewModel.requete.value) {
            binding.etRecherche.setText(viewModel.requete.value)
        }
        binding.etRecherche.doAfterTextChanged { texte ->
            val saisie = texte?.toString().orEmpty()
            if (saisie != viewModel.requete.value) {
                viewModel.setRequete(saisie)
            }
        }

        binding.fabAjouter.setOnClickListener {
            ouvrirDetailContact(0L)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.contacts.collect { contacts ->
                    adapter.submitList(contacts)
                    binding.tvVide.isVisible = contacts.isEmpty()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val prefs = PreferencesManager(requireContext()).lirePreferences()
        adapter.mettreAJourPreferences(prefs)
        viewModel.chargerContacts()
    }

    private fun ouvrirDetailContact(contactId: Long) {
        parentFragmentManager.commit {
            setReorderingAllowed(true)
            replace(R.id.fragment_container, DetailContactFragment.newInstance(contactId))
            addToBackStack(null)
        }
    }

    private fun appelerDepuisListe(contact: Contact) {
        val telephone = contact.telephone.trim()
        if (telephone.isEmpty()) {
            Toast.makeText(
                requireContext(),
                getString(R.string.msg_telephone_vide),
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        val intent = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", telephone, null))
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                requireContext(),
                getString(R.string.msg_aucune_app_appel),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
