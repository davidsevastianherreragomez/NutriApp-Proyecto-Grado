package com.proyecto.nutriapp.ui.fragments.notifications

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.firebase.auth.FirebaseAuth
import com.proyecto.nutriapp.R
import com.proyecto.nutriapp.core.Constants
import com.proyecto.nutriapp.core.GlideLoader
import com.proyecto.nutriapp.firestore.FireStoreClass
import com.proyecto.nutriapp.models.User
import com.proyecto.nutriapp.ui.activities.LoginActivity
import com.proyecto.nutriapp.ui.activities.UserProfileActivity
import com.proyecto.nutriapp.workers.ReminderWorker
import java.util.concurrent.TimeUnit

class NotificationsFragment : Fragment(), View.OnClickListener {

    private lateinit var ivUserPhoto: ImageView
    private lateinit var tvName: TextView
    private lateinit var tvGender: TextView
    private lateinit var tvEmail: TextView
    private lateinit var btnEditProfile: Button
    private lateinit var btnLogout: Button
    private lateinit var btnUpdateDiseases: Button
    private lateinit var btnDeleteAccount: Button
    private lateinit var switchNotifications: SwitchMaterial

    private lateinit var checkDiabetes: CheckBox
    private lateinit var checkOncologicos: CheckBox
    private lateinit var checkCeliaquia: CheckBox
    private lateinit var checkObesidad: CheckBox

