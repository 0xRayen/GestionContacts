package com.example.gestioncontacts

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.util.Patterns
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.commit
import androidx.lifecycle.lifecycleScope
import com.example.gestioncontacts.data.Contact
import com.example.gestioncontacts.data.PhotoStorageHelper
import com.example.gestioncontacts.databinding.FragmentDetailContactBinding
import com.example.gestioncontacts.prefs.PreferencesManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Fragment de création, consultation, modification et suppression d'un contact (TP5-4).
 */
class DetailContactFragment : Fragment() {

    private var _binding: FragmentDetailContactBinding? = null
    private val binding get() = requireNotNull(_binding)

    private val viewModel: ContactViewModel by activityViewModels()

    private var contactId: Long = 0L
    private var currentPhotoUri: String? = null
    private var pendingCameraUri: String? = null
    private var donneesInitialisees: Boolean = false

    private val galerieLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            copierEtAfficherPhoto(uri)
        } else {
            Toast.makeText(
                requireContext(),
                getString(R.string.msg_galerie_annulee),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { succes: Boolean ->
        val uriCapturee = pendingCameraUri?.let { Uri.parse(it) }
        pendingCameraUri = null
        if (succes && uriCapturee != null) {
            copierEtAfficherPhoto(uriCapturee)
        } else {
            Toast.makeText(
                requireContext(),
                getString(R.string.msg_photo_annulee),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private val permissionCameraLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { accordee: Boolean ->
        if (accordee) {
            lancerCaptureCamera()
        } else {
            Toast.makeText(
                requireContext(),
                getString(R.string.msg_permission_camera_refusee),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        contactId = arguments?.getLong(ARG_CONTACT_ID, 0L) ?: 0L
        if (savedInstanceState != null) {
            donneesInitialisees = savedInstanceState.getBoolean(STATE_DONNEES_INITIALISEES, false)
            currentPhotoUri = savedInstanceState.getString(STATE_PHOTO_URI)
            pendingCameraUri = savedInstanceState.getString(STATE_PENDING_CAMERA_URI)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailContactBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSupprimer.isVisible = contactId > 0L

        if (donneesInitialisees) {
            PhotoStorageHelper.chargerPhotoContact(binding.ivPhotoDetail, currentPhotoUri)
        } else if (contactId > 0L) {
            viewModel.chargerContactParId(contactId) { contact ->
                if (_binding == null) return@chargerContactParId
                if (contact == null) {
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.err_contact_introuvable),
                        Toast.LENGTH_SHORT
                    ).show()
                    parentFragmentManager.popBackStack()
                    return@chargerContactParId
                }
                binding.etNom.setText(contact.nom)
                binding.etPrenom.setText(contact.prenom)
                binding.etTelephone.setText(contact.telephone)
                binding.etEmail.setText(contact.email.orEmpty())
                binding.etLatitude.setText(contact.latitude?.toString().orEmpty())
                binding.etLongitude.setText(contact.longitude?.toString().orEmpty())
                currentPhotoUri = contact.photoUri
                donneesInitialisees = true
                PhotoStorageHelper.chargerPhotoContact(binding.ivPhotoDetail, currentPhotoUri)
            }
        } else {
            donneesInitialisees = true
            PhotoStorageHelper.chargerPhotoContact(binding.ivPhotoDetail, currentPhotoUri)
        }

        configurerBoutons()
    }

    override fun onResume() {
        super.onResume()
        appliquerPreferences()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(STATE_DONNEES_INITIALISEES, donneesInitialisees)
        outState.putString(STATE_PHOTO_URI, currentPhotoUri)
        outState.putString(STATE_PENDING_CAMERA_URI, pendingCameraUri)
    }

    fun estModeCreation(): Boolean =
        (arguments?.getLong(ARG_CONTACT_ID, 0L) ?: 0L) == 0L

    private fun appliquerPreferences() {
        val prefs = PreferencesManager(requireContext()).lirePreferences()
        binding.etNom.setTextSize(TypedValue.COMPLEX_UNIT_SP, prefs.taillePoliceSp)
        binding.etNom.setTextColor(prefs.couleurTexte)
        binding.etPrenom.setTextSize(TypedValue.COMPLEX_UNIT_SP, prefs.taillePoliceSp)
        binding.etPrenom.setTextColor(prefs.couleurTexte)
        binding.etTelephone.setTextSize(TypedValue.COMPLEX_UNIT_SP, prefs.taillePoliceSp)
    }

    private fun configurerBoutons() {
        binding.btnAppeler.setOnClickListener { lancerAppel() }
        binding.btnEmail.setOnClickListener { envoyerEmail() }
        binding.btnGalerie.setOnClickListener { choisirPhotoGalerie() }
        binding.btnCamera.setOnClickListener { verifierEtOuvrirCamera() }
        binding.btnVoirCarte.setOnClickListener { ouvrirCarte() }
        binding.btnEnregistrer.setOnClickListener { enregistrerContact() }
        binding.btnAnnuler.setOnClickListener { parentFragmentManager.popBackStack() }
        binding.btnSupprimer.setOnClickListener { confirmerSuppression() }
    }

    private fun copierEtAfficherPhoto(sourceUri: Uri) {
        val appContext = requireContext().applicationContext
        viewLifecycleOwner.lifecycleScope.launch {
            val cheminInterne = withContext(Dispatchers.IO) {
                PhotoStorageHelper.copierImageStockageInterne(appContext, sourceUri)
            }
            if (_binding == null) return@launch
            if (cheminInterne != null) {
                currentPhotoUri = cheminInterne
                PhotoStorageHelper.chargerPhotoContact(binding.ivPhotoDetail, currentPhotoUri)
            } else {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.err_copie_photo),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun lancerAppel() {
        val telephone = binding.etTelephone.text?.toString().orEmpty().trim()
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

    private fun envoyerEmail() {
        val email = binding.etEmail.text?.toString().orEmpty().trim()
        if (email.isEmpty()) {
            Toast.makeText(
                requireContext(),
                getString(R.string.msg_email_vide),
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:")
            putExtra(Intent.EXTRA_EMAIL, arrayOf(email))
        }
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                requireContext(),
                getString(R.string.msg_aucune_app_email),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun choisirPhotoGalerie() {
        try {
            galerieLauncher.launch(arrayOf("image/*"))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                requireContext(),
                getString(R.string.msg_aucune_app_galerie),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun verifierEtOuvrirCamera() {
        val ctx = requireContext()
        if (!ctx.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)) {
            Toast.makeText(
                ctx,
                getString(R.string.msg_camera_indisponible),
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val accordee = ContextCompat.checkSelfPermission(
            ctx,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (accordee) {
            lancerCaptureCamera()
        } else {
            permissionCameraLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun lancerCaptureCamera() {
        val ctx = requireContext()
        try {
            val dossierImages = File(ctx.cacheDir, "images").apply { mkdirs() }
            val fichierPhoto = File(dossierImages, "capture_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(
                ctx,
                "${ctx.packageName}.fileprovider",
                fichierPhoto
            )
            pendingCameraUri = uri.toString()
            cameraLauncher.launch(uri)
        } catch (_: Exception) {
            pendingCameraUri = null
            Toast.makeText(
                ctx,
                getString(R.string.msg_camera_indisponible),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun ouvrirCarte() {
        binding.etLatitude.error = null
        binding.etLongitude.error = null

        val latTexte = binding.etLatitude.text?.toString().orEmpty()
        val lngTexte = binding.etLongitude.text?.toString().orEmpty()
        val nomComplet = listOf(
            binding.etNom.text?.toString().orEmpty().trim(),
            binding.etPrenom.text?.toString().orEmpty().trim()
        ).filter { it.isNotEmpty() }.joinToString(" ")

        when (val res = ContactValidator.validateCoordinates(latTexte, lngTexte)) {
            is ContactValidator.CoordValidationResult.Empty -> {
                naviguerVersCarte(nomComplet, null, null)
            }
            is ContactValidator.CoordValidationResult.Valid -> {
                naviguerVersCarte(nomComplet, res.latitude, res.longitude)
            }
            is ContactValidator.CoordValidationResult.Invalid -> {
                afficherErreurGps(res.error)
            }
        }
    }

    private fun naviguerVersCarte(nomComplet: String, latitude: Double?, longitude: Double?) {
        parentFragmentManager.commit {
            setReorderingAllowed(true)
            replace(
                R.id.fragment_container,
                CarteContactFragment.newInstance(contactId, nomComplet, latitude, longitude)
            )
            addToBackStack(null)
        }
    }

    private fun afficherErreurGps(erreur: ContactValidator.CoordError) {
        val message = when (erreur) {
            ContactValidator.CoordError.PARTIAL -> {
                binding.etLatitude.error = getString(R.string.err_gps_partiel)
                binding.etLongitude.error = getString(R.string.err_gps_partiel)
                getString(R.string.err_gps_partiel)
            }
            ContactValidator.CoordError.NON_NUMERIC -> {
                binding.etLatitude.error = getString(R.string.err_gps_non_numerique)
                binding.etLongitude.error = getString(R.string.err_gps_non_numerique)
                getString(R.string.err_gps_non_numerique)
            }
            ContactValidator.CoordError.LAT_OUT_OF_RANGE -> {
                binding.etLatitude.error = getString(R.string.err_latitude_plage)
                getString(R.string.err_latitude_plage)
            }
            ContactValidator.CoordError.LNG_OUT_OF_RANGE -> {
                binding.etLongitude.error = getString(R.string.err_longitude_plage)
                getString(R.string.err_longitude_plage)
            }
        }
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    private fun enregistrerContact() {
        val nom = binding.etNom.text?.toString().orEmpty().trim()
        val prenom = binding.etPrenom.text?.toString().orEmpty().trim()
        val telephone = binding.etTelephone.text?.toString().orEmpty().trim()
        val email = binding.etEmail.text?.toString().orEmpty().trim()
        val latTexte = binding.etLatitude.text?.toString().orEmpty()
        val lngTexte = binding.etLongitude.text?.toString().orEmpty()

        binding.etNom.error = null
        binding.etPrenom.error = null
        binding.etTelephone.error = null
        binding.etEmail.error = null
        binding.etLatitude.error = null
        binding.etLongitude.error = null

        var valide = true
        if (nom.isEmpty()) {
            binding.etNom.error = getString(R.string.err_nom_obligatoire)
            valide = false
        }
        if (prenom.isEmpty()) {
            binding.etPrenom.error = getString(R.string.err_prenom_obligatoire)
            valide = false
        }
        if (telephone.isEmpty()) {
            binding.etTelephone.error = getString(R.string.err_telephone_obligatoire)
            valide = false
        }
        if (email.isNotEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.error = getString(R.string.err_email_invalide)
            valide = false
        }

        val coordResult = ContactValidator.validateCoordinates(latTexte, lngTexte)
        if (coordResult is ContactValidator.CoordValidationResult.Invalid) {
            afficherErreurGps(coordResult.error)
            valide = false
        }

        if (!valide) {
            Toast.makeText(
                requireContext(),
                getString(R.string.err_champs_obligatoires),
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val (lat, lng) = when (coordResult) {
            is ContactValidator.CoordValidationResult.Valid ->
                coordResult.latitude to coordResult.longitude
            else -> null to null
        }

        val contact = Contact(
            id = contactId,
            nom = nom,
            prenom = prenom,
            telephone = telephone,
            email = email.ifEmpty { null },
            photoUri = currentPhotoUri,
            latitude = lat,
            longitude = lng
        )

        viewModel.enregistrerContact(contact) { succes ->
            if (!isAdded) return@enregistrerContact
            if (succes) {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.msg_contact_enregistre),
                    Toast.LENGTH_SHORT
                ).show()
                parentFragmentManager.popBackStack()
            } else {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.err_enregistrement_bdd),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun confirmerSuppression() {
        if (contactId <= 0L) return
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.dialog_suppression_titre)
            .setMessage(R.string.dialog_suppression_message)
            .setNegativeButton(R.string.btn_annuler, null)
            .setPositiveButton(R.string.btn_supprimer) { _, _ ->
                viewModel.supprimerContact(contactId) { succes ->
                    if (!isAdded) return@supprimerContact
                    if (succes) {
                        Toast.makeText(
                            requireContext(),
                            getString(R.string.msg_contact_supprime),
                            Toast.LENGTH_SHORT
                        ).show()
                        parentFragmentManager.popBackStack()
                    } else {
                        Toast.makeText(
                            requireContext(),
                            getString(R.string.err_suppression_bdd),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
            .show()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    companion object {
        private const val ARG_CONTACT_ID = "arg_contact_id"
        private const val STATE_DONNEES_INITIALISEES = "state_donnees_initialisees"
        private const val STATE_PHOTO_URI = "state_photo_uri"
        private const val STATE_PENDING_CAMERA_URI = "state_pending_camera_uri"

        fun newInstance(contactId: Long): DetailContactFragment =
            DetailContactFragment().apply {
                arguments = Bundle().apply {
                    putLong(ARG_CONTACT_ID, contactId)
                }
            }
    }
}
