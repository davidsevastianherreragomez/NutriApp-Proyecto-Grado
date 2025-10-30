package com.proyecto.nutriapp.ui.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import com.google.firebase.auth.FirebaseAuth
import com.proyecto.nutriapp.R
import com.proyecto.nutriapp.core.BaseActivity
import com.proyecto.nutriapp.core.Constants
import com.proyecto.nutriapp.core.GlideLoader
import com.proyecto.nutriapp.databinding.ActivitySettingsBinding
import com.proyecto.nutriapp.firestore.FireStoreClass
import com.proyecto.nutriapp.models.User

class SettingsActivity : BaseActivity(), View.OnClickListener {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var mUserDetails: User

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupActionBar()

        binding.textViewEdit.setOnClickListener(this)
        binding.buttonLogout.setOnClickListener(this)
    }

    /** Configura la barra de herramientas con botón de retroceso */
    private fun setupActionBar() {
        setSupportActionBar(binding.toolbarSettings)
        supportActionBar?.let { actionBar ->
            actionBar.setDisplayHomeAsUpEnabled(true)
            actionBar.setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }
        binding.toolbarSettings.setNavigationOnClickListener { onBackPressed() }
    }

    /** Obtiene los datos del usuario desde Firestore */
    private fun getUserDetails() {
        showProgressDialog()
        FireStoreClass().getUserDetails(this)
    }

    /** Llamado cuando los datos del usuario se obtienen correctamente */
    fun userDetailsSuccess(user: User) {
        mUserDetails = user
        hideProgressDialog()

        GlideLoader(this).loadUserPicture(user.image, binding.imageViewUserPhoto)
        binding.textViewName.text = "${user.firstname} ${user.lastname}"
        binding.textViewGender.text = user.gender
        binding.textViewEmail.text = user.email
    }

    /** Al volver a la actividad, refresca los datos del usuario */
    override fun onResume() {
        super.onResume()
        getUserDetails()
    }

    /** Controla los clics de los botones */
    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.textViewEdit -> {
                val intent = Intent(this, UserProfileActivity::class.java)
                intent.putExtra(Constants.ExtraUserDetails, mUserDetails)
                startActivity(intent)
            }

            R.id.buttonLogout -> {
                FirebaseAuth.getInstance().signOut()
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }
    }
}
