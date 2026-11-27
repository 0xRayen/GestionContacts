package com.example.gestioncontacts

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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
import com.example.gestioncontacts.databinding.FragmentListeContactsBinding
import kotlinx.coroutines.launch

/**
 * Fragment principal affichant la liste filtrable des contacts dans une RecyclerView (TP5-3).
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

        adapter = ContactRecyclerAdapter { contact ->
            ouvrirDetailContact(contact.id)
        }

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
            viewModel.setRequete(texte?.toString().orEmpty())
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.contactsFiltres.collect { contacts ->
                    adapter.submitList(contacts)
                    binding.tvVide.isVisible = contacts.isEmpty()
                }
            }
        }
    }

    private fun ouvrirDetailContact(contactId: Long) {
        parentFragmentManager.commit {
            setReorderingAllowed(true)
            replace(R.id.fragment_container, DetailContactFragment.newInstance(contactId))
            addToBackStack(null)
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
