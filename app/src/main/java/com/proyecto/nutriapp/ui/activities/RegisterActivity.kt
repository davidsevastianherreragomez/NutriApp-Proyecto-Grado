package com.proyecto.nutriapp.ui.activities

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.TextUtils
import android.widget.Toast
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.proyecto.nutriapp.core.BaseActivity
import com.proyecto.nutriapp.databinding.ActivityRegisterBinding
import com.proyecto.nutriapp.firestore.FireStoreClass
import com.proyecto.nutriapp.models.User

class RegisterActivity : BaseActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inicializa Firebase (si aún no está inicializado)
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this)
        }

        // Link para volver al login
        binding.loginLink.setOnClickListener {
            onBackPressed()
        }

        // Botón de registro
        binding.registerButton.setOnClickListener {
            validateRegister()
        }
    }

    /** Valida los campos del formulario antes del registro */
    private fun validateRegister() {
        when {
            TextUtils.isEmpty(binding.firstName.text.toString().trim { it <= ' ' }) -> {
                showToast("Por favor ingresa tu nombre")
            }

            TextUtils.isEmpty(binding.lastName.text.toString().trim { it <= ' ' }) ||
                    binding.lastName.length() <= 1 -> {
                showToast("Por favor ingresa tu apellido")
            }

            TextUtils.isEmpty(binding.registerEmail.text.toString().trim { it <= ' ' }) -> {
                showToast("Por favor ingresa tu email")
            }

            TextUtils.isEmpty(binding.registerPassword.text.toString().trim { it <= ' ' }) -> {
                showToast("Por favor ingresa tu contraseña")
            }

            TextUtils.isEmpty(binding.confirmPassword.text.toString().trim { it <= ' ' }) -> {
                showToast("Por favor confirma tu contraseña")
            }

            binding.confirmPassword.text.toString().trim { it <= ' ' } !=
                    binding.registerPassword.text.toString().trim { it <= ' ' } -> {
                showToast("Contraseñas no coinciden")
            }

            !binding.termsCheckbox.isChecked -> {
                showToast("Debes aceptar los terminos y condiciones")
            }

            else -> {
                registerUser()
            }
        }
    }

    /** Muestra un mensaje corto */
    private fun showToast(message: String) {
        Toast.makeText(this@RegisterActivity, message, Toast.LENGTH_LONG).show()
    }

    /** Crea un nuevo usuario en Firebase Authentication y Firestore */
    private fun registerUser() {
        showProgressDialog()

        val email = binding.registerEmail.text.toString().trim { it <= ' ' }
        val password = binding.registerPassword.text.toString().trim { it <= ' ' }

        FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(OnCompleteListener<AuthResult> { task ->
                if (task.isSuccessful) {
                    val firebaseUser: FirebaseUser = task.result!!.user!!

                    val user = User(
                        firebaseUser.uid,
                        binding.firstName.text.toString().trim { it <= ' ' },
                        binding.lastName.text.toString().trim { it <= ' ' },
                        binding.registerEmail.text.toString().trim { it <= ' ' }
                    )

                    // Guarda el usuario en Firestore
                    FireStoreClass().registerUser(this@RegisterActivity, user)
                } else {
                    hideProgressDialog()
                    showToast(task.exception?.message ?: "Fallo al registrarse")
                }
            })
    }

    /** Se ejecuta cuando el registro es exitoso */
    fun userRegistrationSuccess() {
        hideProgressDialog()

        Toast.makeText(
            this@RegisterActivity,
            "Te has registrado correctamente.",
            Toast.LENGTH_LONG
        ).show()

        val intent = Intent(this@RegisterActivity, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }
}
