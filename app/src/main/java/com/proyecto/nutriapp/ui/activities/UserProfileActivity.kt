package com.proyecto.nutriapp.ui.activities

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.material.snackbar.BaseTransientBottomBar
import com.google.android.material.snackbar.Snackbar
import com.proyecto.nutriapp.R
import com.proyecto.nutriapp.core.BaseActivity
import com.proyecto.nutriapp.core.Constants
import com.proyecto.nutriapp.core.GlideLoader
import com.proyecto.nutriapp.databinding.ActivityUserProfileBinding
import com.proyecto.nutriapp.firestore.FireStoreClass
import com.proyecto.nutriapp.models.User
import java.io.IOException

class UserProfileActivity : BaseActivity(), View.OnClickListener {

    private lateinit var binding: ActivityUserProfileBinding
    private lateinit var mUserProfileDetail: User

    private var mSelectedImageFileUri: Uri? = null
    private var mUserProfileImageURL: String = ""
    private val selectedEnfermedades = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (intent.hasExtra(Constants.ExtraUserDetails)) {
            mUserProfileDetail = intent.getParcelableExtra(Constants.ExtraUserDetails)!!
        }

        setupUI()

        binding.imageUser.setOnClickListener(this)
        binding.buttonSubmit.setOnClickListener(this)
    }

    /** Configura la interfaz del usuario */
    private fun setupUI() {
        binding.FirstName.setText(mUserProfileDetail.firstname)
        binding.LastName.setText(mUserProfileDetail.lastname)
        binding.Email.isEnabled = false
        binding.Email.setText(mUserProfileDetail.email)

        if (mUserProfileDetail.profileCompleted == 0) {
            binding.topText.text = "Perfil Completo"
            binding.FirstName.isEnabled = false
            binding.LastName.isEnabled = false
        } else {
            binding.topText.text = "Editar Perfil"
            GlideLoader(this).loadUserPicture(mUserProfileDetail.image, binding.imageUser)

            if (mUserProfileDetail.gender == Constants.Male) {
                binding.radioButtonMale.isChecked = true
            } else {
                binding.radioButtonFemale.isChecked = true
            }

            // Cargar enfermedades guardadas (si existen)
            mUserProfileDetail.enfermedades.forEach {
                when (it) {
                    "Diabetes" -> binding.checkDiabetes.isChecked = true
                    "Oncologicos" -> binding.checkOncologicos.isChecked = true
                    "Celiaquía" -> binding.checkCeliaquia.isChecked = true
                    "Obesidad" -> binding.checkObesidad.isChecked = true
                }
            }

            binding.arrowWhite.setOnClickListener { onBackPressed() }
        }
    }

    /** Manejo de clics */
    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.imageUser -> {
                // 🔹 Compatibilidad con Android 13+
                val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    android.Manifest.permission.READ_MEDIA_IMAGES
                } else {
                    android.Manifest.permission.READ_EXTERNAL_STORAGE
                }

                if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
                    Constants.showImageChoose(this)
                } else {
                    ActivityCompat.requestPermissions(
                        this,
                        arrayOf(permission),
                        Constants.ReadStoragePermissionCode
                    )
                }
            }

            R.id.buttonSubmit -> {
                selectedEnfermedades.clear()

                if (binding.checkDiabetes.isChecked) selectedEnfermedades.add("Diabetes")
                if (binding.checkOncologicos.isChecked) selectedEnfermedades.add("Oncologicos")
                if (binding.checkCeliaquia.isChecked) selectedEnfermedades.add("Celiaquía")
                if (binding.checkObesidad.isChecked) selectedEnfermedades.add("Obesidad")

                if (validateUserProfileDetail()) {
                    showProgressDialog()
                    if (mSelectedImageFileUri != null) {
                        FireStoreClass().uploadImageToCloudStorage(this, mSelectedImageFileUri)
                    } else {
                        updateUserProfileDetail()
                    }
                }
            }
        }
    }

    /** Validación básica */
    private fun validateUserProfileDetail(): Boolean {
        val tieneAlgunaSeleccion = binding.checkDiabetes.isChecked ||
                binding.checkOncologicos.isChecked ||
                binding.checkCeliaquia.isChecked ||
                binding.checkObesidad.isChecked

        return if (!tieneAlgunaSeleccion) {
            Snackbar.make(
                binding.imageUser,
                "Por favor selecciona al menos una enfermedad",
                BaseTransientBottomBar.LENGTH_LONG
            ).setBackgroundTint(android.graphics.Color.RED).show()
            false
        } else {
            true
        }
    }

    /** Actualiza los datos del usuario */
    private fun updateUserProfileDetail() {
        val userHashMap = HashMap<String, Any>()

        val firstName = binding.FirstName.text.toString().trim()
        val lastName = binding.LastName.text.toString().trim()
        val gender = if (binding.radioButtonMale.isChecked) Constants.Male else Constants.Female

        if (firstName != mUserProfileDetail.firstname) userHashMap["firstname"] = firstName
        if (lastName != mUserProfileDetail.lastname) userHashMap["lastname"] = lastName
        if (mUserProfileImageURL.isNotEmpty()) userHashMap["image"] = mUserProfileImageURL
        if (gender.isNotEmpty() && gender != mUserProfileDetail.gender) userHashMap["gender"] = gender
        if (selectedEnfermedades.isNotEmpty()) userHashMap["enfermedades"] = selectedEnfermedades

        userHashMap["profileCompleted"] = 1

        FireStoreClass().updateUserProfileData(this, userHashMap)
    }

    fun userProfileUpdateSuccess() {
        hideProgressDialog()
        Toast.makeText(this, "Perfil actualizado exitosamente", Toast.LENGTH_LONG).show()
        startActivity(Intent(this, DashboardActivity::class.java))
        finish()
    }

    /** Resultado del permiso */
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == Constants.ReadStoragePermissionCode) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Constants.showImageChoose(this)
            } else {
                Snackbar.make(
                    binding.imageUser,
                    "No tienes permiso para acceder a la galería",
                    BaseTransientBottomBar.LENGTH_LONG
                ).setBackgroundTint(android.graphics.Color.RED).show()
            }
        }
    }

    /** Resultado de selección de imagen */
    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK && requestCode == Constants.PickImageRequestCode) {
            data?.let {
                try {
                    mSelectedImageFileUri = it.data!!
                    GlideLoader(this).loadUserPicture(mSelectedImageFileUri!!, binding.imageUser)
                } catch (e: IOException) {
                    e.printStackTrace()
                    Toast.makeText(this, "Error al seleccionar la imagen", Toast.LENGTH_LONG).show()
                }
            }
        } else if (resultCode == Activity.RESULT_CANCELED) {
            Log.e("CancelImage", "Selección de imagen cancelada")
        }
    }

    /** Imagen subida correctamente */
    fun imageUploadSuccess(imageURL: String) {
        mUserProfileImageURL = imageURL
        updateUserProfileDetail()
    }
}
