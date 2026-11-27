package com.example.gestioncontacts

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.commitNow
import com.example.gestioncontacts.databinding.FragmentCarteContactBinding
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

/**
 * Fragment affichant la position GPS d'un contact sur Google Maps avec un marqueur (TP5-3 / TP5-4).
 */
class CarteContactFragment : Fragment() {

    private var _binding: FragmentCarteContactBinding? = null
    private val binding get() = requireNotNull(_binding)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCarteContactBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val args = requireArguments()
        val nomComplet = args.getString(ARG_NOM_COMPLET).orEmpty()
        val hasCoords = args.getBoolean(ARG_HAS_COORDS, false)
        val latitude = args.getDouble(ARG_LATITUDE, Double.NaN)
        val longitude = args.getDouble(ARG_LONGITUDE, Double.NaN)

        val coordsValides = hasCoords &&
            !latitude.isNaN() && !longitude.isNaN() &&
            latitude in -90.0..90.0 && longitude in -180.0..180.0

        binding.btnRetourCarte.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        if (!coordsValides) {
            binding.mapContainer.isVisible = false
            binding.layoutErreurCarte.isVisible = true
            return
        }

        binding.mapContainer.isVisible = true
        binding.layoutErreurCarte.isVisible = false

        var mapFragment =
            childFragmentManager.findFragmentById(R.id.map_container) as? SupportMapFragment
        if (mapFragment == null) {
            mapFragment = SupportMapFragment.newInstance()
            childFragmentManager.commitNow {
                replace(R.id.map_container, mapFragment)
            }
        }

        mapFragment.getMapAsync { googleMap ->
            val position = LatLng(latitude, longitude)
            googleMap.clear()
            googleMap.addMarker(
                MarkerOptions()
                    .position(position)
                    .title(nomComplet.ifBlank { getString(R.string.titre_carte_contact) })
            )
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(position, 14f))
            googleMap.uiSettings.isZoomControlsEnabled = true
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    companion object {
        private const val ARG_CONTACT_ID = "arg_contact_id"
        private const val ARG_NOM_COMPLET = "arg_nom_complet"
        private const val ARG_HAS_COORDS = "arg_has_coords"
        private const val ARG_LATITUDE = "arg_latitude"
        private const val ARG_LONGITUDE = "arg_longitude"

        fun newInstance(
            contactId: Long,
            nomComplet: String,
            latitude: Double?,
            longitude: Double?
        ): CarteContactFragment = CarteContactFragment().apply {
            arguments = Bundle().apply {
                putLong(ARG_CONTACT_ID, contactId)
                putString(ARG_NOM_COMPLET, nomComplet)
                putBoolean(ARG_HAS_COORDS, latitude != null && longitude != null)
                putDouble(ARG_LATITUDE, latitude ?: Double.NaN)
                putDouble(ARG_LONGITUDE, longitude ?: Double.NaN)
            }
        }
    }
}
