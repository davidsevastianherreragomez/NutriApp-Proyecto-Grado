package com.proyecto.nutriapp.ui.activities

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.view.View
import android.widget.Toast
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.proyecto.nutriapp.R
import com.proyecto.nutriapp.core.BaseActivity
import com.proyecto.nutriapp.core.Constants
import com.proyecto.nutriapp.databinding.ActivityLoginBinding
import com.proyecto.nutriapp.firestore.FireStoreClass
import com.proyecto.nutriapp.models.User
import android.util.Log
import com.proyecto.nutriapp.ui.activities.nutricionista.NutricionistaDashboardActivity

class LoginActivity : BaseActivity(), View.OnClickListener {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inicializa Firebase solo si aún no está
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this)
        }

        val currentUser = FirebaseAuth.getInstance().currentUser

        if (currentUser != null) {
            showProgressDialog()
            FireStoreClass().getUserDetails(this@LoginActivity)
            return
        }

        // Listeners
        binding.register.setOnClickListener(this)
        binding.buttonLogin.setOnClickListener(this)
        binding.tvForgotPassword.setOnClickListener(this)
    }

    /** Controla los clics de los botones */
    override fun onClick(view: View?) {
        when (view?.id) {
            R.id.register -> {
                startActivity(Intent(this@LoginActivity, RegisterActivity::class.java))
            }
            R.id.buttonLogin -> {
                validateUser()
            }
            R.id.tvForgotPassword -> {
                startActivity(Intent(this@LoginActivity, ForgotPasswordActivity::class.java))
            }
        }
    }

    /** Valida que los campos no estén vacíos */
    private fun validateUser() {
        val email = binding.inputEmail.text.toString().trim { it <= ' ' }
        val password = binding.inputPassword.text.toString().trim { it <= ' ' }

        when {
            TextUtils.isEmpty(email) -> {
                Toast.makeText(this, "Por favor ingrese su email", Toast.LENGTH_LONG).show()
            }

            TextUtils.isEmpty(password) -> {
                Toast.makeText(this, "Por favor ingrese su contraseña", Toast.LENGTH_LONG).show()
            }

            else -> {
                loginUser(email, password)
            }
        }
    }

    /** Inicia sesión con Firebase */
    private fun loginUser(email: String, password: String) {
        showProgressDialog()

        FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                hideProgressDialog()

                if (task.isSuccessful) {
                    Toast.makeText(
                        this,
                        "Has iniciado sesión correctamente",
                        Toast.LENGTH_SHORT
                    ).show()
                    FireStoreClass().getUserDetails(this@LoginActivity)
                } else {
                    Toast.makeText(
                        this,
                        task.exception?.message ?: "Ha ocurrido un error",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    /** Cuando el usuario inicia sesión correctamente */
    fun userLoggedInSuccess(user: User) {
        hideProgressDialog()

        Log.d("LOGIN_DEBUG", "userLoggedInSuccess -> email=${user.email}")

        when {
            // Si es el nutricionista, entra a su panel
            user.email == Constants.NUTRICIONISTA_EMAIL -> {
                val intent = Intent(this, NutricionistaDashboardActivity::class.java)
                startActivity(intent)
            }

            // Si no ha completado perfil, va al registro de perfil
            user.profileCompleted == 0 -> {
                val intent = Intent(this, UserProfileActivity::class.java)
                intent.putExtra(Constants.ExtraUserDetails, user)
                startActivity(intent)
            }

            // Si es usuario normal
            else -> {
                val intent = Intent(this, DashboardActivity::class.java)
                startActivity(intent)
            }
        }

        finish()
    }
}
