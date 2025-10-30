package com.proyecto.nutriapp.ui.activities.nutricionista

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.proyecto.nutriapp.R
import com.proyecto.nutriapp.ui.activities.nutricionista.AddRecipeActivity
import com.proyecto.nutriapp.ui.activities.nutricionista.EditRecipeActivity
import com.proyecto.nutriapp.ui.activities.LoginActivity
import com.proyecto.nutriapp.ui.activities.SendMessageActivity

class NutricionistaDashboardActivity : AppCompatActivity() {

    private lateinit var btnAddRecipe: Button
    private lateinit var btnEditRecipe: Button
    private lateinit var btnDeleteRecipe: Button
    private lateinit var btnSendMessage: Button
    private lateinit var btnLogout: Button


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nutricionista_dashboard)

        // Ocultar la ActionBar
        supportActionBar?.hide()

        // Referencias a los botones
        btnAddRecipe = findViewById(R.id.buttonAddRecipe)
        btnEditRecipe = findViewById(R.id.buttonEditRecipe)
        btnDeleteRecipe = findViewById(R.id.buttonDeleteRecipe)
        btnSendMessage = findViewById(R.id.buttonSendMessage)
        btnLogout = findViewById(R.id.buttonLogout)

        // Eventos de clic
        btnAddRecipe.setOnClickListener {
            startActivity(Intent(this, AddRecipeActivity::class.java))
        }

        btnEditRecipe.setOnClickListener {
            startActivity(Intent(this, EditRecipeActivity::class.java))
        }

        btnDeleteRecipe.setOnClickListener {
            startActivity(Intent(this, DeleteRecipeActivity::class.java))
        }

        btnSendMessage.setOnClickListener {
            startActivity(Intent(this, SendMessageActivity::class.java))
        }

        btnLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}
