package com.proyecto.nutriapp.ui.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.proyecto.nutriapp.core.Constants
import com.proyecto.nutriapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.hide()


        // Inicializa Firebase si aún no está inicializado
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this)
        }

        // Obtiene los datos del usuario desde SharedPreferences
        val sharedPreferences = getSharedPreferences(
            Constants.My_Shopp_Preferences,
            Context.MODE_PRIVATE
        )

        val username = sharedPreferences.getString(Constants.LoggedInUsername, "") ?: ""
        val email = sharedPreferences.getString(Constants.LoggedInUsernameT, "") ?: ""

        // Muestra los datos del usuario en pantalla
        binding.tvUserId.text = "User: $username"
        binding.tvUserEmail.text = "Email: $email"

        // Botón para cerrar sesión
        binding.buttonLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            startActivity(Intent(this@MainActivity, LoginActivity::class.java))
            finish()
        }
    }
}
