package com.proyecto.nutriapp.ui.activities

import android.os.Bundle
import android.widget.Toast
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.proyecto.nutriapp.core.BaseActivity
import com.proyecto.nutriapp.databinding.ActivityForgotPasswordBinding

class ForgotPasswordActivity : BaseActivity() {

    private lateinit var binding: ActivityForgotPasswordBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inicializa Firebase (por si no está ya inicializado)
        FirebaseApp.initializeApp(this)

        binding.buttonForgot.setOnClickListener {
            forgotPassword()
        }

        binding.backToLoginText.setOnClickListener {
            onBackPressed()
        }
    }

    /** Envía un correo de recuperación de contraseña al usuario */
    private fun forgotPassword() {
        showProgressDialog()

        val email: String = binding.sendEmail.text.toString().trim { it <= ' ' }

        if (email.isEmpty()) {
            hideProgressDialog()
            Toast.makeText(
                this@ForgotPasswordActivity,
                "Por favor ingresa tu email",
                Toast.LENGTH_LONG
            ).show()
        } else {
            FirebaseAuth.getInstance().sendPasswordResetEmail(email)
                .addOnCompleteListener { task ->
                    hideProgressDialog()

                    if (task.isSuccessful) {
                        Toast.makeText(
                            this@ForgotPasswordActivity,
                            "Email enviado para reestablecer tu contraseña, por favor revisa tu inbox.",
                            Toast.LENGTH_LONG
                        ).show()
                        finish()
                    } else {
                        Toast.makeText(
                            this@ForgotPasswordActivity,
                            task.exception?.message ?: "Un error a ocurrido",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }
    }
}
