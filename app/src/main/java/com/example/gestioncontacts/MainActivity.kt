package com.example.gestioncontacts

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.commit
import androidx.fragment.app.replace
import com.example.gestioncontacts.databinding.ActivityMainBinding

/**
 * Activité unique hébergeant les fragments dynamiques et le menu Paramètres (TP5-4).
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

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        val surParametres =
            supportFragmentManager.findFragmentById(R.id.fragment_container) is ParametresFragment
        menu.findItem(R.id.action_parametres)?.isVisible = !surParametres
        return super.onPrepareOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_parametres) {
            ouvrirParametres()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onSupportNavigateUp(): Boolean {
        supportFragmentManager.popBackStack()
        return true
    }

    private fun ouvrirParametres() {
        val actuel = supportFragmentManager.findFragmentById(R.id.fragment_container)
        if (actuel is ParametresFragment) return

        supportFragmentManager.commit {
            setReorderingAllowed(true)
            replace<ParametresFragment>(R.id.fragment_container)
            addToBackStack(null)
        }
    }

    private fun mettreAJourBarreNavigation() {
        val enProfondeur = supportFragmentManager.backStackEntryCount > 0
        supportActionBar?.setDisplayHomeAsUpEnabled(enProfondeur)

        val fragmentActuel = supportFragmentManager.findFragmentById(R.id.fragment_container)
        supportActionBar?.title = when (fragmentActuel) {
            is DetailContactFragment -> {
                if (fragmentActuel.estModeCreation()) {
                    getString(R.string.titre_nouveau_contact)
                } else {
                    getString(R.string.titre_detail_contact)
                }
            }
            is CarteContactFragment -> getString(R.string.titre_carte_contact)
            is ParametresFragment -> getString(R.string.titre_parametres)
            else -> getString(R.string.titre_liste_contacts)
        }
        invalidateOptionsMenu()
    }
}
