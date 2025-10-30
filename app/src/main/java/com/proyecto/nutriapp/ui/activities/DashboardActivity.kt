package com.proyecto.nutriapp.ui.activities

import android.os.Bundle
import android.view.View
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.proyecto.nutriapp.R
import com.proyecto.nutriapp.core.BaseActivity
import com.proyecto.nutriapp.databinding.ActivityDashboardBinding
import com.proyecto.nutriapp.ui.fragments.home.HomeFragment
import com.proyecto.nutriapp.ui.fragments.dashboard.DashboardFragment
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class DashboardActivity : BaseActivity() {

    private lateinit var binding: ActivityDashboardBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //  Eliminar espacio blanco superior (status bar transparente)
        window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                        View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                )
        window.statusBarColor = android.graphics.Color.TRANSPARENT

        //  Configurar navegación inferior
        val navView: BottomNavigationView = binding.navView
        val navController = findNavController(R.id.nav_host_fragment_activity_dashboard)

        val appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.navigation_home,
                R.id.navigation_dashboard,
                R.id.navigation_notifications
            )
        )

        navView.setupWithNavController(navController)

        // Detectar cuando el usuario toca el mismo ícono de nuevo
        navView.setOnItemReselectedListener { item ->
            val currentFragment =
                supportFragmentManager.findFragmentById(R.id.nav_host_fragment_activity_dashboard)
                    ?.childFragmentManager?.fragments?.firstOrNull()

            when (item.itemId) {

                R.id.navigation_dashboard -> {
                    if (currentFragment is DashboardFragment) {
                        //  Refresca la lista de favoritos
                        currentFragment.onResume()
                    }
                }
            }
        }

//  Ejecutar cada hora
        val reminderWork = PeriodicWorkRequestBuilder<com.proyecto.nutriapp.workers.ReminderWorker>(1, TimeUnit.HOURS)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "nutriapp_hourly_reminder",
            androidx.work.ExistingPeriodicWorkPolicy.KEEP,
            reminderWork
        )

    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        doubleBackToExit()
    }
}
