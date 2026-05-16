package com.example.grama_suvidha

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.onNavDestinationSelected
import androidx.navigation.ui.setupActionBarWithNavController
import com.example.grama_suvidha.databinding.ActivityMainBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private var currentLanguage = "en"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup Toolbar
        setSupportActionBar(binding.toolbar)

        // Setup Navigation
        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        // This connects the Action Bar with the Nav Controller
        setupActionBarWithNavController(navController)

        // Get the saved language from the device
        val prefs = getSharedPreferences("Settings", Context.MODE_PRIVATE)
        currentLanguage = prefs.getString("My_Lang", "en") ?: "en"

        updateButtonText()

        binding.btnToggleLanguage.setOnClickListener {
            currentLanguage = when (currentLanguage) {
                "en" -> "kn"
                "kn" -> "hi"
                else -> "en"
            }
            prefs.edit().putString("My_Lang", currentLanguage).apply()
            setLocale(currentLanguage)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        
        // Hide profile icon if we are on LoginFragment
        navController.addOnDestinationChangedListener { _, destination, _ ->
            menu?.findItem(R.id.profileFragment)?.isVisible = destination.id != R.id.loginFragment
        }

        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return item.onNavDestinationSelected(navController) || super.onOptionsItemSelected(item)
    }

    private fun updateButtonText() {
        binding.btnToggleLanguage.text = when (currentLanguage) {
            "en" -> "English"
            "kn" -> "ಕನ್ನಡ"
            "hi" -> "हिंदी"
            else -> "Language"
        }
    }

    private fun setLocale(languageCode: String) {
        val locale = Locale(languageCode)
        Locale.setDefault(locale)
        val config = Configuration()
        config.setLocale(locale)
        resources.updateConfiguration(config, resources.displayMetrics)
        recreate()
    }

    // FIXED: This now correctly handles the back button click in the toolbar
    override fun onSupportNavigateUp(): Boolean {
        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
}