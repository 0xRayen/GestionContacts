package com.example.gestioncontacts

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.gestioncontacts.databinding.ActivityDetailBinding
import java.io.File

/**
 * Activité de consultation et modification d'un contact (Version 2 / TP5-2).
 * Gère les Intents implicites (appel, e-mail), la sélection de photo depuis la galerie,
 * la prise de photo via caméra + FileProvider, et le retour de résultat à MainActivity.
 */
class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    private var contactId: Long = -1L
    private var currentPhotoUri: String? = null
    private var pendingCameraUri: String? = null

    private val galerieLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
                // Certains fournisseurs n'accordent pas de permission persistante
            }
            currentPhotoUri = uri.toString()
            ContactListAdapter.afficherPhotoContact(binding.ivPhotoDetail, currentPhotoUri)
        } else {
            Toast.makeText(this, getString(R.string.msg_galerie_annulee), Toast.LENGTH_SHORT).show()
        }
    }

    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { succes: Boolean ->
        if (succes && pendingCameraUri != null) {
            currentPhotoUri = pendingCameraUri
            ContactListAdapter.afficherPhotoContact(binding.ivPhotoDetail, currentPhotoUri)
        } else {
            Toast.makeText(this, getString(R.string.msg_photo_annulee), Toast.LENGTH_SHORT).show()
        }
        pendingCameraUri = null
    }

    private val permissionCameraLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { accordee: Boolean ->
        if (accordee) {
            lancerCaptureCamera()
        } else {
            Toast.makeText(
                this,
                getString(R.string.msg_permission_camera_refusee),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener {
            annulerEtFermer()
        }

        contactId = intent.getLongExtra(EXTRA_ID, -1L)

        if (savedInstanceState == null) {
            binding.etNom.setText(intent.getStringExtra(EXTRA_NOM).orEmpty())
            binding.etPrenom.setText(intent.getStringExtra(EXTRA_PRENOM).orEmpty())
            binding.etTelephone.setText(intent.getStringExtra(EXTRA_TELEPHONE).orEmpty())
            binding.etEmail.setText(intent.getStringExtra(EXTRA_EMAIL).orEmpty())
            currentPhotoUri = intent.getStringExtra(EXTRA_PHOTO_URI)
        } else {
            currentPhotoUri = savedInstanceState.getString(STATE_PHOTO_URI)
            pendingCameraUri = savedInstanceState.getString(STATE_PENDING_CAMERA_URI)
        }

        ContactListAdapter.afficherPhotoContact(binding.ivPhotoDetail, currentPhotoUri)
        configurerBoutons()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(STATE_PHOTO_URI, currentPhotoUri)
        outState.putString(STATE_PENDING_CAMERA_URI, pendingCameraUri)
    }

    private fun configurerBoutons() {
        binding.btnAppeler.setOnClickListener {
            lancerAppel()
        }

        binding.btnEmail.setOnClickListener {
            envoyerEmail()
        }

        binding.btnGalerie.setOnClickListener {
            choisirPhotoGalerie()
        }

        binding.btnCamera.setOnClickListener {
            verifierEtOuvrirCamera()
        }

        binding.btnEnregistrer.setOnClickListener {
            enregistrerModifications()
        }

        binding.btnAnnuler.setOnClickListener {
            annulerEtFermer()
        }
    }

    private fun lancerAppel() {
        val telephone = binding.etTelephone.text.toString().trim()
        if (telephone.isEmpty()) {
            Toast.makeText(this, getString(R.string.msg_telephone_vide), Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", telephone, null))
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, getString(R.string.msg_aucune_app_appel), Toast.LENGTH_SHORT)
                .show()
        }
    }

    private fun envoyerEmail() {
        val email = binding.etEmail.text.toString().trim()
        if (email.isEmpty()) {
            Toast.makeText(this, getString(R.string.msg_email_vide), Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:")
            putExtra(Intent.EXTRA_EMAIL, arrayOf(email))
        }
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, getString(R.string.msg_aucune_app_email), Toast.LENGTH_SHORT)
                .show()
        }
    }

    private fun choisirPhotoGalerie() {
        try {
            galerieLauncher.launch(arrayOf("image/*"))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, getString(R.string.msg_aucune_app_galerie), Toast.LENGTH_SHORT)
                .show()
        }
    }

    private fun verifierEtOuvrirCamera() {
        if (!packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)) {
            Toast.makeText(this, getString(R.string.msg_camera_indisponible), Toast.LENGTH_SHORT)
                .show()
            return
        }

        val permissionAccordee = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (permissionAccordee) {
            lancerCaptureCamera()
        } else {
            permissionCameraLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun lancerCaptureCamera() {
        try {
            val dossierImages = File(cacheDir, "images").apply { mkdirs() }
            val fichierPhoto = File(dossierImages, "contact_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(
                this,
                "${packageName}.fileprovider",
                fichierPhoto
            )
            pendingCameraUri = uri.toString()
            cameraLauncher.launch(uri)
        } catch (_: ActivityNotFoundException) {
            pendingCameraUri = null
            Toast.makeText(this, getString(R.string.msg_camera_indisponible), Toast.LENGTH_SHORT)
                .show()
        } catch (_: Exception) {
            pendingCameraUri = null
            Toast.makeText(this, getString(R.string.msg_camera_indisponible), Toast.LENGTH_SHORT)
                .show()
        }
    }

    private fun enregistrerModifications() {
        val nom = binding.etNom.text.toString().trim()
        val prenom = binding.etPrenom.text.toString().trim()
        val telephone = binding.etTelephone.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()

        binding.etNom.error = null
        binding.etPrenom.error = null
        binding.etTelephone.error = null
        binding.etEmail.error = null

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

        if (!valide) {
            Toast.makeText(this, getString(R.string.err_champs_obligatoires), Toast.LENGTH_SHORT)
                .show()
            return
        }

        val resultat = Intent().apply {
            putExtra(EXTRA_ID, contactId)
            putExtra(EXTRA_NOM, nom)
            putExtra(EXTRA_PRENOM, prenom)
            putExtra(EXTRA_TELEPHONE, telephone)
            putExtra(EXTRA_EMAIL, email)
            putExtra(EXTRA_PHOTO_URI, currentPhotoUri)
        }
        setResult(Activity.RESULT_OK, resultat)
        Toast.makeText(this, getString(R.string.msg_contact_enregistre), Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun annulerEtFermer() {
        setResult(Activity.RESULT_CANCELED)
        finish()
    }

    companion object {
        const val EXTRA_ID = "extra_contact_id"
        const val EXTRA_NOM = "extra_contact_nom"
        const val EXTRA_PRENOM = "extra_contact_prenom"
        const val EXTRA_TELEPHONE = "extra_contact_telephone"
        const val EXTRA_EMAIL = "extra_contact_email"
        const val EXTRA_PHOTO_URI = "extra_contact_photo_uri"

        private const val STATE_PHOTO_URI = "state_photo_uri"
        private const val STATE_PENDING_CAMERA_URI = "state_pending_camera_uri"
    }
}