    private lateinit var mUserDetails: User

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_notifications, container, false)

        ivUserPhoto = view.findViewById(R.id.imageViewUserPhoto)
        tvName = view.findViewById(R.id.textViewName)
        tvGender = view.findViewById(R.id.textViewGender)
        tvEmail = view.findViewById(R.id.textViewEmail)
        btnEditProfile = view.findViewById(R.id.buttonEditProfile)
        btnLogout = view.findViewById(R.id.buttonLogout)
        btnUpdateDiseases = view.findViewById(R.id.buttonUpdateDiseases)
        btnDeleteAccount = view.findViewById(R.id.buttonDeleteAccount)
        switchNotifications = view.findViewById(R.id.switchNotifications)

        checkDiabetes = view.findViewById(R.id.checkDiabetes)
        checkOncologicos = view.findViewById(R.id.checkOncologicos)
        checkCeliaquia = view.findViewById(R.id.checkCeliaquia)
        checkObesidad = view.findViewById(R.id.checkObesidad)

        btnEditProfile.setOnClickListener(this)
        btnLogout.setOnClickListener(this)
        btnUpdateDiseases.setOnClickListener(this)
        btnDeleteAccount.setOnClickListener(this)

        // Preferencias globales (persisten aunque cierre sesión o app)
        val prefs = requireActivity().getSharedPreferences("NutriAppGlobalPrefs", Context.MODE_PRIVATE)
        val isEnabled = prefs.getBoolean("notifications_enabled", true)
        switchNotifications.isChecked = isEnabled

        switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            val editor = prefs.edit()
            editor.putBoolean("notifications_enabled", isChecked)
            editor.apply()

            if (isChecked) {
                enableHourlyReminders()
                Toast.makeText(requireContext(), "Recordatorios activados 💧", Toast.LENGTH_SHORT).show()
            } else {
                disableHourlyReminders()
                Toast.makeText(requireContext(), "Recordatorios desactivados 🚫", Toast.LENGTH_SHORT).show()
            }
        }

        FireStoreClass().getUserDetails(this)

        return view
    }

    /** Cargar los datos reales del usuario */
    fun userDetailsSuccess(user: User) {
        mUserDetails = user
        GlideLoader(requireContext()).loadUserPicture(user.image, ivUserPhoto)
        tvName.text = "${user.firstname} ${user.lastname}"
        tvGender.text = user.gender
        tvEmail.text = user.email

        // Marcar enfermedades actuales
        user.enfermedades?.forEach {
            when (it) {
                "Diabetes" -> checkDiabetes.isChecked = true
                "Oncologicos" -> checkOncologicos.isChecked = true
                "Celiaquía" -> checkCeliaquia.isChecked = true
                "Obesidad" -> checkObesidad.isChecked = true
            }
        }
    }

    /** Controla los clics */
    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.buttonEditProfile -> {
                val intent = Intent(requireActivity(), UserProfileActivity::class.java)
                intent.putExtra(Constants.ExtraUserDetails, mUserDetails)
                startActivity(intent)
            }

            R.id.buttonLogout -> {
                FirebaseAuth.getInstance().signOut()
                val intent = Intent(requireActivity(), LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                requireActivity().finish()
            }

            R.id.buttonUpdateDiseases -> {
                val selectedDiseases = mutableListOf<String>()
                if (checkDiabetes.isChecked) selectedDiseases.add("Diabetes")
                if (checkOncologicos.isChecked) selectedDiseases.add("Oncologicos")
                if (checkCeliaquia.isChecked) selectedDiseases.add("Celiaquía")
                if (checkObesidad.isChecked) selectedDiseases.add("Obesidad")

                if (selectedDiseases.isEmpty()) {
                    Toast.makeText(requireContext(), "Selecciona al menos una enfermedad", Toast.LENGTH_SHORT).show()
                    return
                }

                val updateMap = hashMapOf<String, Any>("enfermedades" to selectedDiseases)
                FireStoreClass().updateUserProfileData(requireActivity(), updateMap)
                Toast.makeText(requireContext(), "Enfermedades actualizadas", Toast.LENGTH_SHORT).show()
            }

            R.id.buttonDeleteAccount -> {
                androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setTitle("Eliminar perfil")
                    .setMessage("¿Estás seguro de que deseas eliminar tu cuenta? Esta acción no se puede deshacer.")
                    .setPositiveButton("Eliminar") { _, _ -> deleteUserAccount() }
                    .setNegativeButton("Cancelar", null)
                    .show()
            }
        }
    }

    /** Activar notificaciones cada 3 horas */
    private fun enableHourlyReminders() {
        val workRequest = PeriodicWorkRequestBuilder<ReminderWorker>(3, TimeUnit.HOURS).build()
        WorkManager.getInstance(requireContext()).enqueueUniquePeriodicWork(
            "nutriapp_hourly_reminder",
            androidx.work.ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }

    /** Desactivar notificaciones */
    private fun disableHourlyReminders() {
        WorkManager.getInstance(requireContext()).cancelUniqueWork("nutriapp_hourly_reminder")
    }

    /**  Eliminar cuenta */
    private fun deleteUserAccount() {
        val user = FirebaseAuth.getInstance().currentUser

        user?.let { currentUser ->
            val userId = currentUser.uid
            val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()
            val storage = com.google.firebase.storage.FirebaseStorage.getInstance()

            // 1. Obtener URL de imagen si existe
            firestore.collection("users").document(userId).get()
                .addOnSuccessListener { document ->
                    val imageUrl = document.getString("image")

                    // 2. Eliminar documento del usuario en Firestore
                    firestore.collection("users").document(userId).delete()
                        .addOnSuccessListener {
                            // 3. Si hay imagen, eliminar del Storage
                            if (!imageUrl.isNullOrEmpty()) {
                                val imageRef = storage.getReferenceFromUrl(imageUrl)
                                imageRef.delete()
                                    .addOnSuccessListener {
                                        // Imagen eliminada con éxito
                                    }
                                    .addOnFailureListener { e ->
                                        Toast.makeText(
                                            requireContext(),
                                            "No se pudo eliminar la imagen: ${e.message}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                            }

                            // 4. Eliminar cuenta de Firebase Authentication
                            currentUser.delete()
                                .addOnSuccessListener {
                                    Toast.makeText(
                                        requireContext(),
                                        "Tu cuenta ha sido eliminada correctamente.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                    FirebaseAuth.getInstance().signOut()
                                    startActivity(Intent(requireContext(), LoginActivity::class.java))
                                    requireActivity().finish()
                                }
                                .addOnFailureListener { e ->
                                    Toast.makeText(
                                        requireContext(),
                                        "Error al eliminar la cuenta: ${e.message}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                        }
                        .addOnFailureListener { e ->
                            Toast.makeText(
                                requireContext(),
                                "Error al eliminar tus datos: ${e.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                }
                .addOnFailureListener { e ->
                    Toast.makeText(
                        requireContext(),
                        "Error al obtener la información del usuario: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
        }
    }


}
