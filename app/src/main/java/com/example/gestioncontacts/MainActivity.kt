package com.example.gestioncontacts

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.commit
import androidx.fragment.app.replace
import com.example.gestioncontacts.databinding.ActivityMainBinding

/**
 * Activité unique hébergeant les fragments dynamiques dans FragmentContainerView (TP5-3).
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        if (savedInstanceState == null) {
            supportFragmentManager.commit {
                setReorderingAllowed(true)
                replace<ListeContactsFragment>(R.id.fragment_container)
            }
        }

        supportFragmentManager.addOnBackStackChangedListener {
            mettreAJourBarreNavigation()
        }
        mettreAJourBarreNavigation()
    }

    override fun onSupportNavigateUp(): Boolean {
        supportFragmentManager.popBackStack()
        return true
    }

    private fun mettreAJourBarreNavigation() {
        val enProfondeur = supportFragmentManager.backStackEntryCount > 0
        supportActionBar?.setDisplayHomeAsUpEnabled(enProfondeur)

        val fragmentActuel = supportFragmentManager.findFragmentById(R.id.fragment_container)
        supportActionBar?.title = when (fragmentActuel) {
            is DetailContactFragment -> getString(R.string.titre_detail_contact)
            is CarteContactFragment -> getString(R.string.titre_carte_contact)
            else -> getString(R.string.titre_liste_contacts)
        }
    }
}
